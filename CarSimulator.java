import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class CarSimulator extends JFrame implements KeyListener, ActionListener
{
    // this is the main drawing area where everything gets shown
    private CarPanel drawingPanel;

    // this just tells the user what to do
    private JLabel instructions;

    // button to restart the game after you lose
    private JButton resetButton;

    // timer keeps the game moving automatically
    private Timer gameTimer;

    // starting x position of the player's car
    private int carX = 195;

    // y stays the same since the player car only moves left and right
    private final int carY = 450;

    // color of the player's car
    private Color carColor = Color.GRAY;

    // starting position of the falling obstacle car
    private int obstacleX = 200;
    private int obstacleY = 0;

    // keeps track of score
    private int score = 0;

    // checks if the game ended or not
    private boolean gameOver = false;

    public CarSimulator()
    {
        // sets the title at the top of the window
        setTitle("Krish's Car Dodge Game");

        // size of the game window
        setSize(500, 600);

        // closes the program properly when you press the x
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // lets us put things in north, center, south, etc
        setLayout(new BorderLayout());

        // instructions shown at the top
        instructions = new JLabel("Use LEFT and RIGHT arrow keys to dodge the falling cars. Press Reset to play again.", SwingConstants.CENTER);

        // makes the panel where the game is drawn
        drawingPanel = new CarPanel();
        drawingPanel.setBackground(Color.WHITE);

        // reset button
        resetButton = new JButton("Reset Game");
        resetButton.addActionListener(this);

        // panel just to hold the button
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(resetButton);

        // adds everything into the frame
        add(instructions, BorderLayout.NORTH);
        add(drawingPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // listens for keyboard input
        addKeyListener(this);
        setFocusable(true);

        // timer runs every 40 milliseconds so the obstacle keeps falling
        gameTimer = new Timer(40, this);
        gameTimer.start();

        // makes the window appear
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e)
    {
        // if reset button is pressed, put everything back to the start
        if (e.getSource() == resetButton)
        {
            carX = 195;
            obstacleX = (int)(Math.random() * 350);
            obstacleY = 0;
            score = 0;
            gameOver = false;
            carColor = Color.GRAY;
            gameTimer.start();
            drawingPanel.repaint();

            // gives focus back so arrow keys still work after pressing the button
            requestFocusInWindow();
        }

        // this part keeps the actual game running
        else if (e.getSource() == gameTimer)
        {
            if (!gameOver)
            {
                // move obstacle car down the screen
                obstacleY += 8;

                // score goes up the longer you survive
                score++;

                // if obstacle goes off screen, send it back to the top randomly
                if (obstacleY > 600)
                {
                    obstacleY = -80;
                    obstacleX = (int)(Math.random() * 350);
                }

                // invisible rectangles used to check if the cars crash
                Rectangle playerCar = new Rectangle(carX, carY, 108, 40);
                Rectangle obstacleCar = new Rectangle(obstacleX, obstacleY, 108, 40);

                // if they touch, game is over
                if (playerCar.intersects(obstacleCar))
                {
                    gameOver = true;
                    gameTimer.stop();
                }

                // redraws the panel every timer tick
                drawingPanel.repaint();
            }
        }
    }

    public void keyPressed(KeyEvent e)
    {
        int key = e.getKeyCode();

        // only let the player move if the game is still going
        if (!gameOver)
        {
            if (key == KeyEvent.VK_LEFT)
                carX -= 15;
            else if (key == KeyEvent.VK_RIGHT)
                carX += 15;

            // stops the car from leaving the screen
            if (carX < 0)
                carX = 0;
            if (carX > 370)
                carX = 370;

            drawingPanel.repaint();
        }
    }

    public void keyReleased(KeyEvent e)
    {
        // not needed here but still has to be included
    }

    public void keyTyped(KeyEvent e)
    {
        // not needed here either
    }

    class CarPanel extends JPanel
    {
        public void paintComponent(Graphics g)
        {
            super.paintComponent(g);

            // sky background
            g.setColor(new Color(170, 220, 255));
            g.fillRect(0, 0, getWidth(), getHeight());

            // grass on both sides of the road
            g.setColor(new Color(90, 180, 90));
            g.fillRect(0, 0, 60, getHeight());
            g.fillRect(getWidth() - 60, 0, 60, getHeight());

            // road in the middle
            g.setColor(Color.DARK_GRAY);
            g.fillRect(60, 0, getWidth() - 120, getHeight());

            // white road lines
            g.setColor(Color.WHITE);
            for (int i = 0; i < getHeight(); i += 60)
            {
                g.fillRect(160, i, 10, 30);
                g.fillRect(320, i, 10, 30);
            }

            // score display
            g.setColor(Color.BLACK);
            g.setFont(new Font("Arial", Font.BOLD, 20));
            g.drawString("Score: " + score, 20, 30);

            // draws the player car
            drawCar(g, carX, carY, carColor);

            // draws the falling obstacle car
            drawCar(g, obstacleX, obstacleY, Color.RED);

            // shows game over box if you crash
            if (gameOver)
            {
                g.setColor(Color.BLACK);
                g.fillRect(100, 180, 280, 100);

                g.setColor(Color.RED);
                g.setFont(new Font("Arial", Font.BOLD, 28));
                g.drawString("GAME OVER", 145, 220);

                g.setColor(Color.WHITE);
                g.setFont(new Font("Arial", Font.BOLD, 18));
                g.drawString("Press Reset to play again", 135, 250);
            }
        }

        public void drawCar(Graphics g, int x, int y, Color bodyColor)
        {
            // main body of the car
            g.setColor(bodyColor);
            g.fillRect(x, y, 108, 30);

            // top part / roof
            g.fillRect(x + 25, y - 20, 60, 20);

            // front lights
            g.setColor(Color.YELLOW);
            g.fillOval(x + 4, y + 2, 13, 13);

            // back lights
            g.setColor(Color.RED);
            g.fillRect(x + 92, y + 5, 14, 7);

            // windows
            g.setColor(Color.LIGHT_GRAY);
            g.fillRect(x + 30, y - 15, 25, 15);
            g.fillRect(x + 60, y - 15, 20, 15);

            // spoiler at the back
            g.setColor(Color.BLACK);
            g.fillRect(x + 100, y - 15, 5, 15);
            g.fillRect(x + 92, y - 15, 25, 5);

            // wheels
            g.setColor(Color.BLACK);
            g.fillOval(x + 15, y + 20, 20, 20);
            g.fillOval(x + 75, y + 20, 20, 20);

            // rims inside the wheels
            g.setColor(Color.WHITE);
            g.fillOval(x + 20, y + 25, 10, 10);
            g.fillOval(x + 80, y + 25, 10, 10);
        }
    }

    public static void main(String[] args)
    {
        // starts the whole game
        new CarSimulator();
    }
}