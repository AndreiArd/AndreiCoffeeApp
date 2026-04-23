package com.andrei.coffee.andreicoffeeapp.service;

import com.andrei.coffee.andreicoffeeapp.domain.ActivityLog;
import com.andrei.coffee.andreicoffeeapp.domain.Gameplay;
import com.andrei.coffee.andreicoffeeapp.domain.User;
import com.andrei.coffee.andreicoffeeapp.domain.dto.GameplayDTO;
import com.andrei.coffee.andreicoffeeapp.exception.ResourceNotFoundException;
import com.andrei.coffee.andreicoffeeapp.exception.ValidationException;
import com.andrei.coffee.andreicoffeeapp.repository.ActivityLogDbRepository;
import com.andrei.coffee.andreicoffeeapp.repository.DatabaseConnection;
import com.andrei.coffee.andreicoffeeapp.repository.GameplayDbRepository;
import com.andrei.coffee.andreicoffeeapp.repository.UserDbRepository;
import com.andrei.coffee.andreicoffeeapp.utils.events.ChangeEventType;
import com.andrei.coffee.andreicoffeeapp.utils.events.Event;
import com.andrei.coffee.andreicoffeeapp.utils.events.GameplayEvent;
import com.andrei.coffee.andreicoffeeapp.utils.observer.ConcreteObservable;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class GameplayService extends ConcreteObservable<Event> {

    private final GameplayDbRepository gameplayRepository;
    private final UserDbRepository userRepository;
    private final ActivityLogDbRepository logRepository;

    public GameplayService(GameplayDbRepository gameplayRepository, UserDbRepository userRepository) {
        this.gameplayRepository = gameplayRepository;
        this.userRepository = userRepository;
        this.logRepository = new ActivityLogDbRepository();
    }

    // sends a refresh signal to the open windows without using the db
    public void triggerInternalRefresh() {
        notifyObservers(new GameplayEvent(ChangeEventType.NEW_HIGHSCORE, null));
    }

    // saves a gameplay session and gives points to the user
    public Gameplay recordGameplay(int userId, String game, int pointsEarned) throws SQLException {
        if (pointsEarned < 0) {
            throw new ValidationException("points cannot be negative");
        }

        boolean isNewHighscore = false;
        Gameplay savedGameplay;
        User user = null;

        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false); // start transaction

            try {
                Optional<User> optionalUser = userRepository.findById(userId);

                if (optionalUser.isEmpty()) {
                    throw new ResourceNotFoundException("user not found");
                }

                user = optionalUser.get();
                int newLoyaltyPoints = user.getLoyaltyPointsBalance() + pointsEarned;
                int newHighscore = user.getHighscore();

                if (pointsEarned > user.getHighscore()) {
                    newHighscore = pointsEarned;
                    isNewHighscore = true;
                }

                // using the repository directly to update scores (cleaner architecture)
                userRepository.updateScores(userId, newHighscore, newLoyaltyPoints);

                Gameplay newGameplay = new Gameplay(game, pointsEarned, userId);
                savedGameplay = gameplayRepository.save(newGameplay);

                // log only if there is a new highscore
                if (isNewHighscore) {
                    ActivityLog log = new ActivityLog("GAMEPLAY_NEW_SCORE", "User " + user.getUsername() + " set a new highscore: " + pointsEarned, savedGameplay.getId());
                    logRepository.save(log);
                }

                connection.commit();
            } catch (Exception e) {
                connection.rollback(); // cancel if something fails
                throw e;
            }
        }

        if (isNewHighscore) {
            notifyObservers(new GameplayEvent(ChangeEventType.NEW_HIGHSCORE, savedGameplay));
        }

        return savedGameplay;
    }

    // gets the list of data transfer objects for the admin table
    public List<GameplayDTO> getAllGameplaysWithUsernames() throws SQLException {
        return gameplayRepository.findAllWithUsernames();
    }
}