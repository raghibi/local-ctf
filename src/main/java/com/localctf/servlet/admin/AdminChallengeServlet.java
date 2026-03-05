package com.localctf.servlet.admin;

import com.localctf.dao.ChallengeDAO;
import com.localctf.model.Challenge;
import com.localctf.model.Difficulty;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/admin/challenge")
public class AdminChallengeServlet extends HttpServlet {

    private ChallengeDAO challengeDAO;

    @Override
    public void init() {
        challengeDAO = new ChallengeDAO();
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");

        try {
            if ("add".equals(action)) {

                // --- Required fields ---
                String title = req.getParameter("title");
                String description = req.getParameter("description");
                String category = req.getParameter("category");
                String flag = req.getParameter("flag");

                if (title == null || title.trim().isEmpty()
                        || description == null || description.trim().isEmpty()
                        || category == null || category.trim().isEmpty()
                        || flag == null || flag.trim().isEmpty()) {
                    req.getSession().setAttribute("errorMsg",
                            "Erreur : Titre, description, catégorie et flag sont obligatoires.");
                    resp.sendRedirect(req.getContextPath() + "/admin");
                    return;
                }

                // --- Points ---
                int points = 100;
                String pointsStr = req.getParameter("points");
                if (pointsStr != null && !pointsStr.isEmpty()) {
                    points = Integer.parseInt(pointsStr);
                }
                int minPoints = 100;
                String minStr = req.getParameter("minimumPoints");
                if (minStr != null && !minStr.isEmpty()) {
                    minPoints = Integer.parseInt(minStr);
                } else {
                    minPoints = Math.max(10, points / 4);
                }

                // --- Difficulty ---
                Difficulty difficulty = Difficulty.MEDIUM;
                String diffStr = req.getParameter("difficulty");
                if (diffStr != null && !diffStr.isEmpty()) {
                    try {
                        difficulty = Difficulty.valueOf(diffStr.toUpperCase());
                    } catch (IllegalArgumentException ignored) {
                    }
                }

                // --- Hint (optional) ---
                String hint = req.getParameter("hint");
                String hintReveal = req.getParameter("hintReveal");

                // --- Build Challenge object ---
                Challenge c = new Challenge();
                c.setTitle(title.trim());
                c.setDescription(description.trim());
                c.setCategory(category.trim());
                c.setDifficulty(difficulty);
                c.setPoints(points);
                c.setInitialPoints(points);
                c.setMinimumPoints(minPoints);
                c.setActive(true);

                // --- Persist (challenge + flag + optional hint in one transaction) ---
                boolean ok = challengeDAO.create(c, flag.trim(), hint, hintReveal);

                if (ok) {
                    req.getSession().setAttribute("successMsg", "✔ Opération « " + title + " » ajoutée avec succès.");
                } else {
                    req.getSession().setAttribute("errorMsg", "Erreur lors de l'insertion en base de données.");
                }

            } else if ("delete".equals(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                boolean ok = challengeDAO.delete(id);
                if (ok) {
                    req.getSession().setAttribute("successMsg", "Opération #" + id + " supprimée du système.");
                } else {
                    req.getSession().setAttribute("errorMsg", "Impossible de supprimer l'opération #" + id + ".");
                }
            }

        } catch (NumberFormatException e) {
            req.getSession().setAttribute("errorMsg", "Valeur numérique invalide : " + e.getMessage());
        } catch (Exception e) {
            req.getSession().setAttribute("errorMsg", "Erreur serveur : " + e.getMessage());
            e.printStackTrace();
        }

        resp.sendRedirect(req.getContextPath() + "/admin");
    }
}
