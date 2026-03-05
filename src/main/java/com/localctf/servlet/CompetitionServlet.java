package com.localctf.servlet;

import com.localctf.dao.ChallengeDAO;
import com.localctf.dao.CompetitionDAO;
import com.localctf.dao.SubmissionDAO;
import com.localctf.dao.TeamDAO;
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

@WebServlet("/competition")
public class CompetitionServlet extends HttpServlet {

    private CompetitionDAO competitionDAO;
    private SubmissionDAO submissionDAO;
    private TeamDAO teamDAO;

    @Override
    public void init() {
        competitionDAO = new CompetitionDAO();
        submissionDAO = new SubmissionDAO();
        teamDAO = new TeamDAO();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User user = (User) session.getAttribute("user");

        String currentCompId = req.getParameter("id");
        Competition activeComp = null;

        if (currentCompId != null && !currentCompId.isEmpty()) {
            activeComp = competitionDAO.getById(Integer.parseInt(currentCompId));
        } else {
            activeComp = competitionDAO.getActive();
        }

        if (activeComp == null) {
            req.setAttribute("noCompetition", true);

            // Load history of past competitions
            List<Competition> allComps = competitionDAO.getAll();
            List<Competition> history = new java.util.ArrayList<>();
            for (Competition c : allComps) {
                if (!c.isActive())
                    history.add(c);
            }
            req.setAttribute("history", history);

            req.getRequestDispatcher("/WEB-INF/jsp/competition.jsp").forward(req, resp);
            return;
        }

        // Solved challenge IDs for current user in this competition
        List<Integer> solvedIds = submissionDAO.getSolvedChallengeIdsForUser(user.getId());

        // Team ranking for this competition
        List<Team> ranking = competitionDAO.getTeamRanking(activeComp.getId());

        // User's team enrollment status
        Team myTeam = null;
        boolean enrolled = false;
        if (user.getTeamId() != null) {
            myTeam = teamDAO.getById(user.getTeamId());
            if (activeComp.getParticipatingTeams() != null) {
                for (Team t : activeComp.getParticipatingTeams()) {
                    if (t.getId() == user.getTeamId()) {
                        enrolled = true;
                        break;
                    }
                }
            }
        }

        req.setAttribute("competition", activeComp);
        req.setAttribute("solvedIds", solvedIds);
        req.setAttribute("teamRanking", ranking);
        req.setAttribute("myTeam", myTeam);
        req.setAttribute("enrolled", enrolled);
        req.getRequestDispatcher("/WEB-INF/jsp/competition.jsp").forward(req, resp);
    }

}
