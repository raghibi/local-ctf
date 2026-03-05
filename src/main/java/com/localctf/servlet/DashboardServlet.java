package com.localctf.servlet;

import com.localctf.dao.SubmissionDAO;
import com.localctf.dao.UserDAO;
import com.localctf.model.SubmissionHistory;
import com.localctf.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private UserDAO userDAO;
    private SubmissionDAO submissionDAO;

    @Override
    public void init() {
        userDAO = new UserDAO();
        submissionDAO = new SubmissionDAO();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User sessionUser = (User) session.getAttribute("user");

        // Fresh data
        User u = userDAO.getById(sessionUser.getId());
        List<Integer> solvedIds = submissionDAO.getSolvedChallengeIdsForUser(u.getId());
        List<SubmissionHistory> history = submissionDAO.getHistoryForUser(u.getId());

        req.setAttribute("score", u.getScore());
        req.setAttribute("solvedCount", solvedIds.size());
        req.setAttribute("history", history);

        req.getRequestDispatcher("/WEB-INF/jsp/dashboard.jsp").forward(req, resp);
    }
}
