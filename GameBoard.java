package main.java.checkers;

import com.google.gson.JsonSyntaxException;

import javax.swing.*;
import java.awt.*;

public class GameBoard extends JFrame {
    //piece constants
    public static final int EMPTY = 0;
    public static final int RED = 1;
    public static final int BLACK = 2;
    public static final int RED_KING = 3;
    public static final int BLACK_KING = 4;

    //turn constants
    public static final int TURN_RED = 1;
    public static final int TURN_BLACK = 2;

    private static final int ROWS = 8;
    private static final int COLS = 8;

    private final Client client;

    public static final Color DIALOG_RED = new Color(231, 76, 60);

    //transferred GUI componenets from checkers.java
    private JFrame mainFrame;
    private JPanel boardPanel;
    private JLabel turnLabel;
    private BoardSquare[][] visualSquares;

    //client-side rendering state only
    private int[][] boardState = new int[ROWS][COLS];
    private int selectedRow = -1;
    private int selectedCol = -1;
    private int myPlayerNumber = 0;
    private String username = "";

    //no-arg constructor 
    public GameBoard() {
        this(null);
    }

    //board connected to the network client
    public GameBoard(Client client) {
        this.client = client;
        createBoard();
        initializeSquares();
        mainFrame.setVisible(true);
    }

    //provides access to associated client
    public Client getClient() {
        return this.client;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getUsername() {
        return username;
    }

    public int getPieceAt(int row, int col) {
        return boardState[row][col];
    }

    public int getSelectedRow() {
        return selectedRow;
    }

    public int getSelectedCol() {
        return selectedCol;
    }
    public int getMyPlayerNumber() {
        return myPlayerNumber;
    }

    public void setSelectedSquare(int row, int col) {
        clearSelection();
        this.selectedRow = row;
        this.selectedCol = col;
        if (visualSquares != null) {
            visualSquares[row][col].setSelected(true);
        }
        if (boardPanel != null) {
            boardPanel.repaint();
        }
    }

    //creates main JFrame, turn label, and 8x8 grid container
    public void createBoard() {
        mainFrame = new JFrame("Checkers");
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setLayout(new BorderLayout());

        turnLabel = new JLabel("Waiting for server...", SwingConstants.CENTER);
        turnLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        turnLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainFrame.add(turnLabel, BorderLayout.NORTH);

        boardPanel = new JPanel(new GridLayout(ROWS, COLS));
        boardPanel.setPreferredSize(new Dimension(600, 600));
        mainFrame.add(boardPanel, BorderLayout.CENTER);

        visualSquares = new BoardSquare[ROWS][COLS];
    }

    //creates all 64 BoardSquareobjects and adds to grid
    public void initializeSquares() {
        boardPanel.removeAll();
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                BoardSquare square = new BoardSquare(r, c, this);
                visualSquares[r][c] = square;
                boardPanel.add(square);
            }
        }
        mainFrame.pack();
        mainFrame.setLocationRelativeTo(null);
    }

    //no-arg refresh method
    public void updateBoard() {
        SwingUtilities.invokeLater(() -> boardPanel.repaint());
    }

    //updates board using state received from server
    public void updateBoard(int[][] newBoardState) {
        SwingUtilities.invokeLater(() -> {
            if (newBoardState != null && newBoardState.length == ROWS && newBoardState[0].length == COLS) {
                for (int r = 0; r < ROWS; r++) {
                    System.arraycopy(newBoardState[r], 0, this.boardState[r], 0, COLS);
                }
            }
            clearSelection();
            boardPanel.repaint();
        });
    }

    //displays newly initializes board from server
    public void resetBoard(int[][] newBoardState) {
        updateBoard(newBoardState);
    }

    //displays whose turn it is based on the server's turn indicator
    public void updateTurnDisplay(int currentTurn) {
        SwingUtilities.invokeLater(() -> {
            String roleTag = (myPlayerNumber == TURN_RED) ? " (You: Red)" : (myPlayerNumber == TURN_BLACK) ? " (You: Black)" : "";

            if (currentTurn == TURN_RED) {
                turnLabel.setText("Red's Turn" + roleTag);
            } else if (currentTurn == TURN_BLACK) {
                turnLabel.setText("Black's Turn" + roleTag);
            } else {
                turnLabel.setText("Waiting for server...");
            }
        });
    }

    //clears currently selected square highlight
    public void clearSelection() {
        if (selectedRow != -1 && selectedCol != -1 && visualSquares != null) {
            visualSquares[selectedRow][selectedCol].setSelected(false);
        }
        selectedRow = -1;
        selectedCol = -1;
        if (boardPanel != null) {
            boardPanel.repaint();
        }
    }

    //displays game result dialog when server signals game over
    public void showGameOverDialog(String message) {
        SwingUtilities.invokeLater(() -> 
        turnLabel.setText("Game Over: " + message));
        showCustomDialog("Game Over", message);
    }

    //displays a skipped-turn notification dialog
    public void showSkippedTurnDialog(String message) {
        showCustomDialog("Turn Skipped", message);
    }

    //displays status/error feedback from the server
    public void showStatusMessage(String title, String message, int messageType) {
        showCustomDialog(title, message);
    }

    //instance wrapper that centers on mainFrame
    private void showCustomDialog(String title, String message) {
        showCustomDialog(mainFrame, title, message);
    }

    public static void showCustomDialog(Component parent,String title, String message) {
        Runnable task = () -> {
            Window owner = null;
            if (parent instanceof Window) {
                owner = (Window) parent;
            } else if (parent != null) {
                owner = SwingUtilities.getWindowAncestor(parent);
            }
            JDialog dialog = new JDialog(owner, title, Dialog.ModalityType.APPLICATION_MODAL);
            dialog.setUndecorated(true);

            JPanel card = new JPanel(new BorderLayout(0, 14));
            card.setBackground(new Color(34, 37, 42));
            card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(DIALOG_RED, 2), BorderFactory.createEmptyBorder(20, 26, 20, 26)));

            JLabel titleLabel = new JLabel(title);
            titleLabel.setFont(new Font("SansSerif", Font.BOLD, 17));
            titleLabel.setForeground(DIALOG_RED);

            JLabel msgLabel = new JLabel("<html><body style='width: 260px;'>" + message + "</body></html>");
            msgLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
            msgLabel.setForeground(new Color(236, 240, 241));

            JButton okBtn = new JButton("OK");
            okBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
            okBtn.setBackground(DIALOG_RED);
            okBtn.setForeground(Color.WHITE);
            okBtn.setOpaque(true);
            okBtn.setBorderPainted(false);
            okBtn.setFocusPainted(false);
            okBtn.setBorder(BorderFactory.createEmptyBorder(8, 24, 8, 24));
            okBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            okBtn.addActionListener(e -> dialog.dispose());

            //allow pressing enter or esc to close the dialog
            dialog.getRootPane().setDefaultButton(okBtn);
            dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(), KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);

            JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            btnPanel.setOpaque(false);
            btnPanel.add(okBtn);

            card.add(titleLabel, BorderLayout.NORTH);
            card.add(msgLabel, BorderLayout.CENTER);
            card.add(btnPanel, BorderLayout.SOUTH);

            dialog.setContentPane(card);
            dialog.pack();
            dialog.setLocationRelativeTo(owner);
            dialog.setVisible(true);
        };
        if (SwingUtilities.isEventDispatchThread()) {
            task.run();
        } else {
            SwingUtilities.invokeLater(task);
        }
    }

    public static String showCustomInputDialog(Component parent, String title, String message, String defaultValue) {
        final String[] result = {null};
        Runnable task = () -> {
            Window owner = null;
            if (parent instanceof Window) {
                owner = (Window) parent;
            } else if (parent != null) {
                owner = SwingUtilities.getWindowAncestor(parent);
            }
            
            JDialog dialog = new JDialog(owner, title, Dialog.ModalityType.APPLICATION_MODAL);
            dialog.setUndecorated(true);

            JPanel card = new JPanel(new BorderLayout(0, 12));
            card.setBackground(new Color(34, 37, 42));
            card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(DIALOG_RED, 2), BorderFactory.createEmptyBorder(20, 26, 20, 26)));

            JLabel titleLabel = new JLabel(title);
            titleLabel.setFont(new Font("SansSerif", Font.BOLD, 17));
            titleLabel.setForeground(DIALOG_RED);

            JLabel msgLabel = new JLabel("<html><body style='width: 260px;'>" + message + "</body></html>");
            msgLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
            msgLabel.setForeground(new Color(236, 240, 241));

            JTextField inputField = new JTextField(defaultValue != null ? defaultValue : "", 18);
            inputField.setFont(new Font("SansSerif", Font.PLAIN, 14));
            inputField.setBackground(new Color(48, 52, 59));
            inputField.setForeground(Color.WHITE);
            inputField.setCaretColor(Color.WHITE);
            inputField.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(DIALOG_RED, 1),BorderFactory.createEmptyBorder(6, 8, 6, 8)));

            JPanel centerPanel = new JPanel(new BorderLayout(0, 10));
            centerPanel.setOpaque(false);
            centerPanel.add(msgLabel, BorderLayout.NORTH);
            centerPanel.add(inputField, BorderLayout.CENTER);

            JButton okBtn = new JButton("OK");
            okBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
            okBtn.setBackground(DIALOG_RED);
            okBtn.setForeground(Color.WHITE);
            okBtn.setOpaque(true);
            okBtn.setBorderPainted(false);
            okBtn.setFocusPainted(false);
            okBtn.setBorder(BorderFactory.createEmptyBorder(8, 22, 8, 22));
            okBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            okBtn.addActionListener(e -> {
                result[0] = inputField.getText();
                dialog.dispose();
            });

            dialog.getRootPane().setDefaultButton(okBtn);
            dialog.getRootPane().registerKeyboardAction(
                    e -> dialog.dispose(),
                    KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0),
                    JComponent.WHEN_IN_FOCUSED_WINDOW
            );

            JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            btnPanel.setOpaque(false);
            btnPanel.add(okBtn);

            card.add(titleLabel, BorderLayout.NORTH);
            card.add(centerPanel, BorderLayout.CENTER);
            card.add(btnPanel, BorderLayout.SOUTH);

            dialog.setContentPane(card);
            dialog.pack();
            dialog.setLocationRelativeTo(owner);
            inputField.requestFocusInWindow();
            dialog.setVisible(true);
        };

        if (SwingUtilities.isEventDispatchThread()) {
            task.run();
        } else {
            try {
                SwingUtilities.invokeAndWait(task);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return result[0];
    }

    //parses raw JSON from the Client socket thread into a GameMessage
    public void handleServerJson(String json) {
        if (json == null || json.isBlank()) {
            return;
        }

        try {
            GameMessage msg = GameMessage.fromJson(json);
            handleServerMessage(msg);
        } catch (JsonSyntaxException e) {
            System.err.println("Invalid JSON from server: " + e.getMessage());
        }
    }

    //handles a deserialized GameMessage sent from server
    public void handleServerMessage(GameMessage msg) {
        if (msg == null || msg.getAction() == null) {
            return;
        }

        switch (msg.getAction()) {
            case GameMessage.WAITING -> SwingUtilities.invokeLater(() ->
                    turnLabel.setText(msg.getMessage() != null ? msg.getMessage() : "Waiting for opponent...")
            );

            case GameMessage.ASSIGN_PLAYER -> {
                this.myPlayerNumber = msg.getPlayerNumber();
                SwingUtilities.invokeLater(() -> {
                    String color = (myPlayerNumber == TURN_RED) ? "Red" : "Black";
                    mainFrame.setTitle("Checkers - Player " + myPlayerNumber + " (" + color + ")");
                });
            }
            case GameMessage.GAME_START, GameMessage.BOARD_UPDATE -> {
                if (msg.getBoardState() != null) {
                    updateBoard(msg.getBoardState());
                }
                updateTurnDisplay(msg.getCurrentTurn());
            }

            case GameMessage.INVALID_MOVE -> showStatusMessage(
                    "Invalid Move",
                    msg.getMessage() != null ? msg.getMessage() : "That move is not allowed.",
                    JOptionPane.WARNING_MESSAGE
            );

            case GameMessage.SKIP_TURN -> {
                updateTurnDisplay(msg.getCurrentTurn());
                showSkippedTurnDialog(
                        msg.getMessage() != null ? msg.getMessage() : "No valid moves available. Turn skipped."
                );
            }
            case GameMessage.GAME_OVER -> {
                if (msg.getBoardState() != null) {
                    updateBoard(msg.getBoardState());
                }
                showGameOverDialog(
                        msg.getMessage() != null ? msg.getMessage() : "Game Over."
                );
            }

            case GameMessage.OPPONENT_LEFT -> {
                String text = msg.getMessage() != null ? msg.getMessage() : "Your opponent disconnected.";
                SwingUtilities.invokeLater(() -> turnLabel.setText(text));
                showStatusMessage("Opponent Left", text, JOptionPane.INFORMATION_MESSAGE);
            }

            case GameMessage.ERROR -> showStatusMessage(
                    "Server Error",
                    msg.getMessage() != null ? msg.getMessage() : "An unexpected error occurred.",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}

