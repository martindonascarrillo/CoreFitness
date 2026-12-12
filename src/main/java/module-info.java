module cl.duoc.corefitness {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens cl.duoc.corefitness to javafx.fxml;
    exports cl.duoc.corefitness;
}