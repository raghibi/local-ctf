package com.localctf.servlet;

import com.localctf.dao.TeamDAO;
import com.localctf.dao.UserDAO;
import com.localctf.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/leave-team")
public class LeaveTeamServlet extends HttpServlet {

    private TeamDAO teamDAO;
    private UserDAO userDAO;

    @Override
    public void init() {
        teamDAO = new TeamDAO();
        userDAO = new UserDAO();
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User sessionUser = (User) session.getAttribute("user");

        teamDAO.setUserTeam(sessionUser.getId(), null);
        session.setAttribute("user", userDAO.getById(sessionUser.getId()));
        req.getSession().setAttribute("successMsg", "Vous avez quitté votre équipe.");
        resp.sendRedirect(req.getContextPath() + "/team");
    }
}
