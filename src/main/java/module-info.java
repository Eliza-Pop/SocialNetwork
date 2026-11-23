module Social.Network.main {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    exports Entitati;
    exports Entitati.Validator;
    exports Excepti;
    exports Factory;
    exports Repository;
    exports Repository.Db;
    exports Repository.Memorie;
    exports Repository.Memorie.Fisier;
    exports Service;
    exports UI;
    exports util.paging;
    exports org.example;
    opens org.example to javafx.fxml , javafx.graphics;
    opens Entitati to javafx.base;
}