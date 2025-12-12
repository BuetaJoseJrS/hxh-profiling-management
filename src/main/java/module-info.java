module com.hxh {
    requires javafx.controls;
    requires javafx.fxml;
    
    // NEW: Allow access to Database tools
    requires java.sql;
    requires mysql.connector.j;

    opens com.hxh to javafx.fxml;
    exports com.hxh;
}