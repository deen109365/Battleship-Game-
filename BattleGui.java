/**
 * BattleGui: 
 * 
 * @author Ratul
 * @version 1.0
 * 
 * This class implements a GUI for the Battleships game.
 * It allows the user to start a new game, load/save a game, view grid and fire shots at the grid.
 * The grid is displayed using JButtons, and ships are randomly placed on the grid.
 * 
 * Notes:
 * - Ships are represented by their first letter (B for Battleship, C for Cruiser, etc.).
 * - Hits are marked with 'X', and misses are marked with 'O'.
 * - The game state can be saved to and loaded from a text file.
 */
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.sound.sampled.*;

public class BattleGui implements ActionListener 
{
    private final static String DEFAULT_FILENAME = "battlegui.txt";
    private int GRID_SIZE = 6;
    private JButton[] buttonArray;
    private char[][] grid; // Represents the game grid
    private List<Ship> ships; // List of ships in the game
    private int shotsFired; // Tracks the number of shots fired
    private boolean gameOver; // Tracks if the game is over
    private boolean playerTurn = true; // Tracks whose turn it is (player or computer)

    // Constructor initializes the grid and ships
    public BattleGui() 
    {
        grid = new char[GRID_SIZE][GRID_SIZE];
        ships = new ArrayList<>();
        shotsFired = 0;
        gameOver = false;
        initializeGrid();
    }

    /**
     * A method that initializes the grid with empty cells
     */
    private void initializeGrid() 
    {
        for (int i = 0; i < GRID_SIZE; i++) 
        {
            for (int j = 0; j < GRID_SIZE; j++) 
            {
                grid[i][j] = ' ';
            }
        }
    }

    /** 
     * A method to create a menu bar for the GUI
     */
    public JMenuBar createMenu() 
    {

        JMenuBar menuBar = new JMenuBar();
        JMenu menu = new JMenu("Menu");
        JMenuItem menuItem;

        menuBar.add(menu);

        // Menu items for New Game, Load Game, Save Game, and View Grid
        menuItem = new JMenuItem("New Game");
        menuItem.addActionListener(this);
        menu.add(menuItem);

        menuItem = new JMenuItem("Load Game");
        menuItem.addActionListener(this);
        menu.add(menuItem);

        menuItem = new JMenuItem("Save Game");
        menuItem.addActionListener(this);
        menu.add(menuItem);

        menuItem = new JMenuItem("View Grid");
        menuItem.addActionListener(this);
        menu.add(menuItem);

        return menuBar;
    }

    /** 
     * A method to create the content pane with the grid of buttons
     */
    public Container createContentPane() 
    {
        int numButtons = GRID_SIZE * GRID_SIZE;
        JPanel gridPanel = new JPanel(new GridLayout(GRID_SIZE, GRID_SIZE));
        buttonArray = new JButton[numButtons];

        for (int i = 0; i < numButtons; i++) 
        {
            buttonArray[i] = new JButton(" ");
            buttonArray[i].setActionCommand("" + i); // String "0", "1" etc. 
            buttonArray[i].addActionListener(this);
            buttonArray[i].setBackground(Color.WHITE);
            gridPanel.add(buttonArray[i]);
        }

        return gridPanel;
    }

    /**
     * A method to handle events from the menu and the grid buttons
     */
    public void actionPerformed(ActionEvent e) 
    {
        String classname = getClassName(e.getSource());
        JComponent component = (JComponent) (e.getSource());

        if (classname.equals("JMenuItem")) 
        {
            JMenuItem menuSource = (JMenuItem) (e.getSource());
            String menuText = menuSource.getText();

            // Handling menu options
            if (menuText.equals("Load Game")) 
            {
                LoadGame();
            } 
            else if (menuText.equals("Save Game")) 
            {
                SaveGame();
            } 
            else if (menuText.equals("New Game")) 
            {
            NewGame();
            } 
            else if (menuText.equals("View Grid"))
            {
                viewGrid();
            }
        } 
        
        else if (classname.equals("JButton")) 
        {
            JButton button = (JButton) (e.getSource());
            int bnum = Integer.parseInt(button.getActionCommand());
            int row = bnum / GRID_SIZE;
            int col = bnum % GRID_SIZE;

            // Handling grid button click (fire shot)
            if (playerTurn) 
            {
                fireShot(row, col);
                playerTurn = false; // Switching  to computer's turn
                if (!gameOver) 
                {
                    computerShot(); // Computer takes its turn
                    playerTurn = true; // Switching back to player's turn
                }
            }
        }
    }

    /** 
     * A method to return the class name of the given object
     */
    protected String getClassName(Object m) 
    {
        String classString = m.getClass().getName();
        int dotIndex = classString.lastIndexOf(".");
        return classString.substring(dotIndex + 1);
    }

    /**
     * Starting a new game by resetting the grid and placing ships randomly
     */
    public void NewGame() 
    {
        initializeGrid();
        ships.clear();
        shotsFired = 0;
        gameOver = false;
        playerTurn = true;

        // Placing ships randomly
        placeShip(4, 'B'); // Battleship
        placeShip(3, 'C'); // Cruiser
        placeShip(3, 'C'); // Cruiser
        placeShip(2, 'D'); // Destroyer
        placeShip(2, 'D'); // Destroyer
        placeShip(2, 'D'); // Destroyer
        placeShip(1, 'S'); // Submarine
        placeShip(1, 'S'); // Submarine
        placeShip(1, 'S'); // Submarine

        updateGridDisplay();
        System.out.println("New game started.Ships gonna be placed randomly now.");
    }

    /**
     * A method to placing a ship of the given size and type on the grid
     * @param:size,type
     * @return:none
     */
    private void placeShip(int size, char type) 
    {
        Random rand = new Random();
        boolean place = false;

        while (!place) 
        {
            int row = rand.nextInt(GRID_SIZE);
            int col = rand.nextInt(GRID_SIZE);
            boolean horizontal = rand.nextBoolean();

            if (canPlaceShip(row, col, size, horizontal)) 
            {
                for (int i = 0; i < size; i++) 
                {
                    if (horizontal) 
                    {
                        grid[row][col + i] = type;
                    } 
                    else 
                    {
                        grid[row + i][col] = type;
                    }
                }
                ships.add(new Ship(size, type, row, col, horizontal));
                place = true;
            }
        }
    }

    /** 
     * A method to check if a ship can be placed at the given position
     * @param:row,col,size,horizontal
     * @return:true
     */
    private boolean canPlaceShip(int row, int col, int size, boolean horizontal) 
    {
        if (horizontal) 
        {
            if (col + size > GRID_SIZE) 
            return false;
            for (int i = 0; i < size; i++) 
            {
                if (grid[row][col + i] != ' ') 
                return false;
            }
        } 
        else 
        {
            if (row + size > GRID_SIZE) 
            return false;
            for (int i = 0; i < size; i++) 
            {
                if (grid[row + i][col] != ' ') 
                return false;
            }
        }
        return true;
    }

    /** 
     * A method to fire a shot at the specified row and column
     * @param:row,col
     * @return:none
     */
    public void fireShot(int row, int col) 
    {   
    if (gameOver) 
     {
        System.out.println("That's the end. You can start a new game to play again.");
        return;
     }
     
    if (row < 0 || row >= GRID_SIZE || col < 0 || col >= GRID_SIZE) 
     {
        System.out.println("Your shot is invalid! Please stay within the grid.");
        return;
     }
     
    if (grid[row][col] == 'X' || grid[row][col] == 'O') 
     { 
        System.out.println("You already shot at (" + row + ", " + col + ")");
        return;
     }
    
    if   (grid[row][col] == ' ')  
     {
        grid[row][col] = 'O'; // Miss
        System.out.println("Miss at (" + row + ", " + col + ")");
        playSound("miss.wav"); // Plays miss sound
     } 
     
    else 
     {
        grid[row][col] = 'X'; // Hit
        System.out.println("Hit at (" + row + ", " + col + ")");
        playSound("hit.wav"); // Plays hit sound
     }

      shotsFired++;
      updateGridDisplay();

    if (checkWin()) 
       {
         gameOver = true;
         playSound("gameover.wav"); // Plays game over sound
         JOptionPane.showMessageDialog(null, "Game Over! You win in " + shotsFired + " shots!", "Game Over", 
         JOptionPane.INFORMATION_MESSAGE);
       }
    } 

    /**
     * A method to make a random shot for the computer player
     */
    public void computerShot() 
    {
        Random ran = new Random();
        int row, col;
        do {
            row = ran.nextInt(GRID_SIZE);
            col = ran.nextInt(GRID_SIZE);
        } while (grid[row][col] == 'X' || grid[row][col] == 'O');
        fireShot(row, col);
    }

    /**
     * A method to check if all ships are sunk and declares a winner
     */
    private boolean checkWin() 
    {
        for (Ship ship : ships) 
        {
            for (int i = 0; i < ship.size; i++) 
            {
                int row = ship.horizontal ? ship.row : ship.row + i;
                int col = ship.horizontal ? ship.col + i : ship.col;

                if (grid[row][col] != 'X') 
                {
                    return false; // Ship not fully sunk
                }
            }
        }
        return true; // All ships sunk
    }

    /** 
     * A method to update the grid display based on the current state of the grid
     */
    private void updateGridDisplay() 
    {
        for (int i = 0; i < GRID_SIZE; i++) 
        {
            for (int j = 0; j < GRID_SIZE; j++) 
            {
                int bnum = i * GRID_SIZE + j;
                buttonArray[bnum].setText(Character.toString(grid[i][j]));

                // Setting button colors
                if (grid[i][j] == 'X') 
                {
                    buttonArray[bnum].setBackground(Color.ORANGE);
                } 
                else if (grid[i][j] == 'O') 
                {
                    buttonArray[bnum].setBackground(Color.CYAN);
                } 
                else 
                {
                    buttonArray[bnum].setBackground(Color.WHITE);
                }
            }
        }
    }

    /**
     * A method to save the current game state to a file
     */
    public void SaveGame() 
    {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(DEFAULT_FILENAME))) 
        {
            for (int i = 0; i < GRID_SIZE; i++) 
            {
                for (int j = 0; j < GRID_SIZE; j++) 
                {
                   writer.write(grid[i][j]);
                }
                  writer.newLine();
            }
            System.out.println("Game is saved to " + DEFAULT_FILENAME);
        } 
        catch (IOException e) 
        {
            System.out.println("Error saving game: " + e.getMessage());
        }
    }

    /**
     *A method to load a game state from a file 
     */
    public void LoadGame() 
    {
        try (BufferedReader reader = new BufferedReader(new FileReader(DEFAULT_FILENAME))) 
        {
            for (int i = 0; i < GRID_SIZE; i++) 
            {
                String line = reader.readLine();
                for (int j = 0; j < GRID_SIZE; j++) 
                {
                    grid[i][j] = line.charAt(j);
                }
            }
            updateGridDisplay();
            System.out.println("Game has been loaded from " + DEFAULT_FILENAME);
        } 
        catch (IOException e) 
        {
            System.out.println("Error loading game: " + e.getMessage());
        }
    }

    /**
     * A method to display the current state of the grid
     */
    private void viewGrid() 
    {
        StringBuilder gridState = new StringBuilder();
        for (int j = 0; j < GRID_SIZE; j++) 
        {
            for (int i = 0; i < GRID_SIZE; i++) 
            {
                gridState.append(grid[i][j]).append(" ");
            }
            gridState.append("\n");
        }
        JOptionPane.showMessageDialog(null, gridState.toString(), "Grid State", JOptionPane.INFORMATION_MESSAGE);
    }
     
    /**
     * A method to play sound
     * @param: soundFile
     */
    private void playSound(String soundFile) 
    {
        try 
        {
            File f = new File(soundFile);
            AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(f);
            Clip c = AudioSystem.getClip();
            c.open(audioInputStream);
            c.start();
        } 
        catch (Exception n) 
        {
            System.out.println("There is an error while playing sound " + n.getMessage());
        }
    }

    // This is the main method to invoke GUI 
    public static void main(String[] args) 
    {
        javax.swing.SwingUtilities.invokeLater(() -> createAndShowGUI());
    }

    /**
     * Creates and shows the GUI
     */
    private static void createAndShowGUI() 
    {
        JFrame j = new JFrame("Battleships");
        j.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        BattleGui b = new BattleGui();
        j.setJMenuBar(b.createMenu());
        j.setContentPane(b.createContentPane());
        j.setSize(300,300);
        j.setVisible(true);
    }

    // Representing a ship in the game
    private class Ship 
    {
        private int size;
        private char type;
        private int row;
        private int col;
        private boolean horizontal;

        public Ship(int size, char type, int row, int col, boolean horizontal) 
        {
            this.size = size;
            this.type = type;
            this.row = row;
            this.col = col;
            this.horizontal = horizontal;
        }
    }
}