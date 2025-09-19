package com.splitwise;

import com.splitwise.controller.MainController;
import com.splitwise.database.DatabaseManager;
import com.splitwise.service.CurrencyService;
import com.splitwise.service.OCRService;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * Main application class for SplitWise
 * Entry point for the JavaFX application
 */
public class SplitWiseApplication extends Application {
    
    private static final Logger logger = LoggerFactory.getLogger(SplitWiseApplication.class);
    
    @Override
    public void start(Stage primaryStage) {
        try {
            logger.info("Starting SplitWise Application...");
            
            // Initialize database
            DatabaseManager.getInstance().initialize();
            
            // Load main FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main.fxml"));
            Scene scene = new Scene(loader.load(), 1200, 800);
            
            // Set up main controller
            MainController controller = loader.getController();
            controller.setPrimaryStage(primaryStage);
            
            // Configure stage
            primaryStage.setTitle("SplitWise - Smart Expense Splitting");
            primaryStage.setScene(scene);
            primaryStage.setMinWidth(1000);
            primaryStage.setMinHeight(700);
            
            // Set application icon
            try {
                primaryStage.getIcons().add(new Image(getClass().getResourceAsStream("/images/icon.png")));
            } catch (Exception e) {
                logger.warn("Could not load application icon: {}", e.getMessage());
            }
            
            primaryStage.show();
            logger.info("SplitWise Application started successfully");
            
        } catch (IOException e) {
            logger.error("Failed to start application", e);
            System.exit(1);
        }
    }
    
    @Override
    public void stop() {
        logger.info("Shutting down SplitWise Application...");
        DatabaseManager.getInstance().close();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
