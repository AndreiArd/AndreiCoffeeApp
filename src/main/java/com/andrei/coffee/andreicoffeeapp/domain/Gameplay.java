package com.andrei.coffee.andreicoffeeapp.domain;

import com.andrei.coffee.andreicoffeeapp.exception.ValidationException;

import java.time.LocalDateTime;

/**
 * represents a game session for a user
 */
public class Gameplay implements Entity<Integer> {
    private Integer idGameplay;
    private String game;
    private int pointsEarned;
    private Integer idUser;
    private LocalDateTime gameDate;

    /**
     * creates a new game session and checks if points and game name are ok
     */
    public Gameplay(String game, int pointsEarned, Integer idUser) {
        if (game == null || game.trim().isEmpty() || pointsEarned < 0) {
            throw new ValidationException("invalid game details or negative points");
        }
        this.game = game;
        this.pointsEarned = pointsEarned;
        this.idUser = idUser;
    }

    /**
     * loads a game session from database
     */
    public Gameplay(Integer idGameplay, String game, int pointsEarned, Integer idUser, LocalDateTime gameDate) {
        if (game == null || game.trim().isEmpty() || pointsEarned < 0) {
            throw new ValidationException("invalid game details or negative points");
        }
        this.idGameplay = idGameplay;
        this.game = game;
        this.pointsEarned = pointsEarned;
        this.idUser = idUser;
        this.gameDate = gameDate;
    }

    @Override
    public Integer getId() { return idGameplay; }
    public String getGame() { return game; }
    public int getPointsEarned() { return pointsEarned; }
    public Integer getIdUser() { return idUser; }
    public LocalDateTime getGameDate() { return gameDate; }

    @Override
    public void setId(Integer idGameplay) { this.idGameplay = idGameplay; }
}