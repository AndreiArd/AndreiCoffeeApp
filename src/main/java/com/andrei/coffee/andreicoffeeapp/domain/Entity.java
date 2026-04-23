package com.andrei.coffee.andreicoffeeapp.domain;

/**
 * generic interface for all entities
 *
 * @param <ID> the type of the id
 */
public interface Entity<ID> {
    ID getId();
    void setId(ID id);
}