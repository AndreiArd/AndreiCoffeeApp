package com.andrei.coffee.andreicoffeeapp.utils.animation;

import java.util.Random;

public class Particle {
    public double x;
    public double y;
    public double radius;
    public String direction;
    private final double movementSpeed;

    /**
     * creates a particle at specific coordinates moving in a specific direction
     * * @param x the horizontal coordinate
     * @param y the vertical coordinate
     * @param direction the  direction
     */
    public Particle(double x, double y, String direction) {
        Random random = new Random();
        this.x = x;
        this.y = y;
        this.radius = 1 + random.nextDouble() * 2;
        this.movementSpeed = 2;
        this.direction = direction;
    }

    /**
     * creates a particle at specific coordinates moving in a random diagonal direction
     * * @param x the horizontal coordinate
     * @param y the vertical coordinate
     */
    public Particle(double x, double y) {
        Random random = new Random();
        this.x = x;
        this.y = y;
        this.radius = 1 + random.nextDouble() * 2;
        this.movementSpeed = 0.7;

        String[] directions = {"upleft", "upright", "downleft", "downright"};
        this.direction = directions[random.nextInt(directions.length)];
    }

    /**
     * updates the particle coordinates based on its movement speed and direction
     */
    public void update() {
        switch (direction) {
            case "upleft":
                x -= movementSpeed;
                y -= movementSpeed;
                break;
            case "upright":
                x += movementSpeed;
                y -= movementSpeed;
                break;
            case "downleft":
                x -= movementSpeed;
                y += movementSpeed;
                break;
            case "downright":
                x += movementSpeed;
                y += movementSpeed;
                break;
        }
    }
}