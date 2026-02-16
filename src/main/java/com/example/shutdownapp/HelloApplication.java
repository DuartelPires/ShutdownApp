package com.example.shutdownapp;

import java.io.File;
import javafx.scene.input.ContextMenuEvent;
import javafx.event.Event;
import java.net.URL;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region; // FIX: Ensure this is javafx.scene.layout
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration; // Added missing import

public class HelloApplication extends Application {
    private double xOffset = 0;
    private double yOffset = 0;

    private int seconds = 0;
    private int minutes = 0;
    private int hours = 0;

    public static void main(String[] args) throws Exception {
        launch(args);
    }

    // --- MÉTODOS AUXILIARES ---
    private void setupNumericInput(TextField textField, int maxLimit) {
        textField.addEventFilter(ContextMenuEvent.CONTEXT_MENU_REQUESTED, Event::consume);

        textField.setTextFormatter(new TextFormatter<>(change -> {
            String newText = change.getControlNewText();
            if (newText.isEmpty()) return change;
            if (!newText.matches("[0-9]*")) return null;

            try {
                int value = Integer.parseInt(newText);
                if (value > maxLimit || newText.length() > 2) return null;
            } catch (NumberFormatException e) {
                return null;
            }
            return change;
        }));
    }


    private void handleHoraScroll(ScrollEvent event, TextField input, int maxLimit) {
        if (input.getText().isEmpty()) return;
        int hora = Integer.parseInt(input.getText());

        if (event.getDeltaY() > 0) {
            if (hora + 1 <= maxLimit) {
                input.setText(String.valueOf(hora + 1));
            }
        } else if (event.getDeltaY() < 0) {
            if (hora - 1 >= 0) {
                input.setText(String.valueOf(hora - 1));
            }
        }
    }

    private VBox createTopSection(Stage primaryStage) {
        VBox container = new VBox();

        // --- TITLE BAR ---
        HBox titleBar = new HBox();
        titleBar.setAlignment(Pos.CENTER_RIGHT);
        titleBar.setPadding(new Insets(10, 15, 10, 15));
        titleBar.getStyleClass().add("title-bar");

        Label windowTitle = new Label("Shutdown Timer");
        windowTitle.setStyle("-fx-text-fill: #6c7293; -fx-font-size: 12px;");

        HBox spacer = new HBox();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeBtn = new Button("✕");
        closeBtn.getStyleClass().add("close-button");
        closeBtn.setOnAction(e -> {
            cancelShutdownSystem();
            primaryStage.close();
        });

        titleBar.getChildren().addAll(windowTitle, spacer, closeBtn);

        // --- Arrastar janela ---
        titleBar.setOnMousePressed(event -> {
            xOffset = event.getSceneX();
            yOffset = event.getSceneY();
        });

        titleBar.setOnMouseDragged(event -> {
            primaryStage.setX(event.getScreenX() - xOffset);
            primaryStage.setY(event.getScreenY() - yOffset);
        });

        // --- CONTENT CONTAINER ---
        VBox contentContainer = new VBox();
        contentContainer.setPadding(new Insets(30, 20, 30, 20));
        contentContainer.setSpacing(25);
        contentContainer.setAlignment(Pos.CENTER);

        // --- ICON ---
        StackPane headerIcon = new StackPane();

        Rectangle bgIcon = new Rectangle(54, 54);
        bgIcon.setArcWidth(16);
        bgIcon.setArcHeight(16);
        bgIcon.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#3E1D37")),
                new Stop(1, Color.web("#20152B"))
        ));
        bgIcon.setStroke(Color.web("#5C2E50"));
        bgIcon.setStrokeWidth(1);

        Label iconSymbol = new Label("⏻");
        iconSymbol.setStyle("-fx-text-fill: #ff5e57; -fx-font-size: 24px; -fx-translate-y: -1px;");

        headerIcon.getChildren().addAll(bgIcon, iconSymbol);
        headerIcon.setEffect(new DropShadow(15, Color.web("#ff5e5740")));

        Label titleLabel = new Label("Shutdown Timer");
        titleLabel.getStyleClass().add("title-label");
        VBox.setMargin(titleLabel, new Insets(-10, 0, 0, 0));

        contentContainer.getChildren().addAll(headerIcon, titleLabel);
        container.getChildren().addAll(titleBar, contentContainer);

        return container;
    }

    private Button createQuickButton(String icon, String text) {
        Button btn = new Button();
        btn.getStyleClass().add("quickButton");

        btn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(btn, Priority.ALWAYS);

        Label iconLabel = new Label(icon);
        iconLabel.getStyleClass().add("quick-icon");

        Label textLabel = new Label(text);
        textLabel.getStyleClass().add("quick-text");

        HBox content = new HBox(8);
        content.setAlignment(Pos.CENTER);
        content.getChildren().addAll(iconLabel, textLabel);

        btn.setGraphic(content);
        return btn;
    }

    private void setTimerValues(String hVal, String mVal, String sVal, TextField hourLabel, TextField minuteLabel, TextField secondLabel) {
        hours = Integer.parseInt(hVal);
        minutes = Integer.parseInt(mVal);
        seconds = Integer.parseInt(sVal);

        hourLabel.setText(hVal);
        minuteLabel.setText(mVal);
        secondLabel.setText(sVal);
    }

    private Scene prepareForSecondScene(Stage stage, Scene previousScene, TextField hourLabel, TextField minuteLabel, TextField secondLabel) {
        // Safety checks for empty fields
        String hText = hourLabel.getText().isEmpty() ? "0" : hourLabel.getText();
        String mText = minuteLabel.getText().isEmpty() ? "0" : minuteLabel.getText();
        String sText = secondLabel.getText().isEmpty() ? "0" : secondLabel.getText();

        int hora = Integer.parseInt(hText);
        int minuto = Integer.parseInt(mText);
        int segundo = Integer.parseInt(sText);

        if(hora == 0 && minuto == 0 && segundo == 0){
            return previousScene;
        }

        this.hours = hora;
        this.minutes = minuto;
        this.seconds = segundo;

        long totalSeconds = hours * 3600 + minutes * 60 + seconds;
        startShutdownSystem(totalSeconds);

        return createSecondScene(stage, previousScene);
    }

    private Timeline iniciarAnimacao(long totalSeconds, Label timerNumbers, Rectangle progressFill, Label progressPercent, double larguraTotal) {
        long durationMillis = totalSeconds * 1000;
        long startTime = System.currentTimeMillis();

        Timeline timeline = new Timeline();

        KeyFrame keyFrame = new KeyFrame(Duration.millis(1000.0/24.0), event -> {
            long now = System.currentTimeMillis();
            long elapsedMillis = now - startTime;
            long remainingMillis = durationMillis - elapsedMillis;

            if (remainingMillis <= 0) {
                timeline.stop();
                timerNumbers.setText("00:00:00");
                progressPercent.setText("100%");
                progressFill.setWidth(larguraTotal);
                System.out.println("SHUTDOWN!");
                return;
            }

            long secondsLeft = remainingMillis / 1000;
            long h = secondsLeft / 3600;
            long m = (secondsLeft % 3600) / 60;
            long s = secondsLeft % 60;
            timerNumbers.setText(String.format("%02d:%02d:%02d", h, m, s));

            double progresso = (double) elapsedMillis / durationMillis;
            if (progresso > 1.0) progresso = 1.0;

            progressFill.setWidth(larguraTotal * progresso);
            progressPercent.setText(String.format("%.0f%%", progresso * 100));
        });

        timeline.getKeyFrames().add(keyFrame);
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();

        return timeline;
    }

    private void cancelShutdownSystem() {
        String os = System.getProperty("os.name").toLowerCase();
        try {
            if (os.contains("win")) {
                new ProcessBuilder("cmd.exe", "/c", "shutdown -a").start();
            } else if (os.contains("nix") || os.contains("nux") || os.contains("mac")) {
                new ProcessBuilder("/bin/bash", "-c", "shutdown -c").start();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void startShutdownSystem(long totalSeconds){
        String os = System.getProperty("os.name").toLowerCase();
        try {
            if (os.contains("win")) {
                new ProcessBuilder("cmd.exe", "/c", "shutdown -s -t " + totalSeconds).start();
            } else if (os.contains("nix") || os.contains("nux") || os.contains("mac")) {
                new ProcessBuilder("/bin/bash", "-c", "shutdown -h +" + (totalSeconds / 60)).start();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // --- LOADING CSS HELPER ---
    private void loadCSS(Scene scene) {
        URL cssUrl = getClass().getResource("/styles.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
            System.out.println("CSS carregado com sucesso");
        } else {
            System.err.println("CSS NÃO ENCONTRADO no classpath!");
        }
    }

    private Scene createSecondScene(Stage stage, Scene previousScene) {
        long totalSeconds = hours * 3600 + minutes * 60 + seconds;

        VBox root = new VBox();
        root.getStyleClass().add("root-container");

        Scene scene = new Scene(root, 420, 560);
        scene.setFill(javafx.scene.paint.Color.TRANSPARENT);

        loadCSS(scene);

        VBox topSection = createTopSection(stage);
        VBox contentContainer = (VBox) topSection.getChildren().get(1);

        // --- TIMER DISPLAY ---
        VBox timerContainer = new VBox(10);
        timerContainer.setAlignment(Pos.CENTER);
        timerContainer.setPadding(new Insets(25, 0, 0, 0));

        VBox timerContainerLabel = new VBox(25);
        Label timerLabel = new Label("TIME REMAINING");
        timerContainerLabel.setAlignment(Pos.CENTER);
        timerLabel.getStyleClass().add("timer-label");
        timerContainerLabel.getChildren().add(timerLabel);

        Region glowLayer = new Region();
        glowLayer.setStyle("-fx-background-color: radial-gradient(center 50% 50%, radius 50%, rgba(239, 68, 68, 0.25) 0%, rgba(168, 85, 247, 0.25) 30%, transparent 100%);");
        glowLayer.setEffect(new GaussianBlur(70));
        glowLayer.setMaxSize(300, 100);

        Label timerNumbers = new Label(String.format("%02d:%02d:%02d", hours, minutes, seconds));
        timerNumbers.setAlignment(Pos.CENTER);
        timerNumbers.getStyleClass().add("timer-numbers");

        StackPane timerContainerNumbers = new StackPane();
        timerContainerNumbers.getChildren().addAll(glowLayer, timerNumbers);
        timerContainer.getChildren().addAll(timerContainerLabel, timerContainerNumbers);

        // --- PROGRESS BAR ---
        VBox progressContainer = new VBox(10);
        progressContainer.setAlignment(Pos.CENTER);

        double BAR_WIDTH = 340.0;

        VBox progressBar = new VBox();
        progressBar.setMinWidth(BAR_WIDTH);
        progressBar.setMaxWidth(BAR_WIDTH);
        progressBar.setPrefHeight(8);
        progressBar.setStyle("-fx-background-color: #151A33; -fx-background-radius: 10px;");

        Rectangle progressFill = new Rectangle(0, 8);
        progressFill.setArcWidth(8);
        progressFill.setArcHeight(8);

        progressFill.setFill(new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#ff5e57")),
                new Stop(1, Color.web("#ff2a68"))
        ));

        progressFill.setWidth(0);
        progressBar.getChildren().add(progressFill);

        HBox progressLabels = new HBox();
        progressLabels.setMaxWidth(BAR_WIDTH);

        Label progressPercent = new Label("0%");
        progressPercent.getStyleClass().add("progress-label");

        Label totalTime = new Label(String.format("%02d:%02d:%02d total", hours, minutes, seconds));
        totalTime.getStyleClass().add("progress-label");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        progressLabels.getChildren().addAll(progressPercent, spacer, totalTime);

        progressContainer.getChildren().addAll(progressBar, progressLabels);

        // --- BUTTONS ---
        Button backBtn = new Button("");
        backBtn.getStyleClass().add("back-button");
        Label btnIconLabel = new Label("X"); btnIconLabel.getStyleClass().add("backBtn-icon");
        Label btnTextLabel = new Label("Cancel Shutdown"); btnTextLabel.getStyleClass().add("backBtn-text");
        HBox buttonContent = new HBox(8); buttonContent.setAlignment(Pos.CENTER);
        buttonContent.getChildren().addAll(btnIconLabel, btnTextLabel);
        backBtn.setGraphic(buttonContent);
        backBtn.setMaxWidth(Double.MAX_VALUE);
        VBox.setMargin(backBtn, new Insets(32, 0, 0, 0));

        // --- ANIMATION ---
        Timeline timeline = iniciarAnimacao(totalSeconds, timerNumbers, progressFill, progressPercent, BAR_WIDTH);

        backBtn.setOnAction(e -> {
            timeline.stop();
            stage.setScene(previousScene);
            cancelShutdownSystem();
        });

        contentContainer.getChildren().addAll(timerContainer, progressContainer, backBtn);
        root.getChildren().add(topSection);

        return scene;
    }


    @Override
    public void start(Stage primaryStage) throws Exception {

        primaryStage.initStyle(StageStyle.TRANSPARENT);

        VBox root = new VBox();
        root.getStyleClass().add("root-container");

        Scene scene = new Scene(root, 420, 560);
        scene.setFill(javafx.scene.paint.Color.TRANSPARENT);

        // --- INPUTS ---
        HBox inputsContainer = new HBox(15);
        inputsContainer.setAlignment(Pos.CENTER);

        // Hours
        VBox boxHora = new VBox(5);
        boxHora.setAlignment(Pos.CENTER);
        TextField input1 = new TextField("0");
        input1.getStyleClass().add("text-field");
        setupNumericInput(input1, 23);
        Label hourLabel = new Label("HOURS");
        hourLabel.getStyleClass().add("input-label");
        boxHora.getChildren().addAll(input1, hourLabel);
        boxHora.setOnScroll(event -> handleHoraScroll(event, input1, 23));

        // Minutes
        VBox boxMin = new VBox(5);
        boxMin.setAlignment(Pos.CENTER);
        TextField input2 = new TextField("0");
        input2.getStyleClass().add("text-field");
        setupNumericInput(input2, 59);
        Label minuteLabel = new Label("MIN");
        minuteLabel.getStyleClass().add("input-label");
        boxMin.getChildren().addAll(input2, minuteLabel);
        boxMin.setOnScroll(event -> handleHoraScroll(event, input2, 59));

        // Seconds
        VBox boxSec = new VBox(5);
        boxSec.setAlignment(Pos.CENTER);
        TextField input3 = new TextField("0");
        input3.getStyleClass().add("text-field");
        setupNumericInput(input3, 59);
        Label secondLabel = new Label("SEC");
        secondLabel.getStyleClass().add("input-label");
        boxSec.getChildren().addAll(input3, secondLabel);
        boxSec.setOnScroll(event -> handleHoraScroll(event, input3, 59));

        inputsContainer.getChildren().addAll(boxHora, boxMin, boxSec);

        // --- QUICK SELECT ---
        VBox buttonSectionDiv = new VBox(10);

        HBox quickHeader = new HBox(6);
        quickHeader.setAlignment(Pos.CENTER_LEFT);

        Label lightningIcon = new Label("⚡");
        lightningIcon.setStyle("-fx-text-fill: #90A1B9; -fx-font-size: 18px;");

        Label QuickSelectLabel = new Label("QUICK SELECT");
        QuickSelectLabel.getStyleClass().add("section-header");

        quickHeader.getChildren().addAll(lightningIcon, QuickSelectLabel);

        // Row 1
        HBox buttonsSectionFirst = new HBox(8);
        buttonsSectionFirst.setAlignment(Pos.CENTER);
        Button b1 = createQuickButton("⏱", "30 min");
        Button b2 = createQuickButton("⏱", "1 hour");
        b1.setOnAction(e -> setTimerValues("0", "30", "0", input1, input2, input3));
        b2.setOnAction(e -> setTimerValues("1", "0", "0", input1, input2, input3));
        buttonsSectionFirst.getChildren().addAll(b1, b2);

        // Row 2
        HBox buttonsSectionSecond = new HBox(8);
        buttonsSectionSecond.setAlignment(Pos.CENTER);
        Button b3 = createQuickButton("⏱", "2 hours");
        Button b4 = createQuickButton("⏱", "3 hours");
        b3.setOnAction(e -> setTimerValues("2", "0", "0", input1, input2, input3));
        b4.setOnAction(e -> setTimerValues("3", "0", "0", input1, input2, input3));
        buttonsSectionSecond.getChildren().addAll(b3, b4);

        buttonSectionDiv.getChildren().addAll(quickHeader, buttonsSectionFirst, buttonsSectionSecond);


        // --- START BUTTON ---
        Button actionButton = new Button("");
        actionButton.setId("action-button");

        Label btnIconLabel = new Label("⏻");
        btnIconLabel.getStyleClass().add("btn-icon");

        Label btnTextLabel = new Label("Start Timer");
        btnTextLabel.getStyleClass().add("btn-text");

        HBox buttonContent = new HBox(8);
        buttonContent.setAlignment(Pos.CENTER);
        buttonContent.getChildren().addAll(btnIconLabel, btnTextLabel);

        actionButton.setGraphic(buttonContent);
        actionButton.setMaxWidth(Double.MAX_VALUE);

        actionButton.setOnMouseReleased(e ->
                primaryStage.setScene(prepareForSecondScene(primaryStage, scene, input1, input2, input3)));


        // --- ASSEMBLE ---
        VBox topSection = createTopSection(primaryStage);
        VBox contentContainer = (VBox) topSection.getChildren().get(1);

        contentContainer.getChildren().addAll(
                inputsContainer,
                buttonSectionDiv,
                actionButton
        );

        root.getChildren().add(topSection);

        loadCSS(scene);

        primaryStage.setTitle("Shutdown Timer");
        primaryStage.setScene(scene);
        primaryStage.show();
    }
}
