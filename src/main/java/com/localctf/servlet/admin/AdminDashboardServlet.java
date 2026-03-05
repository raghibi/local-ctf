package com.localctf.servlet.admin;

import com.localctf.dao.ChallengeDAO;
import com.localctf.dao.UserDAO;
import com.localctf.model.Challenge;
import com.localctf.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/admin")
public class AdminDashboardServlet extends HttpServlet {

    private UserDAO userDAO;
    private ChallengeDAO challengeDAO;

    @Override
    public void init() {
        userDAO = new UserDAO();
        challengeDAO = new ChallengeDAO();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<User> users = userDAO.getScoreboard(); // Réutilise la méthode existante, classe par score
        List<Challenge> challenges = challengeDAO.getAllChallenges();

        req.setAttribute("users", users);
        req.setAttribute("challenges", challenges);

        req.getRequestDispatcher("/WEB-INF/jsp/admin/dashboard.jsp").forward(req, resp);
    }
}
