module Final_Fall2026_RananjayChauhan {
    requires javafx.controls;
    requires java.sql;

    opens application to javafx.graphics, javafx.base;
    exports application;
}