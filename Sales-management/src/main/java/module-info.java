module org.example.proiect_iss {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.xerial.sqlitejdbc;


    opens org.example.proiect_iss to javafx.fxml;
    opens domain to javafx.base;
    exports org.example.proiect_iss;
}