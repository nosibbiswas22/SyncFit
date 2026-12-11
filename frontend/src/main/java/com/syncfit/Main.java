package com.syncfit;

import com.syncfit.api.HttpSyncFitApi;
import com.syncfit.data.AppState;
import com.syncfit.ui.DashboardView;
import com.syncfit.ui.LoginView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {
    private AppState state;
    private Scene scene;

    @Override
    public void start(Stage primaryStage) {
        state = new AppState(new HttpSyncFitApi());
        scene = new Scene(LoginView.create(state, this::showApp), 1280, 800);
        scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
        primaryStage.getIcons().add(new javafx.scene.image.Image(
            java.util.Objects.requireNonNull(getClass().getResourceAsStream("/assets/syncfit-emblem.png"))));
        primaryStage.setTitle("SyncFit — Skills Meet Opportunity");
        primaryStage.setMinWidth(1000);
        primaryStage.setMinHeight(680);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void showApp() {
        DashboardView dashboard = new DashboardView(state, scene, () -> {
            scene.setRoot(LoginView.create(state, this::showApp));
        });
        scene.setRoot(dashboard.create());
    }

    public static void main(String[] args) {
        launch(args);
    }
}
