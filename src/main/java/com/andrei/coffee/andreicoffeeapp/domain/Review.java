package com.andrei.coffee.andreicoffeeapp.domain;

import com.andrei.coffee.andreicoffeeapp.exception.ValidationException;

/**
 * represents a user review
 */
public class Review implements Entity<Integer> {
    private Integer idReview;
    private Integer idUser;
    private int stars;
    private String message;

    /**
     * creates a review without id and checks if stars are between 1 and 5
     */
    public Review(Integer idUser, int stars, String message) {
        if (stars < 1 || stars > 5) {
            throw new ValidationException("stars rating must be between 1 and 5");
        }
        this.idUser = idUser;
        this.stars = stars;
        this.message = message;
    }

    /**
     * loads a review from database
     */
    public Review(Integer idReview, Integer idUser, int stars, String message) {
        if (stars < 1 || stars > 5) {
            throw new ValidationException("stars rating must be between 1 and 5");
        }
        this.idReview = idReview;
        this.idUser = idUser;
        this.stars = stars;
        this.message = message;
    }

    @Override
    public Integer getId() { return idReview; }
    public Integer getIdUser() { return idUser; }
    public int getStars() { return stars; }
    public String getMessage() { return message; }

    @Override
    public void setId(Integer idReview) { this.idReview = idReview; }
}