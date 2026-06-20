package appjava;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import java.util.ArrayList;
import java.util.Random;
import javafx.scene.text.FontWeight;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.animation.PauseTransition;

class Bomb { //utility class
    private int size;
    private String color;
    private Circle bomb;
    private Color actualColor;

    public Bomb(int size, String color, double curX, double curY) { //constructor
        this.size = size;
        this.color = color;

        double sceneWidth = 412;
        double sceneHeight = 915;
        int randomX = (int) (Math.random() * (sceneWidth + 1)); //creates random spawnpoint
        int randomY = (int) (Math.random() * (sceneHeight + 1));
        actualColor = Color.valueOf(color);

        //stops certain colors from spawning on the player
        while ((color.equals("RED") || color.equals("ORANGE") || color.equals("GOLD") || color.equals("GREEN")) &&
                ((randomX <= curX + size && randomX >= curX - size) ||
                        (randomY <= curY + size && randomY >= curY - size))) {
            randomX = (int) (Math.random() * (sceneWidth + 1));
            randomY = (int) (Math.random() * (sceneHeight + 1));
        }

        //spawns greys and occassionally other bombs directly on the player
        if(color.equals("GREY") || randomX < size/2 || randomY < size/2) {
            randomX = (int) curX;
            randomY = (int) curY;
        }

        bomb = new Circle(randomX, randomY, size, actualColor);

        //sets purples transparency to clear
        if(color.equals("PURPLE")) {
            bomb.setOpacity(0.1);
        }
    }

    public Circle getBomb () {return bomb;} //getter
    public Color getColor () {return actualColor;} //getter
}

public class MainApp extends Application { //main class
    //variables
    Circle player;
    double playerSpeed = 2;
    int playerHealth = 100;
    boolean[] powerup = {false};
    int explosionSize = 30;
    int bombSize = 50;
    int damage = 20;
    int heal = 5;
    int bank = 0;
    int coin = 5;
    int levelTimer = 10;
    int bombAmount = 3;
    int wave = 1;

    boolean isGameOver = false;
    Rectangle redBar;
    Rectangle healthBar;
    double targetX;
    double targetY;
    boolean holding = false;
    Group root;
    ArrayList<String> upgrades = new ArrayList<>();

    public static void main(String[] args) { //main method
        launch(args); //starts the code
    }

    public boolean inBounds(Circle circ1, Circle circ2) { //checks if two circles overlap
        if(circ1.getBoundsInParent().intersects(circ2.getBoundsInParent())) {
            return true;
        } else {
            return false;
        }
    }

    public void applyWaveScaling() {
        if(wave == 1 || wave == 2 || wave == 3 || wave == 4) {
            bombAmount++;
            levelTimer += 5;
        } else if(wave == 10) {
            bombAmount++;
            levelTimer += 5;
            bombSize += 10;
        } else if(wave == 15) {
            bombAmount++;
            levelTimer += 5;
            bombSize += 10;
        } else if(wave == 20) {
            bombAmount++;
            levelTimer += 5;
            bombSize += 10;
        }
    }

    public void spawnBomb(int size, String color, double duration, int amount, Circle player) { //controls all bombs

        Timeline spawn = new Timeline(); //central timer
        spawn.getKeyFrames().add(new KeyFrame(Duration.seconds(duration), e -> { //ENTIRE duration

            if (isGameOver) { spawn.stop(); return; } //prevents bombs from spawning after death

            Bomb bomb = new Bomb(size, color, player.getCenterX(), player.getCenterY()); //creates a bomb
            root.getChildren().add(bomb.getBomb()); //adds the bomb to the scene
            bomb.getBomb().toBack();

            Timeline life = new Timeline( //animation timer
                    new KeyFrame(Duration.ZERO, ev -> { //beginning of animation

                        /*ALL THE JUICY MEAT*/
                        Timeline explode = new Timeline( //black, red and grey
                                new KeyFrame(Duration.ZERO, ex -> bomb.getBomb().setRadius(size + explosionSize)),
                                new KeyFrame(Duration.ZERO, ex -> bomb.getBomb().setFill(Color.GREY)),
                                new KeyFrame(Duration.millis(200), ex -> {
                                    if (inBounds(player, bomb.getBomb())) { //touching
                                        if (color.equals("GREY")) {
                                            playerHealth = 0;
                                        } else {
                                            takeDamage(damage);
                                        }
                                    }
                                    bomb.getBomb().setCenterX(1500);
                                    bomb.getBomb().setCenterY(1500);
                                    root.getChildren().remove(bomb.getBomb());
                                }));
                        explode.setCycleCount(1);

                        Double[] time1 = {duration/15}; //black and grey
                        Double[] time2 = {duration/30};
                        Timeline slowTicking = new Timeline(
                                new KeyFrame(Duration.seconds(time1[0]), a -> bomb.getBomb().setFill(Color.DARKRED)),
                                new KeyFrame(Duration.seconds(time1[0] + duration/15), a -> bomb.getBomb().setFill(bomb.getColor())),
                                new KeyFrame(Duration.seconds(time1[0] + duration/15), a -> time1[0] += duration/15)
                        );
                        Timeline fastTicking = new Timeline(
                                new KeyFrame(Duration.seconds(time2[0]), a -> bomb.getBomb().setFill(Color.DARKRED)),
                                new KeyFrame(Duration.seconds(time2[0] + duration/30), a -> bomb.getBomb().setFill(bomb.getColor())),
                                new KeyFrame(Duration.seconds(time2[0] + duration/30), a -> time2[0] += duration/30)
                        );

                        Timeline tick = new Timeline(new KeyFrame(Duration.seconds(0.5), l -> { //orange, green, and purple
                            if (inBounds(player, bomb.getBomb())) { //touching
                                if(color.equals("ORANGE")) {takeDamage(damage);}
                                if(color.equals("GREEN")) {healHealth(heal);}
                                if(color.equals("PURPLE")) {bomb.getBomb().setOpacity(Math.min(1.0, bomb.getBomb().getOpacity() + 0.34));}
                            } if(color.equals("PURPLE") && bomb.getBomb().getOpacity() >= 1.0) { //activate powerup
                                powerup[0] = true;
                                bomb.getBomb().setOpacity(0);
                                bomb.getBomb().setCenterX(1500);
                                bomb.getBomb().setCenterY(1500);
                                root.getChildren().remove(bomb.getBomb());
                            }
                        }));
                        tick.setCycleCount(Timeline.INDEFINITE);
                        tick.play(); //happens at slower intervals

                        boolean[] hasExploded = {false}; //red toggle
                        boolean[] hasClaimed = {false}; //yellow toggle
                        Timeline singleTick = new Timeline(new KeyFrame(Duration.millis(16), r -> { //red and yellow
                            if (hasExploded[0]) {return;}
                            if (hasClaimed[0]) {return;}
                            if (inBounds(player, bomb.getBomb())) { //touching
                                if(color.equals("RED")) {
                                    explode.play();
                                    hasExploded[0] = true;
                                } if(color.equals("GOLD")) {
                                    addMoney(coin);
                                    bomb.getBomb().setCenterX(1500);
                                    bomb.getBomb().setCenterY(1500);
                                    root.getChildren().remove(bomb.getBomb());
                                    hasClaimed[0] = true;
                                }
                            }
                        }));
                        singleTick.setCycleCount(Timeline.INDEFINITE);
                        singleTick.play(); //only happens once per bomb

                        if(color.equals("BLACK") || color.equals("GREY")) { //black and grey
                            slowTicking.setCycleCount(3);
                            fastTicking.setCycleCount(6);
                            slowTicking.setOnFinished(a -> fastTicking.play()); //fast after slow
                            fastTicking.setOnFinished(a -> explode.play()); //explode after fast
                            slowTicking.play();
                        }

                    }),
                    new KeyFrame(Duration.seconds(duration), ev -> { //end of animation
                        bomb.getBomb().setCenterX(1500);
                        bomb.getBomb().setCenterY(1500);
                        root.getChildren().remove(bomb.getBomb()); //removes bomb after duration
                    })
            );

            life.setCycleCount(1);
            life.play(); //run animation
        }));

        spawn.setCycleCount(amount);
        spawn.play(); //run central
    }

    public void healHealth(int heal) { //add playerHealth
        if(heal > 100 - playerHealth) {
            playerHealth = 100;
        } else {
            playerHealth += heal;
        }
    }

    public void takeDamage(int damage) { //subtract playerHealth
        playerHealth -= damage;
    }

    public void addMoney(int coin) { //add to bank
        bank += coin;
    }

    public void subtractMoney(int coin) { //broke
        bank -= coin;
    }

    public void selection(Timeline timeline) {
        //create 3 grey rectangles
        Rectangle option1 = new Rectangle(81, 100, 250, 200);
        option1.setFill(Color.GREY);
        Rectangle option2 = new Rectangle(81, 350, 250, 200);
        option2.setFill(Color.GREY);
        Rectangle option3 = new Rectangle(81, 600, 250, 200);
        option3.setFill(Color.GREY);

        //create 3 random textboxes from upgrades
        Random rand = new Random();

        int randomIndex = rand.nextInt(upgrades.size()); //first upgrade
        Text text1 = new Text(85, 200, upgrades.get(randomIndex));

        randomIndex = rand.nextInt(upgrades.size());
        Text text2 = new Text(85, 450, upgrades.get(randomIndex));

        randomIndex = rand.nextInt(upgrades.size());
        Text text3 = new Text(85, 700, upgrades.get(randomIndex));

        Group options = new Group(option1, option2, option3, text1, text2, text3);
        root.getChildren().add(options);

        //compute the upgrades
        option1.setOnMousePressed(e -> {
            compute(text1.getText());
        });
        option2.setOnMousePressed(e -> {
            compute(text2.getText());
        });
        option3.setOnMousePressed(e -> {
            compute(text3.getText());
        });

        options.setOnMousePressed(e -> {
            root.getChildren().remove(options);
            powerup[0] = false;
            timeline.play();
        });
    }

    public void compute(String upgrade) {
        if(upgrade.equals("+10% speed, +10% bomb size")) { //SPEED
            playerSpeed *= 1.10;
            bombSize = (int)(bombSize * 1.10);
        } else if(upgrade.equals("+25% speed, COST: 50 coins") && bank >= 50) {
            bank -= 50;
            playerSpeed *= 1.25;
        } else if(upgrade.equals("+5% speed, COST: 15 coins") && bank >= 15) {
            bank -= 15;
            playerSpeed *= 1.05;
        } else if(upgrade.equals("+50% speed, COST: 100 coins") && bank >= 100) {
            bank -= 100;
            playerSpeed *= 1.50;
        } else if(upgrade.equals("+50% speed, +50 explosion size")) {
            playerSpeed *= 1.50;
            explosionSize += 50;
        } else if(upgrade.equals("+10 health")) { //HEALTH
            healHealth(10);
        } else if(upgrade.equals("+25 health, COST: 25 coins") && bank >= 25) {
            healHealth(25);
            bank -= 25;
        } else if(upgrade.equals("+50 health,  COST: 50 coins") && bank >= 50) {
            healHealth(50);
            bank -= 50;
        } else if(upgrade.equals("full health, COST: 100 coins") && bank >= 100) {
            healHealth(100);
            bank -= 100;
        } else if(upgrade.equals("full health, x2 bomb damage")) {
            healHealth(100);
            damage *= 2;
        } else if(upgrade.equals("+10 coin")) { //COIN
            bank += 10;
        } else if(upgrade.equals("+5 coin value, COST: 25 coins") && bank >= 25) {
            coin += 5;
            bank -= 25;
        } else if(upgrade.equals("+10 coin value, COST: 50 coins") && bank >= 50) {
            bank -= 50;
        } else if(upgrade.equals("x2 coin value, COST: 100 coins") && bank >= 100) {
            bank -= 100;
            coin *= 2;
        } else if(upgrade.equals("x2 coin value, x2 bomb size")) {
            coin *= 2;
            bombSize *= 2;
        } else if(upgrade.equals("+5 heal amount, +5 bomb damage")) { //EXTRAS
            heal += 5;
            damage += 5;
        } else if(upgrade.equals("+10 heal amount, +10 bomb damage")) {
            heal += 10;
            damage += 10;
        } else if(upgrade.equals("+20 heal amount, -1 player speed")) {
            heal += 20;
            playerSpeed -= 1;
        } else if(upgrade.equals("+20 coin, +10s round duration")) {
            bank += 20;
            levelTimer += 5;
            bombAmount += 2;
        } else if(upgrade.equals("reset bombs, +30s round duration")) {
            damage = 5;
            bombSize = 30;
            explosionSize = 25;
            levelTimer += 30;
            bombAmount += 6;
        } else if(upgrade.equals("mango mango mango")) {
            healHealth(67);
            playerSpeed += 0.67;
            bank = 67;

        }
    }

    @Override
    public void start(Stage stage) { //start method
        //ui elements
        double sceneWidth = 412;
        double sceneHeight = 915;
        player = new Circle(206, 457.5, 25, Color.BLUE); //spawns in the middle
        redBar = new Rectangle(81, 30, 250, 20); //underneath the healthbar
        redBar.setFill(Color.RED);
        healthBar = new Rectangle(81, 30, 250, 20); //spawns at the top
        healthBar.setFill(Color.GREEN);
        Text displayMoney = new Text(20, 30, Integer.toString(bank));
        Text waveNumber = new Text(370, 30, Integer.toString(wave));
        displayMoney.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        waveNumber.setFont(Font.font("Arial", FontWeight.BOLD, 20));

        //death stuff
        Text gameOverText = new Text("YOU DIED");
        gameOverText.setFont(Font.font("Arial", FontWeight.BOLD, 48));
        gameOverText.setFill(Color.RED);
        Button retryButton = new Button("REVIVE");
        Button stopButton = new Button("STOP");
        retryButton.setStyle("-fx-font-size: 16px; -fx-padding: 10 20 10 20;");
        stopButton.setStyle("-fx-font-size: 16px; -fx-padding: 10 20 10 20;");
        HBox buttonContainer = new HBox(20, retryButton, stopButton);
        buttonContainer.setAlignment(Pos.CENTER);
        VBox deathLayout = new VBox(40, gameOverText, buttonContainer);
        deathLayout.setAlignment(Pos.CENTER);
        deathLayout.setStyle("-fx-background-color: #111111;");

        //upgrade list
        upgrades.add("+10% speed, +10% bomb size");
        upgrades.add("+25% speed, COST: 50 coins");
        upgrades.add("+5% speed, COST: 15 coins");
        upgrades.add("+50% speed, COST: 100 coins");
        upgrades.add("+50% speed, +50 explosion size");
        upgrades.add("+10 health");
        upgrades.add("+25 health, COST: 25 coins");
        upgrades.add("+50 health, COST: 50 coins");
        upgrades.add("full health, COST: 100 coins");
        upgrades.add("full health, x2 bomb damage");
        upgrades.add("+10 coin");
        upgrades.add("+5 coin value, COST: 25 coins");
        upgrades.add("+10 coin value, COST: 50 coins");
        upgrades.add("x2 coin value, COST: 100 coins");
        upgrades.add("x2 coin value, x2 bomb size");
        upgrades.add("+5 heal amount, +5 bomb damage");
        upgrades.add("+10 heal amount, +10 bomb damage");
        upgrades.add("+20 heal amount, -1 player speed");
        upgrades.add("+20 coin, +10s round duration");
        upgrades.add("reset bombs, +30s round duration");
        upgrades.add("mango mango mango");

        root = new Group(player, redBar, healthBar, displayMoney, waveNumber);
        Scene scene = new Scene(root, sceneWidth, sceneHeight, Color.WHITE); //the WINDOW
        Scene death = new Scene(deathLayout, sceneWidth, sceneHeight);

        //functions
        stopButton.setOnAction(e -> { //stops program
            javafx.application.Platform.exit(); //closes all the windows
            System.exit(0); //stops the program
        });

        scene.setOnMousePressed(e -> { //activates once
            holding = true; //turns on dragging
            if(e.getSceneX() <= sceneWidth && e.getSceneX() >= 0 &&
                    e.getSceneY() <= sceneHeight && e.getSceneY() >= 0) { //within scene bounds
                targetX = e.getSceneX(); //mouse x
                targetY = e.getSceneY(); //mouse y
            }
        });

        scene.setOnMouseDragged(e -> { //activates while held
            if(holding && e.getSceneX() <= sceneWidth && e.getSceneX() >= 0 &&
                    e.getSceneY() <= sceneHeight && e.getSceneY() >= 0) { //within scene bounds
                targetX = e.getSceneX(); //mouse x
                targetY = e.getSceneY(); //mouse y
            }
        });

        scene.setOnMouseReleased(e -> holding = false); //stops player movement when you let go

        Timeline[] infinity = new Timeline[1]; //stage 6
        Timeline[] levelTenToFifteen = new Timeline[1]; //stage 6
        Timeline[] levelSixToTen = new Timeline[1]; //stage 6

        infinity[0] = new Timeline( //stage 6
                new KeyFrame(Duration.ZERO, e -> { //during the round
                    applyWaveScaling();
                    spawnBomb(bombSize, "BLACK", 1.0, bombAmount, player);
                    spawnBomb(bombSize, "BLACK", 1.1, bombAmount, player);
                    spawnBomb(bombSize, "BLACK", 1.2, bombAmount, player);
                    spawnBomb(bombSize, "BLACK", 1.3, bombAmount, player);
                    spawnBomb(bombSize, "BLACK", 2.0, bombAmount, player);
                    spawnBomb(bombSize, "BLACK", 2.1, bombAmount, player);
                    spawnBomb(bombSize, "BLACK", 2.2, bombAmount, player);
                    spawnBomb(bombSize+10, "ORANGE", 3.0, bombAmount, player);
                    spawnBomb(bombSize+10, "ORANGE", 3.1, bombAmount, player);
                    spawnBomb(bombSize+10, "ORANGE", 3.2, bombAmount, player);
                    spawnBomb(bombSize+10, "ORANGE", 3.3, bombAmount, player);
                    spawnBomb(bombSize*2, "GREY", (levelTimer/2), 1, player);
                    spawnBomb(bombSize*2, "GREY", (levelTimer/3), 1, player);
                    spawnBomb(bombSize*2, "GREY", ((2*levelTimer)/3), 1, player);
                    spawnBomb(bombSize, "GREEN", 3, bombAmount, player);
                    spawnBomb(bombSize, "GOLD", 3, bombAmount, player);
                }),
                new KeyFrame(Duration.seconds(levelTimer), e -> { //at the end of the round
                    wave++;
                    levelTimer++;
                    PauseTransition pause = new PauseTransition(Duration.seconds(10));
                    pause.setOnFinished(event -> {selection(infinity[0]);});
                    pause.play();
                })
        );
        levelTenToFifteen[0] = new Timeline( //stage 6
                new KeyFrame(Duration.ZERO, e -> { //during the round
                    applyWaveScaling();
                    spawnBomb(bombSize, "BLACK", 2.0, bombAmount, player);
                    spawnBomb(bombSize, "BLACK", 2.1, bombAmount, player);
                    spawnBomb(bombSize, "BLACK", 2.2, bombAmount, player);
                    spawnBomb(bombSize, "BLACK", 2.3, bombAmount, player);
                    spawnBomb(bombSize, "BLACK", 2.4, bombAmount, player);
                    spawnBomb(bombSize, "BLACK", 2.5, bombAmount, player);
                    spawnBomb(bombSize+10, "ORANGE", 3.0, bombAmount, player);
                    spawnBomb(bombSize+10, "ORANGE", 3.1, bombAmount, player);
                    spawnBomb(bombSize+10, "ORANGE", 3.2, bombAmount, player);
                    spawnBomb(bombSize+10, "ORANGE", 3.3, bombAmount, player);
                    spawnBomb(bombSize*2, "GREY", (levelTimer/2), 1, player);
                    spawnBomb(bombSize*2, "GREY", (levelTimer/3), 1, player);
                    spawnBomb(bombSize, "GREEN", 3, bombAmount, player);
                    spawnBomb(bombSize, "GOLD", 3, bombAmount, player);
                }),
                new KeyFrame(Duration.seconds(levelTimer), e -> { //at the end of the round
                    wave++;
                    levelTimer++;
                    PauseTransition pause = new PauseTransition(Duration.seconds(10));
                    pause.setOnFinished(event -> {
                        if(wave <= 15) {
                            selection(levelTenToFifteen[0]);
                        } else {
                            selection(infinity[0]);
                        }
                    });
                    pause.play();
                })
        );
        levelSixToTen[0] = new Timeline( //stage 6
                new KeyFrame(Duration.ZERO, e -> { //during the round
                    applyWaveScaling();
                    spawnBomb(bombSize, "BLACK", 2.0, bombAmount, player);
                    spawnBomb(bombSize, "BLACK", 2.1, bombAmount, player);
                    spawnBomb(bombSize, "BLACK", 2.2, bombAmount, player);
                    spawnBomb(bombSize, "BLACK", 2.3, bombAmount, player);
                    spawnBomb(bombSize, "BLACK", 2.4, bombAmount, player);
                    spawnBomb(bombSize+10, "ORANGE", 3.0, bombAmount, player);
                    spawnBomb(bombSize+10, "ORANGE", 3.1, bombAmount, player);
                    spawnBomb(bombSize+10, "ORANGE", 3.2, bombAmount, player);
                    spawnBomb(bombSize*2, "GREY", (levelTimer/3), 1, player);
                    spawnBomb(bombSize*2, "GREY", (levelTimer/2), 1, player);
                    spawnBomb(bombSize, "GREEN", 3, bombAmount, player);
                    spawnBomb(bombSize, "GOLD", 3, bombAmount, player);
                }),
                new KeyFrame(Duration.seconds(levelTimer), e -> { //at the end of the round
                    wave++;
                    levelTimer++;
                    PauseTransition pause = new PauseTransition(Duration.seconds(10));
                    pause.setOnFinished(event -> {
                        if(wave < 10) {
                            selection(levelSixToTen[0]);
                        } else {
                            selection(levelTenToFifteen[0]);
                        }
                    });
                    pause.play();
                })
        );
        Timeline levelFive = new Timeline( //stage 5
                new KeyFrame(Duration.ZERO, e -> { //during the round
                    applyWaveScaling();
                    spawnBomb(bombSize, "BLACK", 3.0, bombAmount, player);
                    spawnBomb(bombSize, "BLACK", 3.1, bombAmount, player);
                    spawnBomb(bombSize, "BLACK", 3.2, bombAmount, player);
                    spawnBomb(bombSize, "BLACK", 3.3, bombAmount, player);
                    spawnBomb(bombSize+10, "ORANGE", 3.0, bombAmount, player);
                    spawnBomb(bombSize+10, "ORANGE", 3.1, bombAmount, player);
                    spawnBomb(bombSize+10, "ORANGE", 3.2, bombAmount, player);
                    spawnBomb(bombSize*2, "GREY", (levelTimer/2), 1, player);
                    spawnBomb(bombSize, "GREEN", 3, bombAmount, player);
                    spawnBomb(bombSize, "GOLD", 3, bombAmount, player);
                }),
                new KeyFrame(Duration.seconds(levelTimer), e -> { //at the end of the round
                    wave++;
                    PauseTransition pause = new PauseTransition(Duration.seconds(10));
                    pause.setOnFinished(event -> {selection(levelSixToTen[0]);});
                    pause.play();
                })
        );
        Timeline levelFour = new Timeline( //stage 4
                new KeyFrame(Duration.ZERO, e -> { //during the round
                    applyWaveScaling();
                    spawnBomb(bombSize, "BLACK", 3.0, bombAmount, player);
                    spawnBomb(bombSize, "BLACK", 3.1, bombAmount, player);
                    spawnBomb(bombSize, "BLACK", 3.2, bombAmount, player);
                    spawnBomb(bombSize, "BLACK", 3.3, bombAmount, player);
                    spawnBomb(bombSize+10, "ORANGE", 3.0, bombAmount, player);
                    spawnBomb(bombSize+10, "ORANGE", 3.1, bombAmount, player);
                    spawnBomb(bombSize, "GREEN", 3, bombAmount, player);
                    spawnBomb(bombSize, "GOLD", 3, bombAmount, player);
                }),
                new KeyFrame(Duration.seconds(levelTimer), e -> { //at the end of the round
                    wave++;
                    PauseTransition pause = new PauseTransition(Duration.seconds(10));
                    pause.setOnFinished(event -> {selection(levelFive);});
                    pause.play();
                })
        );
        Timeline levelThree = new Timeline( //stage 3
                new KeyFrame(Duration.ZERO, e -> { //during the round
                    applyWaveScaling();
                    spawnBomb(bombSize, "BLACK", 3, bombAmount, player);
                    spawnBomb(bombSize, "BLACK", 3, bombAmount, player);
                    spawnBomb(bombSize, "BLACK", 3, bombAmount, player);
                    spawnBomb(bombSize, "BLACK", 3, bombAmount, player);
                    spawnBomb(bombSize+10, "ORANGE", 3, bombAmount, player);
                    spawnBomb(bombSize, "GREEN", 3, bombAmount, player);
                    spawnBomb(bombSize, "GOLD", 3, bombAmount, player);
                }),
                new KeyFrame(Duration.seconds(levelTimer), e -> { //at the end of the round
                    wave++;
                    PauseTransition pause = new PauseTransition(Duration.seconds(10));
                    pause.setOnFinished(event -> {selection(levelFour);});
                    pause.play();
                })
        );
        Timeline levelTwo = new Timeline( //stage 2
                new KeyFrame(Duration.ZERO, e -> { //during the round
                    applyWaveScaling();
                    spawnBomb(bombSize, "BLACK", 3, bombAmount, player);
                    spawnBomb(bombSize, "BLACK", 3, bombAmount, player);
                    spawnBomb(bombSize, "BLACK", 3, bombAmount, player);
                    spawnBomb(bombSize, "GREEN", 3, bombAmount, player);
                    spawnBomb(bombSize, "GOLD", 3, bombAmount, player);
                }),
                new KeyFrame(Duration.seconds(levelTimer), e -> { //at the end of the round
                    wave++;
                    PauseTransition pause = new PauseTransition(Duration.seconds(10));
                    pause.setOnFinished(event -> {selection(levelThree);});
                    pause.play();
                })
        );
        Timeline levelOne = new Timeline( //stage 1
                new KeyFrame(Duration.ZERO, e -> { //during the round
                    applyWaveScaling();
                    spawnBomb(bombSize, "BLACK", 3, bombAmount, player);
                    spawnBomb(bombSize, "BLACK", 3, bombAmount, player);
                    spawnBomb(bombSize, "BLACK", 3, bombAmount, player);
                    spawnBomb(bombSize, "GOLD", 3, bombAmount, player);
                }),
                new KeyFrame(Duration.seconds(levelTimer), e -> { //at the end of the round
                    wave++;
                    PauseTransition pause = new PauseTransition(Duration.seconds(10));
                    pause.setOnFinished(event -> {selection(levelTwo);});
                    pause.play();
                })
        );
        levelOne.play();

        boolean[] resetToggle = {false};
        Timeline update = new Timeline(new KeyFrame(Duration.millis(16), e -> { //every 60 frames
            if (holding) { //player movement
                if (player.getCenterX() < targetX) { //if mouse is to the right of player
                    player.setCenterX(player.getCenterX() + playerSpeed);
                } else if (player.getCenterX() > targetX) { //if mouse is to the left of player
                    player.setCenterX(player.getCenterX() - playerSpeed);
                }

                if (player.getCenterY() < targetY) { //if mouse is below the player
                    player.setCenterY(player.getCenterY() + playerSpeed);
                } else if (player.getCenterY() > targetY) { //if mouse is above player
                    player.setCenterY(player.getCenterY() - playerSpeed);
                }
            }

            healthBar.setWidth(250.0 * (playerHealth/100.0)); //constantly updates healthBar //health
            displayMoney.setText(Integer.toString(bank));
            waveNumber.setText(Integer.toString(wave));

            if(playerHealth <= 0) {
                if(resetToggle[0]) {return;}
                else {
                    stage.setScene(death);
                    isGameOver = true;
                    resetToggle[0] = true;
                    infinity[0].stop();
                    levelTenToFifteen[0].stop();
                    levelSixToTen[0].stop();
                    levelFive.stop();
                    levelFour.stop();
                    levelThree.stop();
                    levelTwo.stop();
                    levelOne.stop();
                }
            }
        }));
        update.setCycleCount(Timeline.INDEFINITE);
        update.play();

        retryButton.setOnAction(e -> { //resets game after death
            player.setCenterX(206);
            player.setCenterY(457.5);
            playerHealth = 100;
            stage.setScene(scene);
            levelOne.stop();
            levelTwo.stop();
            levelThree.stop();
            levelFour.stop();
            levelFive.stop();
            levelSixToTen[0].stop();
            levelTenToFifteen[0].stop();
            infinity[0].stop();
            levelOne.play();
            isGameOver = false;
            resetToggle[0] = false;
        });


        //final steps
        stage.setTitle("BOMB_RUSH.IO");
        stage.setScene(scene);
        stage.show();
    }
}