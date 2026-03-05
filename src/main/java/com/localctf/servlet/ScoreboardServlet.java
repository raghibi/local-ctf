package com.localctf.servlet;

import com.localctf.dao.TeamDAO;
import com.localctf.dao.UserDAO;
import com.localctf.model.Team;
import com.localctf.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/scoreboard")
public class ScoreboardServlet extends HttpServlet {

    private UserDAO userDAO;
    private TeamDAO teamDAO;

    @Override
    public void init() {
        userDAO = new UserDAO();
        teamDAO = new TeamDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<User> topUsers = userDAO.getScoreboard();
        List<Team> topTeams = teamDAO.getAll();
        request.setAttribute("topUsers", topUsers);
        request.setAttribute("topTeams", topTeams);
        request.getRequestDispatcher("/WEB-INF/jsp/scoreboard.jsp").forward(request, response);
    }
}
