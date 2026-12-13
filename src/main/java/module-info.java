module Social.Network.main {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.desktop;
    requires java.management;
    requires jdk.httpserver;
    exports Entitati;
    exports Entitati.Validator;
    exports Excepti;
    exports Factory;
    exports Repository;
    exports Raport;
    exports Repository.Db;
    exports Repository.Memorie;
    exports Repository.Memorie.Fisier;
    exports Service;
    exports UI;
    exports Controller;
    exports util.paging;
    exports org.example;
    exports util.observer;
    opens org.example to javafx.fxml , javafx.graphics;
    opens Entitati to javafx.base;
    opens Controller to javafx.fxml;
}