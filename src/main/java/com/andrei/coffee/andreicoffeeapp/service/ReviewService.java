package com.andrei.coffee.andreicoffeeapp.service;

import com.andrei.coffee.andreicoffeeapp.domain.ActivityLog;
import com.andrei.coffee.andreicoffeeapp.domain.Review;
import com.andrei.coffee.andreicoffeeapp.domain.dto.ReviewDTO;
import com.andrei.coffee.andreicoffeeapp.exception.ValidationException;
import com.andrei.coffee.andreicoffeeapp.repository.ActivityLogDbRepository;
import com.andrei.coffee.andreicoffeeapp.repository.ReviewDbRepository;
import com.andrei.coffee.andreicoffeeapp.utils.events.ChangeEventType;
import com.andrei.coffee.andreicoffeeapp.utils.events.Event;
import com.andrei.coffee.andreicoffeeapp.utils.events.ReviewEvent;
import com.andrei.coffee.andreicoffeeapp.utils.observer.ConcreteObservable;

import java.sql.SQLException;
import java.util.List;

public class ReviewService extends ConcreteObservable<Event> {

    private final ReviewDbRepository reviewRepository;
    private final ActivityLogDbRepository logRepository;

    public ReviewService(ReviewDbRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
        this.logRepository = new ActivityLogDbRepository();
    }

    // sends a refresh signal to the open windows without using the db
    public void triggerInternalRefresh() {
        notifyObservers(new ReviewEvent(ChangeEventType.REVIEW_ADDED, null));
    }

    public List<Review> getAllReviews() throws SQLException {
        return reviewRepository.findAll();
    }

    public List<Review> getReviewsByUser(int userId) throws SQLException {
        return reviewRepository.findAllByUserId(userId);
    }

    public List<Review> getReviewsSortedByStars() throws SQLException {
        return reviewRepository.findAllSortedByStarsDesc();
    }

    // gets the list of data transfer objects for the admin table
    public List<ReviewDTO> getAllReviewsWithUsernames() throws SQLException {
        return reviewRepository.findAllWithUsernames();
    }

    // saves a new review to the database and logs it
    public Review addReview(int userId, int stars, String message) throws SQLException {
        if (stars < 1 || stars > 5) {
            throw new ValidationException("stars must be between 1 and 5");
        }

        if (message == null || message.trim().isEmpty()) {
            throw new ValidationException("message cannot be empty");
        }

        Review newReview = new Review(userId, stars, message);
        Review savedReview = reviewRepository.save(newReview);

        // add to live feed
        ActivityLog log = new ActivityLog("REVIEW_ADDED", "New " + stars + "-star review added by user ID: " + userId, savedReview.getId());
        logRepository.save(log);

        notifyObservers(new ReviewEvent(ChangeEventType.REVIEW_ADDED, savedReview));
        return savedReview;
    }
}