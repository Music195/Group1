import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.Initializable;
import javafx.event.ActionEvent;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.KeyCode;
import javafx.fxml.FXML;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

public class MapGameController implements Initializable {
    public MapData mapData;
    public MoveChara chara;

    @FXML
    public GridPane mapGrid;

    // remove to avoid the controller keeping its own copy of the map images
    // public ImageView[] mapImageViews;

    @FXML
    private Label timerLabel;

    private javafx.animation.Timeline timer;
    private int remainingSeconds = 30;
    private int score = 0;
    private boolean gameFinished = false; // added code to flag when the game is finished
    private int presentsLeft = MapData.PRESENT_COUNT;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        mapData = new MapData(21, 15);
        chara = new MoveChara(1, 1, mapData);

        // remove to avoid the controller keeping its own copy of the map images
        // mapImageViews = new ImageView[mapData.getHeight() * mapData.getWidth()];
        // for (int y = 0; y < mapData.getHeight(); y ++) {
        // for (int x = 0; x < mapData.getWidth(); x ++) {
        // int index = y * mapData.getWidth() + x;
        // mapImageViews[index] = mapData.getImageView(x, y);
        // }
        // }
        drawMap(chara, mapData);

        // timer starts.
        startTimer();
    }

    // code edited to draw the map: snow → wall/item → Santa (later = on top)
    // Draw the map: snow → wall/item → Santa (later = on top)
    public void drawMap(MoveChara c, MapData m) {
        int cx = c.getPosX();
        int cy = c.getPosY();
        mapGrid.getChildren().clear();
        for (int y = 0; y < m.getHeight(); y++) {
            for (int x = 0; x < m.getWidth(); x++) {
                mapGrid.add(m.getFloorImageView(x, y), x, y); // 1. snow
                if (m.getMap(x, y) != MapData.TYPE_SPACE) {
                    mapGrid.add(m.getImageView(x, y), x, y); // 2. wall or present
                }
                if (x == cx && y == cy) {
                    mapGrid.add(c.getCharaImageView(), x, y); // 3. Santa
                }
            }
        }
    }

    // Get users' key actions
    public void keyAction(KeyEvent event) {
        if (gameFinished) {
            System.out.println("Game is finished. No more actions allowed.");
            return;
        }
        KeyCode key = event.getCode();
        System.out.println("keycode:" + key);
        if (key == KeyCode.S) {
            leftButtonAction();
        } else if (key == KeyCode.D) {
            downButtonAction();
        } else if (key == KeyCode.E) {
            upButtonAction();
        } else if (key == KeyCode.F) {
            rightButtonAction();
        }
    }

    // Operations for going the cat up
    public void upButtonAction() {
        printAction("UP");
        chara.setCharaDirection(MoveChara.TYPE_UP);
        if (chara.move(0, -1)) {
            SoundEffect.playStep();
            checkItem(); // code added to check if Santa is standing on a present
        } else {
            SoundEffect.playBump();
        }
        drawMap(chara, mapData);
    }

    // Operations for going the cat down
    public void downButtonAction() {
        printAction("DOWN");
        chara.setCharaDirection(MoveChara.TYPE_DOWN);
        if (chara.move(0, 1)) {
            SoundEffect.playStep();
            checkItem(); // code added to check if Santa is standing on a present
        } else {
            SoundEffect.playBump();
        }
        drawMap(chara, mapData);
    }

    // Operations for going the cat right
    public void leftButtonAction() {
        printAction("LEFT");
        chara.setCharaDirection(MoveChara.TYPE_LEFT);
        if (chara.move(-1, 0)) {
            SoundEffect.playStep();
            checkItem(); // code added to check if Santa is standing on a present
        } else {
            SoundEffect.playBump();
        }
        drawMap(chara, mapData);
    }

    // Operations for going the cat right
    public void rightButtonAction() {
        printAction("RIGHT");
        chara.setCharaDirection(MoveChara.TYPE_RIGHT);
        if (chara.move(1, 0)) {
            SoundEffect.playStep();
            checkItem(); // code added to check if Santa is standing on a present
        } else {
            SoundEffect.playBump();
        }
        drawMap(chara, mapData);
    }

    // @FXML
    // public void func1ButtonAction(ActionEvent event) {
    // try {
    // System.out.println("func1");
    // StageDB.getMainStage().hide();
    // StageDB.getMainSound().stop();
    // StageDB.getGameOverStage().show();
    // } catch (Exception ex) {
    // System.out.println(ex.getMessage());
    // }
    // }

    @FXML
    public void func1ButtonAction(ActionEvent event) {
        System.out.println("func1: Gameover");
        gameOver();
    }

    @FXML
    public void func2ButtonAction(ActionEvent event) {
        System.out.println("func2: new map");
        setNewMap();
        /*
         * mapData = new MapData(21, 15);
         * chara.setMap(mapData, 1, 1);
         * presentsLeft = MapData.PRESENT_COUNT;
         * drawMap(chara, mapData);
         * score = 0;
         * startTimer();
         * gameFinished = false;
         */
    }

    @FXML
    public void func3ButtonAction(ActionEvent event) {
        System.out.println("func3: Nothing to do");
    }

    @FXML
    public void func4ButtonAction(ActionEvent event) {
        System.out.println("func4: Nothing to do");
    }

    // Print actions of user inputs
    public void printAction(String actionString) {
        System.out.println("Action: " + actionString);
    }

    private void startTimer() {
        if (timer != null) {
            timer.stop();
        }

        remainingSeconds = 30;

        if (timerLabel != null) {
            timerLabel.setText(String.valueOf(remainingSeconds));
        } else {
            System.out.println("timerLabel is null");
        }

        timer = new Timeline(
                new KeyFrame(Duration.seconds(1), e -> {
                    remainingSeconds--;

                    if (timerLabel != null) {
                        timerLabel.setText(String.valueOf(remainingSeconds));
                    }

                    if (remainingSeconds <= 0) {
                        timer.stop();
                        onTimeUp();
                    }
                }));
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.play();
    }

    private void onTimeUp() {
        System.out.println("Time Over");
        gameOver();
    }

    private void gameOver() {
        try {
            if (timer != null) {
                timer.stop();
            }
            StageDB.getMainStage().hide();
            StageDB.getMainSound().stop();
            StageDB.getGameOverStage().show();
            StageDB.getGameOverSound().play();
        } catch (Exception ex) {
            System.out.println(ex.getMessage());
        }
    }

    private void setNewMap() {
        mapData = new MapData(21, 15);
        chara.setMap(mapData, 1, 1);
        presentsLeft = MapData.PRESENT_COUNT;
        drawMap(chara, mapData);
        score = 0;
        startTimer();
        gameFinished = false;
    }

    // code added to check if Santa is standing on a present and collect it
    // check the square Santa is standing on
    private void checkItem() {
        int x = chara.getPosX();
        int y = chara.getPosY();

        // present
        if (mapData.getMap(x, y) == MapData.TYPE_PRESENT) {
            mapData.removeItem(x, y);
            presentsLeft--;
            score += 100;
            remainingSeconds += 5;
            if (timerLabel != null) {
                timerLabel.setText(String.valueOf(remainingSeconds));
            }
            SoundEffect.playGet();
            System.out.println("Got a present! score=" + score + " left=" + presentsLeft);

            if (presentsLeft == 0) { // ← new
                mapData.openChimney();
                SoundEffect.playOpen();
                System.out.println("All presents collected! The chimney is open!");
            }
        }

        // goal: open chimney ← new
        if (mapData.getMap(x, y) == MapData.TYPE_CHIMNEY_OPEN) {
            gameClear();
        }
    }

    // code added to handle the game clear event
    private void gameClear() {
        gameFinished = true;
        if (timer != null) {
            timer.stop();
        }
        SoundEffect.playClear();
        System.out.println("===== GAME CLEAR! =====");
        System.out.println("Score: " + score + "  Time left: " + remainingSeconds);
    }

}
