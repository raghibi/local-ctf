package com.localctf.servlet.admin;

import com.localctf.dao.ChallengeDAO;
import com.localctf.dao.CompetitionDAO;
import com.localctf.dao.TeamDAO;
import com.localctf.model.Challenge;
import com.localctf.model.Competition;
import com.localctf.model.Team;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Timestamp;
import java.util.List;

@WebServlet("/admin/competition")
public class AdminCompetitionServlet extends HttpServlet {

    private CompetitionDAO competitionDAO;
    private ChallengeDAO challengeDAO;
    private TeamDAO teamDAO;

    @Override
    public void init() {
        competitionDAO = new CompetitionDAO();
        challengeDAO = new ChallengeDAO();
        teamDAO = new TeamDAO();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        List<Competition> competitions = competitionDAO.getAll();
        List<Challenge> allChallenges = challengeDAO.getAllChallenges();
        List<Team> allTeams = teamDAO.getAll();

        req.setAttribute("competitions", competitions);
        req.setAttribute("allChallenges", allChallenges);
        req.setAttribute("allTeams", allTeams);
        req.getRequestDispatcher("/WEB-INF/jsp/admin/competitions.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");

        try {
            switch (action == null ? "" : action) {

                case "create": {
                    String name = req.getParameter("name");
                    String startStr = req.getParameter("startTime");
                    String endStr = req.getParameter("endTime");
                    if (name == null || name.trim().isEmpty()) {
                        req.getSession().setAttribute("errorMsg", "Le nom est obligatoire.");
                        break;
                    }
                    Timestamp start = null, end = null;
                    if (startStr != null && !startStr.isEmpty())
                        start = Timestamp.valueOf(startStr.replace("T", " ") + ":00");
                    if (endStr != null && !endStr.isEmpty())
                        end = Timestamp.valueOf(endStr.replace("T", " ") + ":00");

                    int id = competitionDAO.create(name.trim(), start, end);
                    if (id > 0) {
                        req.getSession().setAttribute("successMsg",
                                "✔ Compétition « " + name + " » créée (#" + id + ")");
                    } else {
                        req.getSession().setAttribute("errorMsg", "Erreur lors de la création.");
                    }
                    break;
                }

                case "activate": {
                    int id = Integer.parseInt(req.getParameter("id"));
                    competitionDAO.setActive(id, true);
                    req.getSession().setAttribute("successMsg", "Compétition #" + id + " activée.");
                    break;
                }

                case "deactivate": {
                    int id = Integer.parseInt(req.getParameter("id"));
                    competitionDAO.setActive(id, false);
                    req.getSession().setAttribute("successMsg", "Compétition #" + id + " désactivée.");
                    break;
                }

                case "delete": {
                    int id = Integer.parseInt(req.getParameter("id"));
                    competitionDAO.delete(id);
                    req.getSession().setAttribute("successMsg", "Compétition #" + id + " supprimée.");
                    break;
                }

                case "assignChallenge": {
                    int compId = Integer.parseInt(req.getParameter("compId"));
                    int chalId = Integer.parseInt(req.getParameter("challengeId"));
                    competitionDAO.assignChallenge(compId, chalId);
                    req.getSession().setAttribute("successMsg", "Challenge assigné à la compétition.");
                    break;
                }

                case "unassignChallenge": {
                    int chalId = Integer.parseInt(req.getParameter("challengeId"));
                    competitionDAO.unassignChallenge(chalId);
                    req.getSession().setAttribute("successMsg", "Challenge retiré de la compétition.");
                    break;
                }

                case "enrollTeam": {
                    int compId = Integer.parseInt(req.getParameter("compId"));
                    int teamId = Integer.parseInt(req.getParameter("teamId"));
                    competitionDAO.enrollTeam(compId, teamId);
                    req.getSession().setAttribute("successMsg", "Équipe inscrite.");
                    break;
                }

                case "unenrollTeam": {
                    int compId = Integer.parseInt(req.getParameter("compId"));
                    int teamId = Integer.parseInt(req.getParameter("teamId"));
                    competitionDAO.unenrollTeam(compId, teamId);
                    req.getSession().setAttribute("successMsg", "Équipe retirée.");
                    break;
                }

                default:
                    req.getSession().setAttribute("errorMsg", "Action inconnue.");
            }
        } catch (Exception e) {
            req.getSession().setAttribute("errorMsg", "Erreur : " + e.getMessage());
            e.printStackTrace();
        }

        resp.sendRedirect(req.getContextPath() + "/admin/competition");
    }
}
