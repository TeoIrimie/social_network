module org.socialnetwork {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.postgresql.jdbc;

    opens org to javafx.fxml, javafx.graphics;

    //sa aiba voie sa apeleze gettere si setter din utilizator si cerereprt
    opens org.domain to javafx.base, javafx.fxml;

    //si pt controler
    opens org.controller to javafx.fxml;

    exports org;
    exports org.domain;

    //si asta
    exports org.controller;
}