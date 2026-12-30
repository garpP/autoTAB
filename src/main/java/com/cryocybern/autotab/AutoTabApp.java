package com.cryocybern.autotab;

import com.cryocybern.autotab.db.DatabaseManager;
import com.cryocybern.autotab.ui.MainWindow;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * autoTab - Planilha local de prospecção, leads, lucros e métricas para CryoCybern
 * <p>
 * Execução:
 * - IDE: Run 'main' ou F5
 * - Maven: mvn javafx:run
 * - JAR: java -jar autotab-1.0.0.jar (após mvn package)
 * </p>
 */
public class AutoTabApp extends Application {

    private static final Logger log = LoggerFactory.getLogger(AutoTabApp.class);
    private MainWindow mainWindow;

    @Override
    public void init() {
        try {
            DatabaseManager.initialize();
            log.info("Banco de dados inicializado");
        } catch (Exception e) {
            log.error("Erro ao inicializar banco", e);
            Platform.exit();
        }
    }

    @Override
    public void start(Stage primaryStage) {
        try {
            mainWindow = new MainWindow(primaryStage);
            mainWindow.show();
            log.info("autoTab iniciado com sucesso");
        } catch (Exception e) {
            log.error("Erro ao iniciar interface", e);
            Platform.exit();
        }
    }

    @Override
    public void stop() {
        try {
            if (mainWindow != null) {
                mainWindow.onClose();
            }
            DatabaseManager.shutdown();
            log.info("autoTab finalizado");
        } catch (Exception e) {
            log.error("Erro ao finalizar", e);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}