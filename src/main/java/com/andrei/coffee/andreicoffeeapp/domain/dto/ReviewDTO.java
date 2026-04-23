package com.andrei.coffee.andreicoffeeapp.domain.dto;

/**
 * A data transfer object for reviews
 * it includes the username of the user that created the review
 * not only its id (as the Review object)
 */
public class ReviewDTO {
    private int id;
    private String username;
    private int stars;
    private String message;

    public ReviewDTO(int id, String username, int stars, String message) {
        this.id = id;
        this.username = username;
        this.stars = stars;
        this.message = message;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public int getStars() { return stars; }
    public String getMessage() { return message; }
}