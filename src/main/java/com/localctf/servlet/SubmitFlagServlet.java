package com.localctf.servlet;

import com.localctf.dao.ChallengeDAO;
import com.localctf.dao.CompetitionDAO;
import com.localctf.dao.SubmissionDAO;
import com.localctf.dao.UserDAO;
import com.localctf.model.Challenge;
import com.localctf.model.Competition;
import com.localctf.model.Submission;
import com.localctf.model.Team;
import com.localctf.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/submit")
public class SubmitFlagServlet extends HttpServlet {

    private ChallengeDAO challengeDAO;
    private SubmissionDAO submissionDAO;
    private UserDAO userDAO;
    private CompetitionDAO competitionDAO;

    @Override
    public void init() {
        challengeDAO = new ChallengeDAO();
        submissionDAO = new SubmissionDAO();
        userDAO = new UserDAO();
        competitionDAO = new CompetitionDAO();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User sessionUser = (User) session.getAttribute("user");

        String challengeIdStr = request.getParameter("challengeId");
        String submittedFlag = request.getParameter("flag");
        String redirectUrl = "ADMIN".equals(sessionUser.getRole()) ? "/challenges" : "/competition";

        if (challengeIdStr == null || challengeIdStr.isEmpty() || submittedFlag == null || submittedFlag.isEmpty()) {
            request.getSession().setAttribute("errorMsg", "Champ manquant.");
            response.sendRedirect(request.getContextPath() + redirectUrl);
            return;
        }

        int challengeId = Integer.parseInt(challengeIdStr);

        Challenge challenge = challengeDAO.getById(challengeId);
        if (challenge == null) {
            request.getSession().setAttribute("errorMsg", "Défi introuvable.");
            response.sendRedirect(request.getContextPath() + redirectUrl);
            return;
        }

        // Strict Local CTF Logic for Normal Users
        if (!"ADMIN".equals(sessionUser.getRole())) {
            Competition activeComp = competitionDAO.getActive();
            if (activeComp == null || sessionUser.getTeamId() == null) {
                request.getSession().setAttribute("errorMsg", "Non autorisé (Aucune compétition ou pas d'équipe).");
                response.sendRedirect(request.getContextPath() + redirectUrl);
                return;
            }
            // Check if team is enrolled
            boolean isEnrolled = false;
            if (activeComp.getParticipatingTeams() != null) {
                for (Team t : activeComp.getParticipatingTeams()) {
                    if (t.getId() == sessionUser.getTeamId()) {
                        isEnrolled = true;
                        break;
                    }
                }
            }
            if (!isEnrolled) {
                request.getSession().setAttribute("errorMsg",
                        "Votre équipe n'est pas inscrite à la compétition active.");
                response.sendRedirect(request.getContextPath() + redirectUrl);
                return;
            }
            // Check if challenge is in active competition
            if (challenge.getCompetitionId() == null || challenge.getCompetitionId() != activeComp.getId()) {
                request.getSession().setAttribute("errorMsg", "Ce challenge ne figure pas dans la compétition active.");
                response.sendRedirect(request.getContextPath() + redirectUrl);
                return;
            }
        }

        // Already solved?
        if (submissionDAO.hasUserSolved(sessionUser.getId(), challengeId)) {
            request.getSession().setAttribute("errorMsg", "Vous avez déjà résolu ce défi.");
            response.sendRedirect(request.getContextPath() + redirectUrl);
            return;
        }

        boolean isCorrect = challengeDAO.checkFlag(challengeId, submittedFlag);

        // Record submission
        Submission submission = new Submission();
        submission.setUserId(sessionUser.getId());
        submission.setChallengeId(challengeId);
        submission.setSubmittedFlag(submittedFlag);
        submission.setCorrect(isCorrect);
        submissionDAO.create(submission);

        if (isCorrect) {
            int pts = challenge.getPoints();
            // Update user score
            userDAO.addScore(sessionUser.getId(), pts);
            // Record solve (for team aggregate score + dedup)
            submissionDAO.recordSolve(sessionUser.getId(), challengeId, pts);
            // Refresh user in session
            session.setAttribute("user", userDAO.getById(sessionUser.getId()));
            request.getSession().setAttribute("successMsg",
                    "✔ Flag correct pour « " + challenge.getTitle() + " » (+" + pts + " XP) !");
        } else {
            request.getSession().setAttribute("errorMsg", "Flag incorrect. Réessayez !");
        }

        response.sendRedirect(request.getContextPath() + "/challenges");
    }
}
