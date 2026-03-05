package com.localctf.servlet;

import com.localctf.dao.ChallengeDAO;
import com.localctf.dao.HintDAO;
import com.localctf.dao.SubmissionDAO;
import com.localctf.model.Challenge;
import com.localctf.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

@WebServlet("/challenges")
public class ChallengeListServlet extends HttpServlet {

    private ChallengeDAO challengeDAO;
    private SubmissionDAO submissionDAO;
    private HintDAO hintDAO;

    @Override
    public void init() {
        challengeDAO = new ChallengeDAO();
        submissionDAO = new SubmissionDAO();
        hintDAO = new HintDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User sessionUser = (User) session.getAttribute("user");

        if (!"ADMIN".equals(sessionUser.getRole())) {
            response.sendRedirect(request.getContextPath() + "/competition");
            return;
        }

        List<Challenge> challenges = challengeDAO.getAll();
        List<Integer> solvedChallengeIds = submissionDAO.getSolvedChallengeIdsForUser(sessionUser.getId());
        List<Integer> hintIds = hintDAO.getPurchasedHintChallengeIds(sessionUser.getId());

        request.setAttribute("challenges", challenges);
        request.setAttribute("solvedIds", solvedChallengeIds);
        request.setAttribute("hintIds", hintIds);

        request.getRequestDispatcher("/WEB-INF/jsp/challenges.jsp").forward(request, response);
    }
}
