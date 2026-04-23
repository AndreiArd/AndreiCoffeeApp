module com.andrei.coffee.andreicoffeeapp {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.desktop;

    opens com.andrei.coffee.andreicoffeeapp to javafx.fxml;
    opens com.andrei.coffee.andreicoffeeapp.controller to javafx.fxml;
    opens com.andrei.coffee.andreicoffeeapp.domain to javafx.base;

    exports com.andrei.coffee.andreicoffeeapp;
    exports com.andrei.coffee.andreicoffeeapp.controller;
}