module com.syncfit {
    requires javafx.controls;
    requires com.google.gson;
    requires java.net.http;

    exports com.syncfit;
    opens com.syncfit.model to com.google.gson;
}
