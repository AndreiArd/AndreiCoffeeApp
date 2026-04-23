package com.andrei.coffee.andreicoffeeapp.utils.animation;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ParticleBackground {

    private final Canvas canvas;
    private final GraphicsContext gc;
    private final List<Particle> particles;
    private final int minimumParticles = 100;
    private final double connectionDistance = 80;
    private final double mouseConnectionDistance = 120;

    private double mouseX = -1000;
    private double mouseY = -1000;
    private boolean isMouseInside = false;

    /**
     * initializes the particle background generator for a specific canvas
     * * @param canvas the target canvas element
     */
    public ParticleBackground(Canvas canvas) {
        this.canvas = canvas;
        this.gc = canvas.getGraphicsContext2D();
        this.particles = new ArrayList<>();
        setupMouseEvents();
    }

    /**
     * adds a single particle at specific coordinates
     * * @param x the horizontal coordinate
     * @param y the vertical coordinate
     */
    private void addParticle(double x, double y) {
        particles.add(new Particle(x, y));
    }

    /**
     * adds a single particle at a random location inside the canvas limits
     */
    private void addRandomParticle() {
        Random random = new Random();
        double x = random.nextDouble() * canvas.getWidth();
        double y = random.nextDouble() * canvas.getHeight();
        addParticle(x, y);
    }

    /**
     * tracks mouse movement and clicks to interact with the particles
     */
    private void setupMouseEvents() {
        canvas.setOnMouseMoved(event -> {
            mouseX = event.getX();
            mouseY = event.getY();
        });

        canvas.setOnMouseEntered(event -> isMouseInside = true);

        canvas.setOnMouseExited(event -> {
            isMouseInside = false;
            mouseX = -1000;
            mouseY = -1000;
        });

        canvas.setOnMousePressed(event -> {
            double cx = event.getX();
            double cy = event.getY();
            particles.add(new Particle(cx, cy, "upleft"));
            particles.add(new Particle(cx, cy, "upright"));
            particles.add(new Particle(cx, cy, "downleft"));
            particles.add(new Particle(cx, cy, "downright"));
        });
    }

    /**
     * starts the animation loop that continuously redraws the canvas
     */
    public void start() {
        for (int i = 0; i < minimumParticles; i++) {
            addRandomParticle();
        }

        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                render();
            }
        };
        timer.start();
    }

    /**
     * clears the screen, moves particles, and draws connection lines based on distance
     */
    private void render() {
        double width = canvas.getWidth();
        double height = canvas.getHeight();

        gc.setFill(Color.web("BLACK", 1));
        gc.fillRect(0, 0, width, height);

        // remove particles that fall outside the screen limits
        particles.removeIf(p -> {
            p.update();
            return p.x < 0 || p.x > width || p.y < 0 || p.y > height;
        });

        // spawn new particles to keep the count stable
        int deficit = minimumParticles - particles.size();
        for (int i = 0; i < deficit; i++) {
            addRandomParticle();
        }

        gc.setLineWidth(2);

        // draw lines between particles that are close to each other
        for (int i = 0; i < particles.size(); i++) {
            Particle p1 = particles.get(i);

            for (int j = i + 1; j < particles.size(); j++) {
                Particle p2 = particles.get(j);
                double distance = Math.sqrt(Math.pow(p1.x - p2.x, 2) + Math.pow(p1.y - p2.y, 2));

                if (distance < connectionDistance) {
                    double opacity = 1 - (distance / connectionDistance);
                    gc.setStroke(Color.rgb(196, 164, 132, opacity * 0.7));
                    gc.strokeLine(p1.x, p1.y, p2.x, p2.y);
                }
            }
        }

        // draw lines from the mouse cursor to nearby particles
        if (isMouseInside) {
            for (Particle p : particles) {
                double distance = Math.sqrt(Math.pow(mouseX - p.x, 2) + Math.pow(mouseY - p.y, 2));

                if (distance < mouseConnectionDistance) {
                    double opacity = 1 - (distance / mouseConnectionDistance);
                    gc.setStroke(Color.rgb(196, 164, 132, opacity * 0.8));
                    gc.strokeLine(mouseX, mouseY, p.x, p.y);
                }
            }
        }

        // draw the white dots for the particles
        gc.setFill(Color.rgb(255, 255, 255, 1));
        for (Particle p : particles) {
            gc.fillOval(p.x - p.radius, p.y - p.radius, p.radius * 2, p.radius * 2);
        }
    }
}