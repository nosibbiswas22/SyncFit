/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package syncfit;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;
import java.net.URL;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 *
 * @author Nosib Biswas
 */
public class SyncFit extends Application {
    
    @Override
    public void start(Stage primaryStage) {
        Platform.setImplicitExit(false);
        SwingUtilities.invokeLater(() -> new SignIn().setVisible(true));
    }

    static void applyWindowBranding(JFrame window) {
        URL iconUrl = SyncFit.class.getResource("/syncfit/images/syncfit.png");
        if (iconUrl == null) {
            throw new IllegalStateException("Missing app icon resource: /syncfit/images/syncfit.jpg");
        }

        window.setTitle("SyncFit");
        window.setIconImage(new ImageIcon(iconUrl).getImage());
    }

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
    
}
