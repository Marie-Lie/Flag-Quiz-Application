package application;

import javafx.animation.*;
import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Main extends Application {

    private int starsNb, levelNb;
    private TextField userNameField;
    private Text errorMsg, settingsErrorMsg;
    private Scene sceneHome, sceneUser, sceneLoading, scenePlay, sceneSettings, sceneClassic, sceneColor, sceneTrueFalse;
    private Stage stage;
    private Button enterBtn, playBtn, settingsBtn, classicBtn, colorBtn, trueFalseBtn, backPlayBtn, backSettingsBtn, submitBtn;
    private MediaPlayer mediaPlayer;
    private boolean isMusicOn = true; // default to ON
    
    private TextField answerField;
    private Label classicScoreLabel, colorScoreLabel;
    private Label classicFeedbackLabel;
    private ImageView classicFlagImage;
    private List<String> classicFlags;
    private List<String> classicAnswers;
    private int[] currentIndex = {0};
    private int[] score = {0};

    private Label nameLabel, starsLabelHome, starsPlayLabel, levelPlayLabel, levelLabelHome, namePlayLabel;

    private Button btnColor;
    private List<String> colorFlags;
    private List<String> colorAnswers;
    private List<List<String>> colorChoices;
    private ImageView colorFlagImage;
    private List<Button> colorButtons;
    private Label colorFeedbackLabel;
    private Runnable loadNextFlagColor;

    private Button trueBtn, falseBtn;
    private ImageView tfFlagImage;
    private Label tfFeedbackLabel;
    private List<String> tfFlags;
    private List<Boolean> tfAnswers;
    private List<String> tfQuestions;
    private List<String> tfActualFlag;
    private int[] currentTfIndex = {0};
    private Label tfScoreLabel;
    private Runnable loadNextTfFlag;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        //method (for each scene...)
        setupLoadingScene();
        setupUserScene();
        setupHomeScene();
        setupPlayScene();
        setupSettingsScene();
        setupClassicScene(stage);
        setupColorScene(stage);
        setupTrueFalseScene(stage);
        
        // Setup background music
        URL music = getClass().getResource("/ressources/audio/music.mp3");
        Media backgroundMusic = new Media(music.toString()); //convert url to string (since media only accepts a string)
        mediaPlayer = new MediaPlayer(backgroundMusic); // create MediaPlayer responsible for the play back of the audio
        mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE); // loop forever
        mediaPlayer.play();

        //get the icon that will represent the logo of the game
        Image logoIcon = new Image(getClass().getResource("/ressources/images/logo.png").toExternalForm());

        stage.getIcons().add(logoIcon); //add the logo as the icon of the stage
        stage.setTitle("Guess The Flag"); //add the game name as title for the stage
        stage.setScene(sceneLoading);
        stage.show();
    }

    private void setupLoadingScene() {
        //Load the background image
        Image backgroundLoading = new Image(getClass().getResource("/ressources/images/backgroundOutside.jpg").toExternalForm());
        ImageView backgroundLoadingImage = new ImageView(backgroundLoading);
        backgroundLoadingImage.setPreserveRatio(false);  // Make sure it fills the space

        // Breathing animation
        ScaleTransition breathe = new ScaleTransition(Duration.seconds(3), backgroundLoadingImage);
        //The animation starts at 100% of its original width and height
        breathe.setFromX(1.0);
        breathe.setFromY(1.0);
        //target scale, zoom in 5%
        breathe.setToX(1.05);
        breathe.setToY(1.05);
        breathe.setAutoReverse(true); // Zoom out again
        breathe.setCycleCount(Timeline.INDEFINITE); // Loop forever
        breathe.play(); //play the animation

        //Adding a label with the game name and styling it
        Label gameName = new Label("Guess The Flag");
        gameName.setFont(Font.font("Agency FB", FontWeight.BOLD, 96));
        gameName.setTextFill(Color.WHITE);
        StackPane.setAlignment(gameName, Pos.TOP_CENTER);

        //Add a progress bar that should be loading
        ProgressBar loadingBar = new ProgressBar(0); // starts at 0%
        loadingBar.setPrefWidth(300);
        loadingBar.setStyle("-fx-accent: #ff6f91;");
        VBox.setMargin(loadingBar, new Insets(450, 0, 0, 0));

        // initialize the timeline variable (it control the animation of the progress bar)
        final Timeline timeline = new Timeline();

        /* Create a KeyFrame that repeats every 50 milliseconds
        ( it update the progress bar's value and check if it has completed) */
        KeyFrame keyFrame = new KeyFrame(Duration.millis(50), event -> {

            double progress = loadingBar.getProgress(); //Retrieves the current progress of the ProgressBar
            progress += 0.01; //increase the progress bar by 1%
            loadingBar.setProgress(progress); //updates it with the new value

            // when it's full, switch scene (Checks if the progress has reached or exceeded 100%)
            if (progress >= 1.0) {
                // Stop the timeline after progress reaches 100%
                timeline.stop(); 

                // Go to the next scene
                stage.setScene(sceneUser);
            }
        });

        // Create timeline to run the keyFrame animation
        timeline.getKeyFrames().add(keyFrame);

        timeline.setCycleCount(100); //updating by 1% per frame and stopping it manually when it reaches 100%
        //Starts the animation by playing the Timeline.
        timeline.play();

        StackPane spLoading = new StackPane();

        VBox vboxLoading = new VBox(20);
        vboxLoading.setAlignment(Pos.CENTER);
        vboxLoading.getChildren().add(loadingBar);

        spLoading.getChildren().add(backgroundLoadingImage);
        spLoading.getChildren().add(gameName);
        spLoading.getChildren().add(vboxLoading);

        //create the loading scene
        sceneLoading = new Scene(spLoading, 600, 600);

        //bind ImageView's size to the Scene's size to make it responsive
        backgroundLoadingImage.fitWidthProperty().bind(sceneLoading.widthProperty());
        backgroundLoadingImage.fitHeightProperty().bind(sceneLoading.heightProperty());

    }

    private void setupUserScene() {
        //Load the background image
        Image backgroundUser = new Image(getClass().getResource("/ressources/images/backgroundOutside.jpg").toExternalForm());
        ImageView backgroundUserImage = new ImageView(backgroundUser);
        backgroundUserImage.setPreserveRatio(false);  // Make sure it fills the space

        // Breathing animation
        ScaleTransition breathe = new ScaleTransition(Duration.seconds(3), backgroundUserImage);
        breathe.setFromX(1.0);
        breathe.setFromY(1.0);
        breathe.setToX(1.05); // Zoom in 5%
        breathe.setToY(1.05);
        breathe.setAutoReverse(true); // Zoom out again
        breathe.setCycleCount(Timeline.INDEFINITE); // Loop forever
        breathe.play();

        //to make sure the background image is sent backwards
        StackPane spUser = new StackPane();

        //Adding a label with the game name and styling it
        Label gameName = new Label("Guess The Flag");
        gameName.setFont(Font.font("Agency FB", FontWeight.BOLD, 96));
        gameName.setTextFill(Color.WHITE);
        StackPane.setAlignment(gameName, Pos.TOP_CENTER);

        //create a user
        Label userName = new Label("\uD83E\uDDD1\u200D Username:");
        userName.setTextFill(Color.WHITE);
        userName.setStyle("-fx-font-weight: bold; -fx-font-size: 30px; -fx-background-color: rgba(255, 105, 180, 0.3);");
        StackPane.setAlignment(userName, Pos.CENTER_LEFT);
        StackPane.setMargin(userName, new Insets(0, 0, 100, 92));

        //textField where the user enter his username
        userNameField = new TextField();
        userNameField.setPrefHeight(40);
        userNameField.setFont(Font.font("Arial", FontWeight.BOLD, 30));
        StackPane.setAlignment(userNameField, Pos.CENTER);
        StackPane.setMargin(userNameField, new Insets(0, 100, 98, 300));
        userNameField.setStyle("-fx-background-color: rgba(255, 255, 255, 0.7);");

        //button that takes the user to the next scene
        enterBtn = new Button("Enter \uD83D\uDDFA");
        enterBtn.setStyle("-fx-background-color: #ff6f91; -fx-opacity: 0.8; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px;");
        StackPane.setMargin(enterBtn, new Insets(0, 0, 50, 0));
        StackPane.setAlignment(enterBtn, Pos.BOTTOM_CENTER);

        //hover effects
        enterBtn.setOnMouseEntered(event -> {
            enterBtn.setCursor(Cursor.HAND);
            enterBtn.setStyle("-fx-background-color: #e75480; -fx-opacity: 0.8; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px;");
        });

        //hover effects
        enterBtn.setOnMouseExited(event -> {
            enterBtn.setCursor(Cursor.DEFAULT);
            enterBtn.setStyle("-fx-background-color: #ff6f91; -fx-opacity: 0.8; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px;");
        });

        //hover effects
        enterBtn.setOnMousePressed(event -> {
            enterBtn.setCursor(Cursor.WAIT);
        });

        //error message displayed when requirements not met
        errorMsg = new Text();
        errorMsg.setFill(Color.PINK);
        errorMsg.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        StackPane.setAlignment(errorMsg, Pos.BOTTOM_CENTER);
        StackPane.setMargin(errorMsg, new Insets(0, 0, 20, 0));

        //add the content to the scene
        spUser.getChildren().addAll(backgroundUserImage, gameName, userName, userNameField, enterBtn, errorMsg);

        //create the user scene
        sceneUser = new Scene(spUser, 600, 600);

        // Bind ImageView's size to Scene's size to make it responsive
        backgroundUserImage.fitWidthProperty().bind(sceneUser.widthProperty());
        backgroundUserImage.fitHeightProperty().bind(sceneUser.heightProperty());
    }

    private void setupHomeScene() {
        //Load background image
        Image backgroundHome = new Image(getClass().getResource("/ressources/images/backgroundInside.jpg").toExternalForm());
        ImageView backgroundHomeImage = new ImageView(backgroundHome);
        backgroundHomeImage.setOpacity(0.5);
        backgroundHomeImage.setPreserveRatio(false); // Make sure it fills the space

        // Breathing animation
        ScaleTransition breathe = new ScaleTransition(Duration.seconds(2), backgroundHomeImage);
        breathe.setFromX(1.0);
        breathe.setFromY(1.0);
        breathe.setToX(1.07); // Zoom in 5%
        breathe.setToY(1.07);
        breathe.setAutoReverse(true); // Zoom out again
        breathe.setCycleCount(Timeline.INDEFINITE); // Loop forever
        breathe.play();

        StackPane spHome = new StackPane();

        //A label will be displayed on the top of the home scene with the username the user entered earlier
        nameLabel = new Label();
        nameLabel.setTextFill(Color.DARKBLUE);
        nameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 25));
        nameLabel.setStyle("-fx-border-color: DARKBLUE; -fx-pref-width: 160px; -fx-border-radius: 15;");
        StackPane.setAlignment(nameLabel, Pos.TOP_LEFT);
        StackPane.setMargin(nameLabel, new Insets(20, 0, 0, 38));

        //add user Icon next to nameLabel
        ImageView userIcon = new ImageView(new Image(getClass().getResource("/ressources/images/user.png").toExternalForm()));
        userIcon.setFitWidth(50);
        userIcon.setFitHeight(50);
        StackPane.setAlignment(userIcon, Pos.TOP_LEFT);
        StackPane.setMargin(userIcon, new Insets(10, 0, 0, 10));

        //A label will be displayed on the top of the home scene with the number of stars the user has
        starsNb = 0;
        starsLabelHome = new Label();
        starsLabelHome.setText("      " + starsNb + "  ");
        starsLabelHome.setTextFill(Color.DARKBLUE);
        starsLabelHome.setFont(Font.font("Arial", FontWeight.BOLD, 25));
        starsLabelHome.setStyle("-fx-border-color: DARKBLUE; -fx-pref-width: 140px; -fx-border-radius: 15;");
        StackPane.setAlignment(starsLabelHome, Pos.TOP_CENTER);
        StackPane.setMargin(starsLabelHome, new Insets(20, 0, 0, 38));

        //add star Icon next to starsLabel
        ImageView starIcon = new ImageView(new Image(getClass().getResource("/ressources/images/star.png").toExternalForm()));
        starIcon.setFitWidth(50);
        starIcon.setFitHeight(50);
        StackPane.setAlignment(starIcon, Pos.TOP_CENTER);
        StackPane.setMargin(starIcon, new Insets(10, 100, 0, 0));

        //A label will be displayed on the top of the home scene with the level of the user
        levelNb = 1;
        levelLabelHome = new Label();
        levelLabelHome.setText("      " + levelNb + "  ");
        levelLabelHome.setTextFill(Color.DARKBLUE);
        levelLabelHome.setFont(Font.font("Arial", FontWeight.BOLD, 25));
        levelLabelHome.setStyle("-fx-border-color: DARKBLUE; -fx-pref-width: 140px; -fx-border-radius: 15;");
        StackPane.setAlignment(levelLabelHome, Pos.TOP_RIGHT);
        StackPane.setMargin(levelLabelHome, new Insets(20, 20, 0, 0));

        //add star Icon next to starsLabel
        ImageView levelIcon = new ImageView(new Image(getClass().getResource("/ressources/images/level.png").toExternalForm()));
        levelIcon.setFitWidth(50);
        levelIcon.setFitHeight(50);
        StackPane.setAlignment(levelIcon, Pos.TOP_RIGHT);
        StackPane.setMargin(levelIcon, new Insets(10, 130, 0, 0));

        //button that takes the user to the game modes scene
        playBtn = new Button("Play \uD83D\uDE80");
        playBtn.setStyle("-fx-background-color: dodgerblue; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px;");
        StackPane.setMargin(playBtn, new Insets(0, 0, 100, 0));
        StackPane.setAlignment(playBtn, Pos.CENTER);

        //button that takes the user to the settings scene
        settingsBtn = new Button("Settings \uD83D\uDEE0");
        settingsBtn.setStyle("-fx-background-color: dodgerblue; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px;");
        StackPane.setMargin(settingsBtn, new Insets(150, 0, 0, 0));
        StackPane.setAlignment(settingsBtn, Pos.CENTER);

        //hover effects
        playBtn.setOnMouseEntered(event -> {
            playBtn.setCursor(Cursor.HAND);
            playBtn.setStyle("-fx-background-color: blue; -fx-opacity: 0.8; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px;");
        });

        //hover effects
        playBtn.setOnMouseExited(event -> {
            playBtn.setCursor(Cursor.DEFAULT);
            playBtn.setStyle("-fx-background-color: dodgerblue; -fx-opacity: 0.8; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px;");
        });

        //hover effects
        playBtn.setOnMousePressed(event -> {
            playBtn.setCursor(Cursor.WAIT);
        });

        //hover effects
        settingsBtn.setOnMouseEntered(event -> {
            settingsBtn.setCursor(Cursor.HAND);
            settingsBtn.setStyle("-fx-background-color: blue; -fx-opacity: 0.8; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px;");
        });

        //hover effects
        settingsBtn.setOnMouseExited(event -> {
            settingsBtn.setCursor(Cursor.DEFAULT);
            settingsBtn.setStyle("-fx-background-color: dodgerblue; -fx-opacity: 0.8; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px;");
        });

        //hover effects
        settingsBtn.setOnMousePressed(event -> {
            settingsBtn.setCursor(Cursor.WAIT);
        });

        //add content to scene
        spHome.getChildren().addAll(backgroundHomeImage, nameLabel, userIcon, starsLabelHome, starIcon, levelLabelHome, levelIcon, playBtn, settingsBtn);

        //create the scene
        sceneHome = new Scene(spHome, 600, 600);

        //bind ImageView's size to the Scene's size to make it responsive
        backgroundHomeImage.fitWidthProperty().bind(sceneHome.widthProperty());
        backgroundHomeImage.fitHeightProperty().bind(sceneHome.heightProperty());

        //set button on action, if textField empty: error message, if not: takes the user to the home scene
        enterBtn.setOnAction(evt -> {
            String u = userNameField.getText();
            if (u.isBlank()) {
                errorMsg.setText("Username is required!");
            } else if (u.length() > 10) {
                errorMsg.setText("Username is too long!");
            } else {
                nameLabel.setText("    " + u + "  ");
                PauseTransition pause = new PauseTransition(Duration.seconds(1));
                pause.setOnFinished(e -> stage.setScene(sceneHome));
                pause.play();
            }
        });

    }

    private void setupPlayScene() {
        //Load background image
        Image backgroundPlay = new Image(getClass().getResource("/ressources/images/backgroundInside.jpg").toExternalForm());
        ImageView backgroundPlayImage = new ImageView(backgroundPlay);
        backgroundPlayImage.setOpacity(0.5);
        backgroundPlayImage.setPreserveRatio(false); // Make sure it fills the space

        // Breathing animation
        ScaleTransition breathe = new ScaleTransition(Duration.seconds(3), backgroundPlayImage);
        //The animation starts at 100% of its original width and height
        breathe.setFromX(1.0);
        breathe.setFromY(1.0);
        //target scale, zoom in 5%
        breathe.setToX(1.05);
        breathe.setToY(1.05);
        breathe.setAutoReverse(true); // Zoom out again
        breathe.setCycleCount(Timeline.INDEFINITE); // Loop forever
        breathe.play(); //play the animation

        StackPane spPlay = new StackPane();

        //A label will be displayed on the top of the home play with the username the user entered earlier
        namePlayLabel = new Label();
        namePlayLabel.setTextFill(Color.DARKBLUE);
        namePlayLabel.setFont(Font.font("Arial", FontWeight.BOLD, 25));
        namePlayLabel.setStyle("-fx-border-color: DARKBLUE; -fx-pref-width: 160px; -fx-border-radius: 15;");
        StackPane.setAlignment(namePlayLabel, Pos.TOP_LEFT);
        StackPane.setMargin(namePlayLabel, new Insets(20, 0, 0, 38));

        //add user Icon next to namePlayLabel
        ImageView userPlayIcon = new ImageView(new Image(getClass().getResource("/ressources/images/user.png").toExternalForm()));
        userPlayIcon.setFitWidth(50);
        userPlayIcon.setFitHeight(50);
        StackPane.setAlignment(userPlayIcon, Pos.TOP_LEFT);
        StackPane.setMargin(userPlayIcon, new Insets(10, 0, 0, 10));

        //A label will be displayed on the top of the play scene with the number of stars the user has
        starsNb = 0;
        starsPlayLabel = new Label();
        starsPlayLabel.setText("      " + starsNb + "  ");
        starsPlayLabel.setTextFill(Color.DARKBLUE);
        starsPlayLabel.setFont(Font.font("Arial", FontWeight.BOLD, 25));
        starsPlayLabel.setStyle("-fx-border-color: DARKBLUE; -fx-pref-width: 140px; -fx-border-radius: 15;");
        StackPane.setAlignment(starsPlayLabel, Pos.TOP_CENTER);
        StackPane.setMargin(starsPlayLabel, new Insets(20, 0, 0, 38));

        //add star Icon next to starsPlayLabel
        ImageView starPlayIcon = new ImageView(new Image(getClass().getResource("/ressources/images/star.png").toExternalForm()));
        starPlayIcon.setFitWidth(50);
        starPlayIcon.setFitHeight(50);
        StackPane.setAlignment(starPlayIcon, Pos.TOP_CENTER);
        StackPane.setMargin(starPlayIcon, new Insets(10, 100, 0, 0));

        //A label will be displayed on the top of the play scene with the level of the user
        levelNb = 1;
        levelPlayLabel = new Label();
        levelPlayLabel.setText("      " + levelNb + "  ");
        levelPlayLabel.setTextFill(Color.DARKBLUE);
        levelPlayLabel.setFont(Font.font("Arial", FontWeight.BOLD, 25));
        levelPlayLabel.setStyle("-fx-border-color: DARKBLUE; -fx-pref-width: 140px; -fx-border-radius: 15;");
        StackPane.setAlignment(levelPlayLabel, Pos.TOP_RIGHT);
        StackPane.setMargin(levelPlayLabel, new Insets(20, 20, 0, 0));

        //add star Icon next to starsPlayLabel
        ImageView levelPlayIcon = new ImageView(new Image(getClass().getResource("/ressources/images/level.png").toExternalForm()));
        levelPlayIcon.setFitWidth(50);
        levelPlayIcon.setFitHeight(50);
        StackPane.setAlignment(levelPlayIcon, Pos.TOP_RIGHT);
        StackPane.setMargin(levelPlayIcon, new Insets(10, 130, 0, 0));

        //button that takes the user to the classic game scene
        classicBtn = new Button("Classic game \uD83C\uDF8C");
        classicBtn.setStyle("-fx-background-color: dodgerblue; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px;");
        StackPane.setMargin(classicBtn, new Insets(0, 0, 250, 0));
        StackPane.setAlignment(classicBtn, Pos.CENTER);

        //button that takes the user to the color scene
        colorBtn = new Button("Color the flag \uD83C\uDFA8");
        colorBtn.setStyle("-fx-background-color: dodgerblue; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px;");
        StackPane.setMargin(colorBtn, new Insets(0, 0, 50, 0));
        StackPane.setAlignment(colorBtn, Pos.CENTER);

        //button that takes the user to the true or false scene
        trueFalseBtn = new Button("True or false ✅❌");
        trueFalseBtn.setStyle("-fx-background-color: dodgerblue; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px;");
        StackPane.setMargin(trueFalseBtn, new Insets(150, 0, 0, 0));
        StackPane.setAlignment(trueFalseBtn, Pos.CENTER);

        //button that takes the user back to the home scene
        backPlayBtn = new Button("Back ⬅");
        backPlayBtn.setStyle("-fx-background-color: dodgerblue; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px;");
        StackPane.setMargin(backPlayBtn, new Insets(350, 0, 0, 0));
        StackPane.setAlignment(backPlayBtn, Pos.CENTER);

        //hover effects
        classicBtn.setOnMouseEntered(event -> {
            classicBtn.setCursor(Cursor.HAND);
            classicBtn.setStyle("-fx-background-color: blue; -fx-opacity: 0.8; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px;");
        });

        //hover effects
        classicBtn.setOnMouseExited(event -> {
            classicBtn.setCursor(Cursor.DEFAULT);
            classicBtn.setStyle("-fx-background-color: dodgerblue; -fx-opacity: 0.8; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px;");
        });

        //hover effects
        classicBtn.setOnMousePressed(event -> {
            classicBtn.setCursor(Cursor.WAIT);
        });

        //hover effects
        colorBtn.setOnMouseEntered(event -> {
            colorBtn.setCursor(Cursor.HAND);
            colorBtn.setStyle("-fx-background-color: blue; -fx-opacity: 0.8; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px;");
        });

        //hover effects
        colorBtn.setOnMouseExited(event -> {
            colorBtn.setCursor(Cursor.DEFAULT);
            colorBtn.setStyle("-fx-background-color: dodgerblue; -fx-opacity: 0.8; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px;");
        });

        //hover effects
        colorBtn.setOnMousePressed(event -> {
            colorBtn.setCursor(Cursor.WAIT);
        });

        //hover effects
        trueFalseBtn.setOnMouseEntered(event -> {
            trueFalseBtn.setCursor(Cursor.HAND);
            trueFalseBtn.setStyle("-fx-background-color: blue; -fx-opacity: 0.8; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px;");
        });

        //hover effects
        trueFalseBtn.setOnMouseExited(event -> {
            trueFalseBtn.setCursor(Cursor.DEFAULT);
            trueFalseBtn.setStyle("-fx-background-color: dodgerblue; -fx-opacity: 0.8; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px;");
        });

        //hover effects
        trueFalseBtn.setOnMousePressed(event -> {
            trueFalseBtn.setCursor(Cursor.WAIT);
        });

        //hover effects
        backPlayBtn.setOnMouseEntered(event -> {
            backPlayBtn.setCursor(Cursor.HAND);
            backPlayBtn.setStyle("-fx-background-color: blue; -fx-opacity: 0.8; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px;");
        });

        //hover effects
        backPlayBtn.setOnMouseExited(event -> {
            backPlayBtn.setCursor(Cursor.DEFAULT);
            backPlayBtn.setStyle("-fx-background-color: dodgerblue; -fx-opacity: 0.8; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px;");
        });

        //hover effects
        backPlayBtn.setOnMousePressed(event -> {
            backPlayBtn.setCursor(Cursor.WAIT);
        });

        spPlay.getChildren().addAll(backgroundPlayImage, namePlayLabel, userPlayIcon, starsPlayLabel, starPlayIcon, levelPlayLabel, levelPlayIcon, classicBtn, colorBtn, trueFalseBtn, backPlayBtn);

        scenePlay = new Scene(spPlay, 600, 600);

        //bind ImageView's size to the Scene's size to make it responsive
        backgroundPlayImage.fitWidthProperty().bind(scenePlay.widthProperty());
        backgroundPlayImage.fitHeightProperty().bind(scenePlay.heightProperty());

        //set button on action, takes the user to the play scene
        playBtn.setOnAction(evt -> {
            String u = nameLabel.getText();
            namePlayLabel.setText(u);
            PauseTransition pause = new PauseTransition(Duration.seconds(1));
            pause.setOnFinished(e -> stage.setScene(scenePlay));
            pause.play();
        });
        //set back button on action, takes the user back to home scene
        backPlayBtn.setOnAction(e -> {
            PauseTransition pause = new PauseTransition(Duration.seconds(1));
            pause.setOnFinished(event -> stage.setScene(sceneHome));
            pause.play();
        });

    }

    public void setupSettingsScene() {
        //Load background image
        Image backgroundSettings = new Image(getClass().getResource("/ressources/images/backgroundInside.jpg").toExternalForm());
        ImageView backgroundSettingsImage = new ImageView(backgroundSettings);
        backgroundSettingsImage.setOpacity(0.5);
        backgroundSettingsImage.setPreserveRatio(false); // Make sure it fills the space

        // Breathing animation
        ScaleTransition breathe = new ScaleTransition(Duration.seconds(3), backgroundSettingsImage);
        //The animation starts at 100% of its original width and height
        breathe.setFromX(1.0);
        breathe.setFromY(1.0);
        //target scale, zoom in 5%
        breathe.setToX(1.05);
        breathe.setToY(1.05);
        breathe.setAutoReverse(true); // Zoom out again
        breathe.setCycleCount(Timeline.INDEFINITE); // Loop forever
        breathe.play(); //play the animation
        
        //gives the user the option to turn the music off/on
        ToggleButton musicToggle = new ToggleButton("Music: ON"); //create a toggle button
        musicToggle.setSelected(true); //initially music is on
        
        musicToggle.setOnAction(e -> {
        	//when toggle button is selected (initially true), music is turned on 
            if (musicToggle.isSelected()) {
                mediaPlayer.play();
                musicToggle.setText("Music: ON");
                isMusicOn = true;
            //else music is turned off 
            } else {
                mediaPlayer.pause();
                musicToggle.setText("Music: OFF");
                isMusicOn = false;
            }
        });
        
        musicToggle.setStyle("-fx-background-color: dodgerblue; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 20px;");
        StackPane.setAlignment(musicToggle, Pos.CENTER);
        StackPane.setMargin(musicToggle, new Insets(0, 0, 200, 0));

        //hover effect when mouse on button
        musicToggle.setOnMouseEntered(event -> {
            musicToggle.setCursor(Cursor.HAND);
            musicToggle.setStyle("-fx-background-color: blue; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 20px;");
        });
        //hover effect when mouse exit button
        musicToggle.setOnMouseExited(event -> {
            musicToggle.setCursor(Cursor.DEFAULT);
            musicToggle.setStyle("-fx-background-color: dodgerblue; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 20px;");
        });

        StackPane spSettings = new StackPane();

        //allow the user to change his username
        //create the change username's label
        Label usernameLabel = new Label("Change Username:");
        usernameLabel.setTextFill(Color.PURPLE);
        usernameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 30px;");
        StackPane.setAlignment(usernameLabel, Pos.CENTER_LEFT);
        StackPane.setMargin(usernameLabel, new Insets(0, 0, 20, 20));

        //create textfield to input new username
        TextField usernameField = new TextField();
        usernameField.setPrefHeight(40);
        usernameField.setFont(Font.font("Arial", FontWeight.BOLD, 30));
        StackPane.setAlignment(usernameField, Pos.CENTER);
        StackPane.setMargin(usernameField, new Insets(0, 100, 18, 285));
        usernameField.setStyle("-fx-background-color: rgba(255, 255, 255, 0.7);");

        //create button to apply changes
        Button changeUsernameBtn = new Button("Apply");
        changeUsernameBtn.setStyle("-fx-background-color: dodgerblue; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 20px;");
        StackPane.setAlignment(changeUsernameBtn, Pos.CENTER_RIGHT);
        StackPane.setMargin(changeUsernameBtn, new Insets(0, 13, 24, 0));

        //error message if requirements not met
        settingsErrorMsg = new Text();
        settingsErrorMsg.setFill(Color.DARKBLUE);
        settingsErrorMsg.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        StackPane.setAlignment(settingsErrorMsg, Pos.BOTTOM_CENTER);
        StackPane.setMargin(settingsErrorMsg, new Insets(0, 0, 15, 0));

        //get the new username
        changeUsernameBtn.setOnAction(e -> {
            String newUsername = usernameField.getText().trim();
            changeUsername(newUsername); // implemented later
        });

        //hover effect when mouse on button
        changeUsernameBtn.setOnMouseEntered(event -> {
            changeUsernameBtn.setCursor(Cursor.HAND);
            changeUsernameBtn.setStyle("-fx-background-color: blue; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 20px;");
        });
        //hover effect when mouse exit button
        changeUsernameBtn.setOnMouseExited(event -> {
            changeUsernameBtn.setCursor(Cursor.DEFAULT);
            changeUsernameBtn.setStyle("-fx-background-color: dodgerblue; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 20px;");
        });

        //button that takes the user back to the home scene
        backSettingsBtn = new Button("Back ⬅");
        backSettingsBtn.setStyle("-fx-background-color: dodgerblue; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px;");
        StackPane.setMargin(backSettingsBtn, new Insets(350, 0, 0, 0));
        StackPane.setAlignment(backSettingsBtn, Pos.CENTER);

        //hover effects
        backSettingsBtn.setOnMouseEntered(event -> {
            backSettingsBtn.setCursor(Cursor.HAND);
            backSettingsBtn.setStyle("-fx-background-color: blue; -fx-opacity: 0.8; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px;");
        });

        //hover effects
        backSettingsBtn.setOnMouseExited(event -> {
            backSettingsBtn.setCursor(Cursor.DEFAULT);
            backSettingsBtn.setStyle("-fx-background-color: dodgerblue; -fx-opacity: 0.8; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px;");
        });

        //hover effects
        backSettingsBtn.setOnMousePressed(event -> {
            backSettingsBtn.setCursor(Cursor.WAIT);
        });

        //set button on action, takes the user to the settings scene
        settingsBtn.setOnAction(evt -> {
            PauseTransition pause = new PauseTransition(Duration.seconds(1));
            pause.setOnFinished(e -> stage.setScene(sceneSettings));
            pause.play();
        });

        //set back button on action, takes user back to home scene
        backSettingsBtn.setOnAction(e -> {
            PauseTransition pause = new PauseTransition(Duration.seconds(1));
            pause.setOnFinished(event -> stage.setScene(sceneHome));
            pause.play();
        });

        //creates the settinngs scene
        sceneSettings = new Scene(spSettings, 600, 600);
        spSettings.getChildren().addAll(backgroundSettingsImage, usernameLabel, usernameField, changeUsernameBtn, musicToggle, settingsErrorMsg, backSettingsBtn);

        //bind ImageView's size to the Scene's size to make it responsive
        backgroundSettingsImage.fitWidthProperty().bind(sceneSettings.widthProperty());
        backgroundSettingsImage.fitHeightProperty().bind(sceneSettings.heightProperty());
    }

    private void changeUsername(String newUsername) {
        //if username is empty, or just space entered, error message displayed, else, changes applied
        if (newUsername.isBlank()) {
            settingsErrorMsg.setText("Username cannot be empty!");
        } else if (newUsername.length() > 10) {
            settingsErrorMsg.setText("Username is too long!");
        } else {
            nameLabel.setText("    " + newUsername + "  "); // Update in Home scene (automatically updates in play scene)
        }
    }

    public void setupClassicScene(Stage stage) {
        //Load background image
        Image backgroundClassic = new Image(getClass().getResource("/ressources/images/backgroundInside.jpg").toExternalForm());
        ImageView backgroundClassicImage = new ImageView(backgroundClassic);
        backgroundClassicImage.setOpacity(0.2);
        backgroundClassicImage.setPreserveRatio(false); // Make sure it fills the space

        // Breathing animation
        ScaleTransition breathe = new ScaleTransition(Duration.seconds(3), backgroundClassicImage);
        //The animation starts at 100% of its original width and height
        breathe.setFromX(1.0);
        breathe.setFromY(1.0);
        //target scale, zoom in 5%
        breathe.setToX(1.05);
        breathe.setToY(1.05);
        breathe.setAutoReverse(true); // Zoom out again
        breathe.setCycleCount(Timeline.INDEFINITE); // Loop forever
        breathe.play(); //play the animation

        StackPane spClassic = new StackPane();

        //add background image to StackPane
        spClassic.getChildren().addAll(backgroundClassicImage);

        // vbox layout (stack elements vertically)
        VBox classicVbox = new VBox(20);
        classicVbox.setAlignment(Pos.CENTER);
        classicVbox.setPadding(new Insets(20));

        // Difficulty label at the top
        Label difficultyLabel = new Label();

        // Flag image view
        classicFlagImage = new ImageView();
        classicFlagImage.setFitWidth(300);
        classicFlagImage.setFitHeight(250);

        // Text field to enter the answer
        answerField = new TextField();
        answerField.setPromptText("Enter country name");
        answerField.setStyle("-fx-max-width: 300px; -fx-pref-height: 50px; -fx-font-size: 30px;");

        // Feedback label below input (tells if answer correct or incorrect)
        classicFeedbackLabel = new Label();
        classicFeedbackLabel.setStyle("-fx-font-size: 30px;");

        // Submit button to submit answer
        submitBtn = new Button("Submit");
        submitBtn.setStyle("-fx-background-color: blue; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px");

        //hover effects
        submitBtn.setOnMouseEntered(event -> {
            submitBtn.setCursor(Cursor.HAND);
            submitBtn.setStyle("-fx-background-color: dodgerblue; -fx-opacity: 0.8; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px;");
        });

        //hover effects
        submitBtn.setOnMouseExited(event -> {
            submitBtn.setCursor(Cursor.DEFAULT);
            submitBtn.setStyle("-fx-background-color: blue; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px;");
        });

        // Add all components to the vbox layout
        classicVbox.getChildren().addAll(difficultyLabel, classicFlagImage, answerField, submitBtn, classicFeedbackLabel);

        // Add the game layout on top of the background
        spClassic.getChildren().add(classicVbox);

        //create classic scene
        sceneClassic = new Scene(spClassic, 600, 600);

        //bind ImageView's size to the Scene's size to make it responsive
        backgroundClassicImage.fitWidthProperty().bind(sceneClassic.widthProperty());
        backgroundClassicImage.fitHeightProperty().bind(sceneClassic.heightProperty());

        //set button on action, takes user to the classic game
        classicBtn.setOnAction(evt -> {
            PauseTransition pause = new PauseTransition(Duration.seconds(1));
            pause.setOnFinished(e -> stage.setScene(sceneClassic));
            pause.play();
        });

        //flag images for classic mode in an array
        classicFlags = Arrays.asList(
                "Lebanon.png", "France.png", "Italy.png", // Easy mode
                "Brazil.png", "Mexico.png", "SouthAfrica.png", // Medium mode
                "Bhutan.png", "Mozambique.png", "Eritrea.png" // Hard mode
        );
        //Answers in an array
        classicAnswers = Arrays.asList(
                "lebanon", "france", "italy",
                "brazil", "mexico", "south africa",
                "bhutan", "mozambique", "eritrea"
        );

        //task that loads the next flag (called after each round)
        Runnable loadNextFlagClassic = () -> {
            // If no more flag, display popup scene (implemented later)
            if (currentIndex[0] >= classicFlags.size()) {
                showGameOverPopupClassic(stage, score[0], classicFlags.size());
                return;
            }

            // Set the flag's image
            classicFlagImage.setImage(new Image(getClass().getResource("/ressources/flagsClassic/" + classicFlags.get(currentIndex[0])).toExternalForm()));

            // Set difficulty label based on index
            if (currentIndex[0] < 3) {
                difficultyLabel.setText("Easy");
                difficultyLabel.setTextFill(Color.GREEN);
                difficultyLabel.setFont(Font.font(50));
                difficultyLabel.setStyle("-fx-font-weight: bold;");
            } else if (currentIndex[0] < 6) {
                difficultyLabel.setText("Medium");
                difficultyLabel.setTextFill(Color.ORANGE);
                difficultyLabel.setFont(Font.font(50));
                difficultyLabel.setStyle("-fx-font-weight: bold;");
            } else {
                difficultyLabel.setText("Hard");
                difficultyLabel.setTextFill(Color.RED);
                difficultyLabel.setFont(Font.font(50));
                difficultyLabel.setStyle("-fx-font-weight: bold;");
            }

            // Clear input and feedback
            answerField.clear();
            classicFeedbackLabel.setText("");
        };

        // sets submitBtn on action
        submitBtn.setOnAction(e -> {
            String userAnswer = answerField.getText().trim().toLowerCase(); //lowercase all letter and remove space
            String correctAnswer = classicAnswers.get(currentIndex[0]); //get the answer at the current index

            //if user input same as answer, say correct and increment score and stras nb
            if (userAnswer.equals(correctAnswer)) {
            	MediaPlayer correctSound = new MediaPlayer(new Media(getClass().getResource("/ressources/audio/correct.mp3").toString()));
            	correctSound.play();
                classicFeedbackLabel.setText("✅ Correct! +100\uD83C\uDF1F");
                classicFeedbackLabel.setTextFill(Color.GREEN);
                submitBtn.setStyle("-fx-background-color: green; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px");
                score[0]++;
                starsNb += 100;
                updateStarsLabels();
                checkLevelUp(stage);
                //if they are different, say incorrect, give correct answer
            } else {
            	MediaPlayer wrongSound = new MediaPlayer(new Media(getClass().getResource("/ressources/audio/wrong.mp3").toString()));
            	wrongSound.play();
                classicFeedbackLabel.setText("❌ Wrong! Correct answer: " + correctAnswer);
                classicFeedbackLabel.setTextFill(Color.RED);
                submitBtn.setStyle("-fx-background-color: red; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px");
            }

            // Wait 1.5 seconds before going to next flag
            PauseTransition pause = new PauseTransition(Duration.seconds(1.5));
            pause.setOnFinished(ev -> {
                //increment current index and load the next flag
                currentIndex[0]++;
                loadNextFlagClassic.run();
                submitBtn.setStyle("-fx-background-color: blue; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px");
            });
            pause.play();
        });

        // Start game by loading the first flag
        loadNextFlagClassic.run();

    }

    private void showGameOverPopupClassic(Stage stage, int score, int totalClassic) {
        // Popup content
        Stage classicPopup = new Stage();
        classicPopup.initModality(Modality.APPLICATION_MODAL); //  doesn't let the user click or interact with the background scene while this popup is open
        classicPopup.initOwner(stage);
        
        //sound effect when the popup appear
        MediaPlayer theEndSound = new MediaPlayer(new Media(getClass().getResource("/ressources/audio/endOfRound.mp3").toString()));
    	theEndSound.play();

        VBox classicPopupVbox = new VBox(15);
        classicPopupVbox.setAlignment(Pos.CENTER);
        classicPopupVbox.setPadding(new Insets(20));

        classicPopupVbox.setStyle("-fx-background-color: pink");

        Label titleClassicPopup = new Label("🎉 Flag-tastic!");
        titleClassicPopup.setTextFill(Color.DARKBLUE);
        titleClassicPopup.setFont(Font.font(40));
        titleClassicPopup.setStyle("-fx-font-weight: bold;");

        //says how many the user got out of 9
        classicScoreLabel = new Label("You got " + score + " out of " + totalClassic + " correct!");
        classicScoreLabel.setTextFill(Color.PURPLE);
        classicScoreLabel.setFont(Font.font(30));

        //button to take him back to the home scene
        Button homeClassicBtn = new Button("Home \uD83C\uDF0E");
        homeClassicBtn.setStyle("-fx-background-color: #ff6f91;; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px");

        //hover effects
        homeClassicBtn.setOnMouseEntered(event -> {
            homeClassicBtn.setCursor(Cursor.HAND);
            homeClassicBtn.setStyle("-fx-background-color: #e75480; -fx-opacity: 0.8; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px;");
        });

        //hover effects
        homeClassicBtn.setOnMouseExited(event -> {
            homeClassicBtn.setCursor(Cursor.DEFAULT);
            homeClassicBtn.setStyle("-fx-background-color: #ff6f91;; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px;");
        });

        //set the home button on action
        homeClassicBtn.setOnAction(e -> {
            resetClassicGame();
            classicPopup.close();
            stage.setScene(sceneHome); // Go back to sceneHome
        });

        classicPopupVbox.getChildren().addAll(titleClassicPopup, classicScoreLabel, homeClassicBtn);

        Scene sceneClassicPopup = new Scene(classicPopupVbox, 400, 300);
        classicPopup.setResizable(false);
        classicPopup.setScene(sceneClassicPopup);
        classicPopup.show();
    }

    // reset the game mode
    private void resetClassicGame() {
        currentIndex[0] = 0;
        score[0] = 0;
        answerField.clear();
        classicFeedbackLabel.setText("");
        classicScoreLabel.setText("");
        classicFlagImage.setImage(new Image(getClass().getResource("/ressources/flagsClassic/" + classicFlags.get(currentIndex[0])).toExternalForm()));
    }

    public void setupColorScene(Stage stage) {
        // Load background image
        Image backgroundColor = new Image(getClass().getResource("/ressources/images/backgroundInside.jpg").toExternalForm());
        ImageView backgroundColorImage = new ImageView(backgroundColor);
        backgroundColorImage.setOpacity(0.2);
        backgroundColorImage.setPreserveRatio(false);

        // Breathing animation
        ScaleTransition breathe = new ScaleTransition(Duration.seconds(3), backgroundColorImage);
        breathe.setFromX(1.0);
        breathe.setFromY(1.0);
        breathe.setToX(1.05);
        breathe.setToY(1.05);
        breathe.setAutoReverse(true);
        breathe.setCycleCount(Timeline.INDEFINITE);
        breathe.play();

        StackPane spColor = new StackPane();
        spColor.getChildren().add(backgroundColorImage);

        // Layout
        VBox colorVBox = new VBox(20);
        colorVBox.setAlignment(Pos.CENTER);
        colorVBox.setPadding(new Insets(20));

        // Difficulty label
        Label difficultyLabel = new Label();

        //country name above the flag
        Label countryNameLabel = new Label();
        countryNameLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #333; -fx-padding: 10px;");

        // Flag image
        colorFlagImage = new ImageView();
        colorFlagImage.setFitWidth(300);
        colorFlagImage.setFitHeight(250);

        // Color buttons setup 
        colorButtons = new ArrayList<>();
        HBox colorOptionsBox = new HBox(20);
        colorOptionsBox.setAlignment(Pos.CENTER);
        for (int i = 0; i < 4; i++) {
            Button colorsBtn = new Button();
            colorsBtn.setPrefSize(60, 60);
            colorsBtn.setStyle("-fx-background-radius: 30px; -fx-border-radius: 30px; -fx-border-color: black; -fx-border-width: 2px;");
            colorButtons.add(colorsBtn);
            colorOptionsBox.getChildren().add(colorsBtn);
        }

        // Feedback label
        colorFeedbackLabel = new Label();
        colorFeedbackLabel.setStyle("-fx-font-size: 30px;");

        // Add all components to the layout
        colorVBox.getChildren().addAll(difficultyLabel, countryNameLabel, colorFlagImage, colorOptionsBox, colorFeedbackLabel);
        spColor.getChildren().add(colorVBox);

        //create scene
        sceneColor = new Scene(spColor, 600, 600);
        backgroundColorImage.fitWidthProperty().bind(sceneColor.widthProperty());
        backgroundColorImage.fitHeightProperty().bind(sceneColor.heightProperty());

        // Button to switch to this scene
        colorBtn.setOnAction(evt -> {
            PauseTransition pause = new PauseTransition(Duration.seconds(1));
            pause.setOnFinished(e -> stage.setScene(sceneColor));
            pause.play();
        });

        //the flags that will be displayed for this mode
        colorFlags = Arrays.asList(
                "Germany.png", "Japan.png", "Spain.png",
                "Hungary.png", "Romania.png", "Argentina.png",
                "Kenya.png", "Mauritania.png", "Cape Verde.png"
        );
        //the colors that are missing from each flag
        colorAnswers = Arrays.asList(
                "red", "red", "yellow",
                "green", "yellow", "blue",
                "red", "green", "blue"
        );
        //the colors button options that will be displayed for the user to choose the correct answer from
        colorChoices = Arrays.asList(
                Arrays.asList("black", "yellow", "red", "green"),
                Arrays.asList("blue", "red", "white", "orange"),
                Arrays.asList("yellow", "green", "orange", "white"),
                Arrays.asList("blue", "yellow", "black", "green"),
                Arrays.asList("green", "orange", "yellow", "white"),
                Arrays.asList("blue", "yellow", "green", "white"),
                Arrays.asList("blue", "red", "white", "yellow"),
                Arrays.asList("green", "yellow", "blue", "red"),
                Arrays.asList("red", "blue", "white", "yellow")
        );
        //initializing loading the next flag
        loadNextFlagColor = () -> {
            if (currentIndex[0] >= colorFlags.size()) {
                showGameOverPopupColor(stage, score[0], colorFlags.size());
                return;
            }

            // Update difficulty label
            if (currentIndex[0] < 3) {
                difficultyLabel.setText("Easy");
                difficultyLabel.setTextFill(Color.GREEN);
            } else if (currentIndex[0] < 6) {
                difficultyLabel.setText("Medium");
                difficultyLabel.setTextFill(Color.ORANGE);
            } else {
                difficultyLabel.setText("Hard");
                difficultyLabel.setTextFill(Color.RED);
            }
            difficultyLabel.setFont(Font.font(50));
            difficultyLabel.setStyle("-fx-font-weight: bold;");

            // Load current flag image from the 'flagsColor' folder 
            String flagFileName = colorFlags.get(currentIndex[0]);
            // Display the current flag image based on the index
            colorFlagImage.setImage(new Image(getClass().getResource("/ressources/flagsColor/" + flagFileName).toExternalForm()));

            //display the flag name
            String currentCountry = flagFileName.replace(".png", "");
            countryNameLabel.setText(currentCountry);
            countryNameLabel.setStyle("-fx-font-size: 30px; -fx-font-weight: bold");

            // Fetch current color options and correct answer
            List<String> currentChoices = colorChoices.get(currentIndex[0]);
            String correctColor = colorAnswers.get(currentIndex[0]);

            // Loop through all color buttons to set them up
            for (int i = 0; i < colorButtons.size(); i++) {
                btnColor = colorButtons.get(i); // Get current button
                String optionColor = currentChoices.get(i).toLowerCase(); // Get color option and lowercase

                // Reset button style and assign correct color
                btnColor.setStyle("-fx-background-radius: 30px; -fx-border-radius: 30px; -fx-border-color: black; -fx-border-width: 2px; -fx-background-color: " + optionColor + ";");
                btnColor.setDisable(false); // Enable the button

                // Update action for this flag
                btnColor.setOnAction(evt -> {
                    if (optionColor.equals(correctColor)) {
                    	MediaPlayer correctSound = new MediaPlayer(new Media(getClass().getResource("/ressources/audio/correct.mp3").toString()));
                    	correctSound.play();
                        colorFeedbackLabel.setText("✅ Correct! +100\uD83C\uDF1F");
                        colorFeedbackLabel.setTextFill(Color.GREEN);
                        score[0]++;
                        starsNb += 100;
                        updateStarsLabels();
                        checkLevelUp(stage);
                    } else {
                    	MediaPlayer wrongSound = new MediaPlayer(new Media(getClass().getResource("/ressources/audio/wrong.mp3").toString()));
                    	wrongSound.play();
                        colorFeedbackLabel.setText("❌ Wrong! Correct answer: " + correctColor);
                        colorFeedbackLabel.setTextFill(Color.RED);
                    }

                    // Disable all buttons to prevent multiple answers
                    for (Button b : colorButtons) {
                    	b.setDisable(true);
                    }

                    // Wait 1.5 second before showing the next flag
                    PauseTransition pause = new PauseTransition(Duration.seconds(1.5));
                    pause.setOnFinished(e -> {
                        currentIndex[0]++; // Move to the next flag
                        loadNextFlagColor.run();  //Load the next flag after each answer
                    });
                    pause.play();
                });
            }

            // Clear any previous feedback text
            colorFeedbackLabel.setText("");
        };

        //Start the game by showing the first question
        loadNextFlagColor.run();
    }

    private void showGameOverPopupColor(Stage stage, int score, int totalColor) {
        // Popup content
        Stage colorPopup = new Stage();
        colorPopup.initModality(Modality.APPLICATION_MODAL); //  doesn't let the user click or interact with the background scene while this popup is open
        colorPopup.initOwner(stage);
        
        MediaPlayer theEndSound = new MediaPlayer(new Media(getClass().getResource("/ressources/audio/endOfRound.mp3").toString()));
    	theEndSound.play();

        VBox colorPopupVbox = new VBox(15);
        colorPopupVbox.setAlignment(Pos.CENTER);
        colorPopupVbox.setPadding(new Insets(20));

        colorPopupVbox.setStyle("-fx-background-color: pink");

        Label titleColorPopup = new Label("🎉 Flag-tastic!");
        titleColorPopup.setTextFill(Color.DARKBLUE);
        titleColorPopup.setFont(Font.font(40));
        titleColorPopup.setStyle("-fx-font-weight: bold;");

        colorScoreLabel = new Label("You got " + score + " out of " + totalColor + " correct!");
        colorScoreLabel.setTextFill(Color.PURPLE);
        colorScoreLabel.setFont(Font.font(30));

        Button homeColorBtn = new Button("Home \uD83C\uDF0E");
        homeColorBtn.setStyle("-fx-background-color: #ff6f91;; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px");

        //hover effects
        homeColorBtn.setOnMouseEntered(event -> {
            homeColorBtn.setCursor(Cursor.HAND);
            homeColorBtn.setStyle("-fx-background-color: #e75480; -fx-opacity: 0.8; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px;");
        });

        //hover effects
        homeColorBtn.setOnMouseExited(event -> {
            homeColorBtn.setCursor(Cursor.DEFAULT);
            homeColorBtn.setStyle("-fx-background-color: #ff6f91;; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px;");
        });

        homeColorBtn.setOnAction(e -> {
            resetColorGame();
            colorPopup.close();
            stage.setScene(sceneHome); // Go back to sceneHome
        });

        colorPopupVbox.getChildren().addAll(titleColorPopup, colorScoreLabel, homeColorBtn);

        Scene sceneColorPopup = new Scene(colorPopupVbox, 400, 300);
        colorPopup.setResizable(false);
        colorPopup.setScene(sceneColorPopup);
        colorPopup.show();
    }

    //reset the game mode
    private void resetColorGame() {
        for (Button btnColor : colorButtons) {
            btnColor.setDisable(false);
        }
        currentIndex[0] = 0;
        score[0] = 0;
        colorFeedbackLabel.setText("");
        colorScoreLabel.setText("");

        colorFlagImage.setImage(new Image(getClass().getResource("/ressources/flagsColor/" + colorFlags.get(currentIndex[0])).toExternalForm()));

        loadNextFlagColor.run();
    }

    public void setupTrueFalseScene(Stage stage) {
        // Background image
        Image backgroundTF = new Image(getClass().getResource("/ressources/images/backgroundInside.jpg").toExternalForm());
        ImageView backgroundTFImage = new ImageView(backgroundTF);
        backgroundTFImage.setOpacity(0.2);
        backgroundTFImage.setPreserveRatio(false);

        // Breathing animation
        ScaleTransition breathe = new ScaleTransition(Duration.seconds(3), backgroundTFImage);
        breathe.setFromX(1.0);
        breathe.setFromY(1.0);
        breathe.setToX(1.05);
        breathe.setToY(1.05);
        breathe.setAutoReverse(true);
        breathe.setCycleCount(Timeline.INDEFINITE);
        breathe.play();

        StackPane spTF = new StackPane();
        spTF.getChildren().add(backgroundTFImage);

        // Layout
        VBox tfVBox = new VBox(20);
        tfVBox.setAlignment(Pos.CENTER);
        tfVBox.setPadding(new Insets(20));

        // Difficulty label
        Label difficultyLabel = new Label();

        // Country name label
        Label tfCountryLabel = new Label();
        tfCountryLabel.setStyle("-fx-font-size: 30px; -fx-font-weight: bold");

        // Flag image
        tfFlagImage = new ImageView();
        tfFlagImage.setFitWidth(300);
        tfFlagImage.setFitHeight(250);

        // True/False buttons
        
        trueBtn = new Button("Yes ✅");
        trueBtn.setStyle("-fx-background-color: blue; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px");

        //hover effects
        trueBtn.setOnMouseEntered(event -> {
            trueBtn.setCursor(Cursor.HAND);
            trueBtn.setStyle("-fx-background-color: dodgerblue; -fx-opacity: 0.8; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px;");
        });

        //hover effects
        trueBtn.setOnMouseExited(event -> {
            trueBtn.setCursor(Cursor.DEFAULT);
            trueBtn.setStyle("-fx-background-color: blue; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px;");
        });

        falseBtn = new Button("No ❌");
        falseBtn.setStyle("-fx-background-color: blue; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px");

        //hover effects
        falseBtn.setOnMouseEntered(event -> {
            falseBtn.setCursor(Cursor.HAND);
            falseBtn.setStyle("-fx-background-color: dodgerblue; -fx-opacity: 0.8; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px;");
        });

        //hover effects
        falseBtn.setOnMouseExited(event -> {
            falseBtn.setCursor(Cursor.DEFAULT);
            falseBtn.setStyle("-fx-background-color: blue; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px;");
        });

        HBox tfOptionsBox = new HBox(30, trueBtn, falseBtn);
        tfOptionsBox.setAlignment(Pos.CENTER);

        // Feedback label
        tfFeedbackLabel = new Label();
        tfFeedbackLabel.setStyle("-fx-font-size: 30px;");

        tfVBox.getChildren().addAll(difficultyLabel, tfFlagImage, tfCountryLabel, tfOptionsBox, tfFeedbackLabel);
        spTF.getChildren().add(tfVBox);

        //create scene
        sceneTrueFalse = new Scene(spTF, 600, 600);
        backgroundTFImage.fitWidthProperty().bind(sceneTrueFalse.widthProperty());
        backgroundTFImage.fitHeightProperty().bind(sceneTrueFalse.heightProperty());

        // Button to open this scene
        trueFalseBtn.setOnAction(evt -> {
            PauseTransition pause = new PauseTransition(Duration.seconds(1));
            pause.setOnFinished(e -> stage.setScene(sceneTrueFalse));
            pause.play();
        });

        // array for the flags of this mode
        tfFlags = Arrays.asList(
                "Usa.png",            // Easy - US (True)
                "Iceland.png",        // Easy - UK (False - flag is Iceland)
                "Canada.png",         // Easy - Canada (True)
                "Luxembourg.png",     // Medium - Netherlands (False - flag is Luxembourg)
                "Indonesia.png",      // Medium - Poland (False - flag is Indonesia)
                "Australia.png",      // Medium - Australia/New Zealand (True)
                "Slovenia.png",       // Hard - Slovenia (True)
                "Romania2.png",       // Hard - Chad (False - flag is Romania)
                "Mali.png"            // Hard - Guinea (False - flag is Mali)
        );

        //the country names that are assigned to the flags for the user to determine if true or false
        tfQuestions = Arrays.asList(
                "United States",     // US flag, correct
                "United Kingdom",    // Iceland flag, false
                "Canada",            // Canada flag, correct
                "Netherlands",       // Luxembourg flag, false
                "Poland",            // Indonesia flag, false
                "Australia",         // Australia flag, correct
                "Slovenia",          // Slovenia flag, correct
                "Chad",              // Romania flag, false
                "Guinea"             // Mali flag, false
        );

        // the correct country names for all flags
        tfActualFlag = Arrays.asList(
                "United States",
                "Iceland",
                "Canada",
                "Luxembourg",
                "Indonesia",
                "Australia",
                "Slovenia",
                "Romania",
                "Mali"
        );

        //the correct answer for each question
        tfAnswers = Arrays.asList(
                true,   // US
                false,  // UK (Iceland flag shown)
                true,   // Canada
                false,  // Netherlands (Luxembourg flag)
                false,  // Poland (Indonesia flag)
                true,   // Australia/New Zealand
                true,   // Slovenia
                false,  // Chad (Romania flag)
                false   // Guinea (Mali flag)
        );

        loadNextTfFlag = () -> {
            if (currentTfIndex[0] >= tfFlags.size()) {
                showGameOverPopupTF(stage, score[0], tfFlags.size());
                return;
            }

            // Update difficulty label
            if (currentTfIndex[0] < 3) {
                difficultyLabel.setText("Easy");
                difficultyLabel.setTextFill(Color.GREEN);
            } else if (currentTfIndex[0] < 6) {
                difficultyLabel.setText("Medium");
                difficultyLabel.setTextFill(Color.ORANGE);
            } else {
                difficultyLabel.setText("Hard");
                difficultyLabel.setTextFill(Color.RED);
            }
            difficultyLabel.setFont(Font.font(50));
            difficultyLabel.setStyle("-fx-font-weight: bold;");

            // Display flag image
            tfFlagImage.setImage(new Image(getClass().getResource("/ressources/flagsTf/" + tfFlags.get(currentTfIndex[0])).toExternalForm()));

            // Display question text
            tfCountryLabel.setText("Is this the flag of " + tfQuestions.get(currentTfIndex[0]) + "?");

            // Button logic
            EventHandler<ActionEvent> answerHandler = evt -> { //runs every time user clicks true/false button
                boolean userAnswer = (evt.getSource() == trueBtn); //check if the user clicked the button true or the button false (return true or false based on user answer)
                boolean correctAnswer = tfAnswers.get(currentTfIndex[0]); //get the correct answer for the current index

                //check if user answer is same as correct answer
                if (userAnswer == correctAnswer) {
                	MediaPlayer correctSound = new MediaPlayer(new Media(getClass().getResource("/ressources/audio/correct.mp3").toString()));
                	correctSound.play();
                    tfFeedbackLabel.setText("✅ Correct! +100\uD83C\uDF1F");
                    tfFeedbackLabel.setTextFill(Color.GREEN);
                    score[0]++;
                    starsNb += 100;
                    updateStarsLabels();
                    checkLevelUp(stage);
                } else {
                	MediaPlayer wrongSound = new MediaPlayer(new Media(getClass().getResource("/ressources/audio/wrong.mp3").toString()));
                	wrongSound.play();
                    tfFeedbackLabel.setText("❌ Wrong! The flag was: " + tfActualFlag.get(currentTfIndex[0]));
                    tfFeedbackLabel.setTextFill(Color.RED);
                }

                //disable both buttons after user clicked one of them
                trueBtn.setDisable(true);
                falseBtn.setDisable(true);

                PauseTransition pause = new PauseTransition(Duration.seconds(1.5));
                pause.setOnFinished(e -> {
                    currentTfIndex[0]++;
                    trueBtn.setDisable(false);
                    falseBtn.setDisable(false);
                    loadNextTfFlag.run();
                });
                pause.play();
            };

            //run event handler code based on which button was clicked
            trueBtn.setOnAction(answerHandler);
            falseBtn.setOnAction(answerHandler);

            tfFeedbackLabel.setText("");
        };

        // Start the game
        loadNextTfFlag.run();
    }

    private void showGameOverPopupTF(Stage stage, int score, int totalTf) {
        Stage tfPopup = new Stage();
        tfPopup.initModality(Modality.APPLICATION_MODAL); //  doesn't let the user click or interact with the background scene while this popup is open
        tfPopup.initOwner(stage);
        
        MediaPlayer theEndSound = new MediaPlayer(new Media(getClass().getResource("/ressources/audio/endOfRound.mp3").toString()));
    	theEndSound.play();

        VBox tfPopupVbox = new VBox(15);
        tfPopupVbox.setAlignment(Pos.CENTER);
        tfPopupVbox.setPadding(new Insets(20));

        tfPopupVbox.setStyle("-fx-background-color: pink");

        Label titleTfPopup = new Label("🎉 Flag-tastic!");
        titleTfPopup.setTextFill(Color.DARKBLUE);
        titleTfPopup.setFont(Font.font(40));
        titleTfPopup.setStyle("-fx-font-weight: bold;");

        tfScoreLabel = new Label("You got " + score + " out of " + totalTf + " correct!");
        tfScoreLabel.setTextFill(Color.PURPLE);
        tfScoreLabel.setFont(Font.font(30));

        Button homeTfBtn = new Button("Home \uD83C\uDF0E");
        homeTfBtn.setStyle("-fx-background-color: #ff6f91;; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px");

        //hover effects
        homeTfBtn.setOnMouseEntered(event -> {
            homeTfBtn.setCursor(Cursor.HAND);
            homeTfBtn.setStyle("-fx-background-color: #e75480; -fx-opacity: 0.8; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px;");
        });

        //hover effects
        homeTfBtn.setOnMouseExited(event -> {
            homeTfBtn.setCursor(Cursor.DEFAULT);
            homeTfBtn.setStyle("-fx-background-color: #ff6f91;; -fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 30px;");
        });

        homeTfBtn.setOnAction(e -> {
            resetTfGame();
            tfPopup.close();
            stage.setScene(sceneHome); // Go back to sceneHome
        });

        tfPopupVbox.getChildren().addAll(titleTfPopup, tfScoreLabel, homeTfBtn);

        Scene sceneTfPopup = new Scene(tfPopupVbox, 500, 300);
        tfPopup.setResizable(false);
        tfPopup.setScene(sceneTfPopup);
        tfPopup.show();
    }

    private void resetTfGame() {
        trueBtn.setDisable(false);
        falseBtn.setDisable(false);
        
        currentTfIndex[0] = 0;
        score[0] = 0;
        tfFeedbackLabel.setText("");
        tfScoreLabel.setText("");

        tfFlagImage.setImage(new Image(getClass().getResource(
                "/ressources/flagsTf/" + tfFlags.get(currentTfIndex[0])
        ).toExternalForm()));

        loadNextTfFlag.run();
    }


    //update the star label to the number of stars based of how many correct answers the user got
    private void updateStarsLabels() {
        if (starsLabelHome != null) {
            starsLabelHome.setText("      " + starsNb + "  ");
        }
        if (starsPlayLabel != null) {
            starsPlayLabel.setText("      " + starsNb + "  ");
        }
    }

    //calculate user level based on stars nb and check if he leveled up
    private void checkLevelUp(Stage stage) {
        int newLevel = (starsNb / 1000) + 1; //1000 stars = +1 level, starting from level 1

        if (newLevel > levelNb) {
            levelNb = newLevel;

            //sound effect when popup level up shows
            MediaPlayer levelUpSound = new MediaPlayer(new Media(getClass().getResource("/ressources/audio/levelUp.mp3").toString()));
        	levelUpSound.play();
            
            // Show Level Up popup
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("🎉 Level Up!");
            alert.setHeaderText(null);
            alert.setContentText("Congratulations! You've reached Level " + levelNb + "!");

            // Customizing the style
            DialogPane dialogPane = alert.getDialogPane();
            dialogPane.setStyle("-fx-font-weight: bold; -fx-background-color: lightBlue; -fx-font-size: 16px; -fx-text-fill: darkblue;");
            Stage popupStage = (Stage) dialogPane.getScene().getWindow(); //get the Stage (window) that contains the dialogPane
            popupStage.getIcons().clear();
            popupStage.getIcons().add(new Image(getClass().getResource("/ressources/images/level-up.png").toExternalForm()));

            alert.showAndWait(); //waits until user clicks OK button
            updateLevelLabel();
        }
    }

    //update the star label to the number of stars based of how many correct answers the user got
    private void updateLevelLabel() {
        if (levelLabelHome != null) {
            levelLabelHome.setText("      " + levelNb + "  ");
        }
        if (levelPlayLabel != null) {
            levelPlayLabel.setText("      " + levelNb + "  ");
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
