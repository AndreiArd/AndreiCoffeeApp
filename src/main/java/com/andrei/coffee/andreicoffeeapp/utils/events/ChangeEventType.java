package com.andrei.coffee.andreicoffeeapp.utils.events;

/**
 * a list of all the specific actions that can trigger a notification
 */
public enum ChangeEventType {
    ORDER_PLACED,
    ORDER_STATUS_UPDATED,
    PRODUCT_ADDED,
    PRODUCT_UPDATED,
    PRODUCT_DELETED,
    REVIEW_ADDED,
    NEW_HIGHSCORE,
    CATEGORY_ADDED,
    CATEGORY_UPDATED,
    CATEGORY_DELETED
}