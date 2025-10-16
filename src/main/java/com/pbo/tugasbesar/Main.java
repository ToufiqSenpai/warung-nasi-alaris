/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.pbo.tugasbesar;

import javax.swing.*;
import com.formdev.flatlaf.FlatLightLaf;

import com.pbo.tugasbesar.dtos.user.CreateUserDto;
import com.pbo.tugasbesar.managers.FontManagerImpl;
import com.pbo.tugasbesar.services.AuthService;
import com.pbo.tugasbesar.services.AuthServiceImpl;
import com.pbo.tugasbesar.services.UserService;
import com.pbo.tugasbesar.ui.dialogs.ErrorDialog;
import com.pbo.tugasbesar.ui.frames.LoadingFrame;
import com.pbo.tugasbesar.ui.frames.LoginFrame;
import com.pbo.tugasbesar.ui.frames.MainFrame;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.stereotype.Component;

@SpringBootApplication
@Component
@EnableJpaAuditing
public class Main {
    public static final Logger logger = LoggerFactory.getLogger(Main.class);

    // Dependencies
    private final UserService userService;

    public Main(UserService userService) {
        this.userService = userService;
    }

    public static void main(String[] args) {
        // Setup UI
        try {
            FontManagerImpl fontManager = new FontManagerImpl();

            UIManager.setLookAndFeel(new FlatLightLaf());
            UIManager.put("defaultFont", fontManager.get("SF-Pro.ttf").deriveFont(13f));
        } catch (UnsupportedLookAndFeelException ex) {
            logger.error("Failed to set Look and Feel", ex);

            new ErrorDialog(null, "Runtime Error", "Failed to set Look and Feel. Please check your configuration.", ex).setVisible(true);
        }

        LoadingFrame loadingFrame = new LoadingFrame();
        loadingFrame.setVisible(true);

        // Initialize Spring Boot application
        ConfigurableApplicationContext context = SpringApplication.run(Main.class, args);

        // Initialize the main menu frame
        SwingUtilities.invokeLater(() -> {
            AuthService authService = context.getBean(AuthServiceImpl.class);
            Main main = context.getBean(Main.class);
            main.createRootUser();


            loadingFrame.dispose(); // Close the loading frame
            if (authService.getCurrentUser() != null) {
                MainFrame mainFrame = context.getBean(MainFrame.class);
                mainFrame.setVisible(true);
            } else {
                LoginFrame loginFrame = context.getBean(LoginFrame.class);
                loginFrame.setVisible(true);
            }
        });
    }

    public void createRootUser() {
        if (userService.getAllUsers().isEmpty()) {
            try {
                CreateUserDto dto = new CreateUserDto("root", "admin123", "OWNER");

                userService.createUser(dto);

                logger.info("Root user created successfully.");
            } catch (Exception e) {
                logger.error("Failed to create root user", e);
                new ErrorDialog(null, "Initialization Error", "Failed to create root user. Please check your configuration.", e).setVisible(true);
            }
        } else {
            logger.info("Root user already exists, skipping creation.");
        }
    }
}
