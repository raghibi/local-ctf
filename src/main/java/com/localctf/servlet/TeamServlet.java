package com.localctf.servlet;

import com.localctf.dao.CompetitionDAO;
import com.localctf.dao.TeamDAO;
import com.localctf.dao.UserDAO;
import com.localctf.model.Competition;
import com.localctf.model.Team;
import com.localctf.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

@WebServlet("/team")
public class TeamServlet extends HttpServlet {

    private TeamDAO teamDAO;
    private UserDAO userDAO;

    @Override
    public void init() {
        teamDAO = new TeamDAO();
        userDAO = new UserDAO();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User sessionUser = (User) session.getAttribute("user");

        // Refresh user from DB to get latest team_id
        User user = userDAO.getById(sessionUser.getId());
        session.setAttribute("user", user);

        Team myTeam = null;
        if (user.getTeamId() != null) {
            myTeam = teamDAO.getById(user.getTeamId());
            req.setAttribute("myTeam", myTeam);

            // Fetch team solves
            List<Integer> myTeamSolves = teamDAO.getTeamSolves(user.getTeamId());
            req.setAttribute("myTeamSolves", myTeamSolves);

            // Check active competition enrollment
            CompetitionDAO competitionDAO = new CompetitionDAO();
            Competition activeComp = competitionDAO.getActive();
            if (activeComp != null) {
                req.setAttribute("activeComp", activeComp);
                boolean isEnrolled = false;
                if (activeComp.getParticipatingTeams() != null) {
                    for (Team t : activeComp.getParticipatingTeams()) {
                        if (t.getId() == myTeam.getId()) {
                            isEnrolled = true;
                            break;
                        }
                    }
                }
                req.setAttribute("isEnrolled", isEnrolled);
            }
        }

        List<Team> allTeams = teamDAO.getAll();
        req.setAttribute("allTeams", allTeams);

        req.getRequestDispatcher("/WEB-INF/jsp/team.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User sessionUser = (User) session.getAttribute("user");
        String action = req.getParameter("action");

        try {
            if ("create".equals(action)) {
                String name = req.getParameter("teamName");
                if (name == null || name.trim().isEmpty()) {
                    req.getSession().setAttribute("errorMsg", "Le nom de l'équipe est obligatoire.");
                    resp.sendRedirect(req.getContextPath() + "/team");
                    return;
                }
                name = name.trim();
                // Check for duplicate
                if (teamDAO.getByName(name) != null) {
                    req.getSession().setAttribute("errorMsg", "Ce nom d'équipe est déjà pris.");
                    resp.sendRedirect(req.getContextPath() + "/team");
                    return;
                }
                int teamId = teamDAO.create(name);
                if (teamId < 0) {
                    req.getSession().setAttribute("errorMsg", "Erreur lors de la création de l'équipe.");
                    resp.sendRedirect(req.getContextPath() + "/team");
                    return;
                }
                teamDAO.setUserTeam(sessionUser.getId(), teamId);
                session.setAttribute("user", userDAO.getById(sessionUser.getId()));
                req.getSession().setAttribute("successMsg", "Équipe « " + name + " » créée avec succès !");

            } else if ("join".equals(action)) {
                String teamIdStr = req.getParameter("teamId");
                if (teamIdStr == null || teamIdStr.isEmpty()) {
                    req.getSession().setAttribute("errorMsg", "Équipe invalide.");
                    resp.sendRedirect(req.getContextPath() + "/team");
                    return;
                }
                int teamId = Integer.parseInt(teamIdStr);
                Team target = teamDAO.getById(teamId);
                if (target == null) {
                    req.getSession().setAttribute("errorMsg", "Équipe introuvable.");
                    resp.sendRedirect(req.getContextPath() + "/team");
                    return;
                }
                teamDAO.setUserTeam(sessionUser.getId(), teamId);
                session.setAttribute("user", userDAO.getById(sessionUser.getId()));
                req.getSession().setAttribute("successMsg",
                        "Vous avez rejoint l'équipe « " + target.getName() + " » !");
            }

        } catch (NumberFormatException e) {
            req.getSession().setAttribute("errorMsg", "Paramètre invalide.");
        } catch (Exception e) {
            req.getSession().setAttribute("errorMsg", "Erreur serveur : " + e.getMessage());
            e.printStackTrace();
        }

        resp.sendRedirect(req.getContextPath() + "/team");
    }
}
