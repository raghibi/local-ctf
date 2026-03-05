package com.localctf.service;

import com.localctf.model.*;
import java.util.ArrayList;
import java.util.List;

public class AdminService {
    // Note: In a real app we'd inject DAOs here
    // private final UserDAO userDAO;
    // private final TeamDAO teamDAO;
    // ...

    private void checkAdmin(User admin) {
        if (admin == null || !admin.isAdmin()) {
            throw new SecurityException("User is not an administrator");
        }
    }

    public void addUser(User admin, User user) {
        checkAdmin(admin);
        // userDAO.createUser(user);
    }

    public void updateUser(User admin, User user) {
        checkAdmin(admin);
        // userDAO.updateUser(user);
    }

    public void deleteUser(User admin, User user) {
        checkAdmin(admin);
        // userDAO.deleteUser(user.getId());
    }

    public void changeUserRole(User admin, User user, Role role) {
        checkAdmin(admin);
        user.setRole(role);
        // userDAO.updateUser(user);
    }

    public void createTeam(User admin, Team team) {
        checkAdmin(admin);
        // teamDAO.createTeam(team);
    }

    public void updateTeam(User admin, Team team) {
        checkAdmin(admin);
        // teamDAO.updateTeam(team);
    }

    public void deleteTeam(User admin, Team team) {
        checkAdmin(admin);
        // teamDAO.deleteTeam(team.getId());
    }

    public List<Team> getAllTeams(User admin) {
        checkAdmin(admin);
        // return teamDAO.getAllTeams();
        return new ArrayList<>();
    }

    public void createChallenge(User admin, Challenge challenge) {
        checkAdmin(admin);
        // challengeDAO.createChallenge(challenge);
    }

    public void updateChallenge(User admin, Challenge challenge) {
        checkAdmin(admin);
        // challengeDAO.updateChallenge(challenge);
    }

    public void deleteChallenge(User admin, Challenge challenge) {
        checkAdmin(admin);
        // challengeDAO.deleteChallenge(challenge.getId());
    }

    public void addChallengeFlag(User admin, Challenge challenge, String rawFlag) {
        checkAdmin(admin);
        Flag flag = new Flag();
        flag.setChallengeId(challenge.getId());
        flag.setHash(rawFlag); // Normally hash this before saving
        challenge.getFlags().add(flag);
        // flagDAO.createFlag(flag);
    }

    public void removeChallengeFlag(User admin, Challenge challenge, Flag flag) {
        checkAdmin(admin);
        challenge.getFlags().remove(flag);
        // flagDAO.deleteFlag(flag.getId());
    }

    public void setupCompetition(User admin, Competition competition) {
        checkAdmin(admin);
        // competitionDAO.createCompetition(competition);
    }

    public void updateCompetition(User admin, Competition competition) {
        checkAdmin(admin);
        // competitionDAO.updateCompetition(competition);
    }
}
