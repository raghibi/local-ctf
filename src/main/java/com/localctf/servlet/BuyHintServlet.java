package com.localctf.servlet;

import com.localctf.dao.ChallengeDAO;
import com.localctf.dao.HintDAO;
import com.localctf.dao.UserDAO;
import com.localctf.model.Challenge;
import com.localctf.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/buy-hint")
public class BuyHintServlet extends HttpServlet {

    private ChallengeDAO challengeDAO;
    private HintDAO hintDAO;
    private UserDAO userDAO;

    @Override
    public void init() {
        challengeDAO = new ChallengeDAO();
        hintDAO = new HintDAO();
        userDAO = new UserDAO();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User sessionUser = (User) session.getAttribute("user");

        // Refresh User from DB pour le score exact
        User user = userDAO.getById(sessionUser.getId());

        String challengeIdStr = request.getParameter("challengeId");

        if (challengeIdStr == null || challengeIdStr.isEmpty()) {
            request.getSession().setAttribute("errorMsg", "Défi invalide.");
            response.sendRedirect(request.getContextPath() + "/challenges");
            return;
        }

        int challengeId = Integer.parseInt(challengeIdStr);
        Challenge challenge = challengeDAO.getById(challengeId);

        if (challenge == null || challenge.getHint() == null || challenge.getHintCost() == 0) {
            request.getSession().setAttribute("errorMsg", "Aucun indice achetable pour ce défi.");
            response.sendRedirect(request.getContextPath() + "/challenges");
            return;
        }

        if (hintDAO.hasUserPurchasedHint(user.getId(), challengeId)) {
            request.getSession().setAttribute("errorMsg", "Vous possédez déjà cet indice.");
            response.sendRedirect(request.getContextPath() + "/challenges");
            return;
        }

        if (user.getScore() < challenge.getHintCost()) {
            request.getSession().setAttribute("errorMsg", "Fonds XP insuffisants pour décrypter cet indice.");
            response.sendRedirect(request.getContextPath() + "/challenges");
            return;
        }

        // Retirer les points et enregistrer l'achat
        boolean scoreDeducted = userDAO.addScore(user.getId(), -challenge.getHintCost());
        if (scoreDeducted) {
            hintDAO.purchaseHint(user.getId(), challengeId);

            // Recharger l'utilisateur en session pour la barre de navigation
            session.setAttribute("user", userDAO.getById(user.getId()));

            request.getSession().setAttribute("successMsg",
                    "Indice décrypté avec succès ! (-" + challenge.getHintCost() + " XP)");
        } else {
            request.getSession().setAttribute("errorMsg", "Erreur réseau lors de la transaction.");
        }

        response.sendRedirect(request.getContextPath() + "/challenges");
    }
}
