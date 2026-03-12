import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

public class Minesweeper extends JFrame {

    private JPanel mainContentPanel;
    private GamePanel currentGamePanel;

    private static final Color TEXT_MUTED = new Color(130, 130, 130);
    private static final Color BG_DARK = new Color(10, 10, 10);

    private int mouseX, mouseY;

    public enum GameMode { CLASSIC, TIME_ATTACK, ENDLESS }

    private int endlessLevel = 1;
    private int endlessRows = 8;
    private int endlessCols = 8;
    private int endlessMines = 8;

    public Minesweeper() {
        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0));
        setTitle("M I N E S W E E P E R");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);


        Image appIcon = new ImageIcon("icon.png").getImage();

        setIconImage(appIcon);

        try {
            if (Taskbar.isTaskbarSupported()) {
                Taskbar taskbar = Taskbar.getTaskbar();
                if (taskbar.isSupported(Taskbar.Feature.ICON_IMAGE)) {
                    taskbar.setIconImage(appIcon);
                }
            }
        } catch (Exception e) {
            System.out.println("Изменение иконки в Dock не поддерживается вашей системой.");
        }

        JPanel rootPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint gp = new GradientPaint(0, 0, new Color(25, 25, 25), 0, getHeight(), BG_DARK);
                g2d.setPaint(gp);
                g2d.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);

                g2d.setColor(new Color(50, 50, 50));
                g2d.setStroke(new BasicStroke(1.5f));
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
            }
        };
        rootPanel.setOpaque(false);
        setContentPane(rootPanel);

        createCustomTitleBar(rootPanel);

        mainContentPanel = new JPanel(new BorderLayout());
        mainContentPanel.setOpaque(false);
        rootPanel.add(mainContentPanel, BorderLayout.CENTER);

        startGame(10, 10, 15, GameMode.CLASSIC);

        addWindowDraggingLogic();
        setVisible(true);
    }

    private void createCustomTitleBar(JPanel root) {
        JPanel titleBar = new JPanel(new BorderLayout());
        titleBar.setOpaque(false);
        titleBar.setBorder(new EmptyBorder(15, 20, 5, 20));

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        leftPanel.setOpaque(false);

        JButton menuBtn = createMenuButton("МЕНЮ ≡");
        menuBtn.addActionListener(e -> showMainMenu(menuBtn));
        leftPanel.add(menuBtn);

        JLabel titleLabel = new JLabel("M I N E S W E E P E R");
        titleLabel.setFont(new Font("Serif", Font.BOLD, 20));
        titleLabel.setForeground(TEXT_MUTED);
        leftPanel.add(titleLabel);

        titleBar.add(leftPanel, BorderLayout.WEST);

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        controlPanel.setOpaque(false);

        JButton closeBtn = createWindowControlButton("✕");
        closeBtn.addActionListener(e -> System.exit(0));
        controlPanel.add(closeBtn);

        titleBar.add(controlPanel, BorderLayout.EAST);
        root.add(titleBar, BorderLayout.NORTH);
    }

    private JButton createMenuButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Serif", Font.BOLD, 14));
        btn.setForeground(TEXT_MUTED);
        btn.setBackground(new Color(20, 20, 20));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(40, 40, 40), 1),
                BorderFactory.createEmptyBorder(8, 15, 8, 15)
        ));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JButton createWindowControlButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 18));
        btn.setForeground(TEXT_MUTED);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setBorder(null);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { btn.setForeground(Color.WHITE); }
            @Override
            public void mouseExited(MouseEvent e) { btn.setForeground(TEXT_MUTED); }
        });
        return btn;
    }

    private void showMainMenu(Component invoker) {
        JPopupMenu mainMenu = new JPopupMenu();
        mainMenu.setBackground(new Color(15, 15, 15));
        mainMenu.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 60), 1));

        mainMenu.add(createPopupTitle("СЛОЖНОСТЬ"));
        mainMenu.add(createPopupItem("Малый (8x8)", e -> startGame(8, 8, 10, GameMode.CLASSIC)));
        mainMenu.add(createPopupItem("Средний (10x10)", e -> startGame(10, 10, 15, GameMode.CLASSIC)));
        mainMenu.add(createPopupItem("Великий (16x16)", e -> startGame(16, 16, 40, GameMode.CLASSIC)));
        mainMenu.addSeparator();

        mainMenu.add(createPopupTitle("РЕЖИМЫ"));
        mainMenu.add(createPopupItem("Классика (Обычный)", e -> startGame(10, 10, 15, GameMode.CLASSIC)));
        mainMenu.add(createPopupItem("Time Attack (На время)", e -> startGame(10, 10, 15, GameMode.TIME_ATTACK)));
        mainMenu.add(createPopupItem("Endless (Бесконечность)", e -> startEndlessMode()));
        mainMenu.addSeparator();

        mainMenu.add(createPopupItem("Правила ❓", e -> showRules()));
        mainMenu.add(createPopupItem("Выход ✕", e -> System.exit(0)));
        mainMenu.show(invoker, 0, invoker.getHeight() + 5);
    }

    private JLabel createPopupTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Serif", Font.BOLD, 14));
        label.setForeground(new Color(180, 180, 180));
        label.setBorder(new EmptyBorder(8, 15, 4, 15));
        return label;
    }

    private JMenuItem createPopupItem(String text, ActionListener action) {
        JMenuItem item = new JMenuItem(text);
        item.setFont(new Font("Serif", Font.PLAIN, 16));
        item.setForeground(TEXT_MUTED);
        item.setBackground(new Color(15, 15, 15));
        item.setBorder(new EmptyBorder(8, 15, 8, 15));
        if (action != null) item.addActionListener(action);
        return item;
    }

    public void startGame(int rows, int cols, int mines, GameMode mode) {
        if (currentGamePanel != null) {
            currentGamePanel.cleanup();
        }
        mainContentPanel.removeAll();
        currentGamePanel = new GamePanel(rows, cols, mines, mode, this);
        mainContentPanel.add(currentGamePanel, BorderLayout.CENTER);

        mainContentPanel.revalidate();
        mainContentPanel.repaint();
        pack();
        setLocationRelativeTo(null);
    }

    public void startEndlessMode() {
        endlessLevel = 1;
        endlessRows = 6;
        endlessCols = 6;
        endlessMines = 5;
        startGame(endlessRows, endlessCols, endlessMines, GameMode.ENDLESS);
    }

    public void nextEndlessLevel() {
        endlessLevel++;
        endlessRows += 1;
        endlessCols += 1;
        endlessMines += 3;
        if (endlessRows > 18) endlessRows = 18;
        if (endlessCols > 18) endlessCols = 18;
        startGame(endlessRows, endlessCols, endlessMines, GameMode.ENDLESS);
    }

    public int getEndlessLevel() { return endlessLevel; }

    private void showRules() {
        SwingUtilities.invokeLater(() -> {
            JDialog dialog = new JDialog(this, "", true);
            dialog.setUndecorated(true);
            dialog.setBackground(new Color(0, 0, 0, 0));

            JPanel panel = new JPanel(new BorderLayout()) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2d.setColor(new Color(15, 15, 15, 245));
                    g2d.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
                    g2d.setColor(new Color(80, 80, 80));
                    g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
                }
            };
            panel.setBorder(new EmptyBorder(35, 45, 35, 45));
            panel.setOpaque(false);

            JLabel title = new JLabel("КАК ВЫЖИТЬ", SwingConstants.CENTER);
            title.setFont(new Font("Serif", Font.BOLD, 26));
            title.setForeground(Color.WHITE);
            title.setBorder(new EmptyBorder(0, 0, 20, 0));

            String rulesText = "<html><div style='width: 450px; text-align: left; color: #b4b4b4; font-family: serif; font-size: 15px; line-height: 1.5;'>" +
                    "<b style='color: #ffffff;'>ЦЕЛЬ:</b> Открыть все безопасные клетки на поле, не задев ни одной мины (черепа).<br><br>" +
                    "<b style='color: #ffffff;'>ЛОГИКА ИГРЫ:</b><br>" +
                    "Кликнув на клетку, вы можете увидеть пустоту или цифру. " +
                    "Цифра показывает ровно то количество мин, которое скрыто в 8 соседних клетках вокруг неё (по вертикали, горизонтали и диагонали). " +
                    "Используя эти цифры, вы должны вычислить, где безопасно, а где таится смерть.<br><br>" +
                    "<b style='color: #ffffff;'>УПРАВЛЕНИЕ:</b><br>" +
                    "• <b>Левая кнопка мыши (ЛКМ)</b> — Открыть неизвестную клетку.<br>" +
                    "• <b>Правая кнопка мыши (ПКМ)</b> — Поставить флаг (⚑). Ставьте его туда, где, по вашим расчетам, находится мина. Флаг защитит клетку от случайного нажатия.<br>" +
                    "• <b>Аккорд (ЛКМ по открытой цифре)</b> — Ускорение игры. Если вокруг цифры уже расставлено правильное количество флагов, кликните по самой цифре, чтобы моментально открыть все остальные неразведанные клетки вокруг.<br><br>" +
                    "<div style='text-align: center;'><i style='color: #646464; font-size: 14px;'>Кликните в любом месте, чтобы вернуться во тьму</i></div>" +
                    "</div></html>";

            JLabel text = new JLabel(rulesText);

            panel.add(title, BorderLayout.NORTH);
            panel.add(text, BorderLayout.CENTER);

            dialog.setContentPane(panel);
            dialog.pack();
            dialog.setLocationRelativeTo(this);

            dialog.addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) { dialog.dispose(); }
            });

            dialog.setVisible(true);
        });
    }

    private void addWindowDraggingLogic() {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) { mouseX = e.getX(); mouseY = e.getY(); }
        });
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) { setLocation(e.getXOnScreen() - mouseX, e.getYOnScreen() - mouseY); }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Minesweeper::new);
    }
}

class GamePanel extends JPanel {
    private final int NUM_ROWS, NUM_COLS, NUM_MINES;
    private final Minesweeper.GameMode mode;
    private final CellButton[][] buttons;
    private int[][] minefield;
    private boolean firstClick = true, gameOver = false;
    private int cellsRevealed = 0, flagsPlaced = 0, timeValue = 0;

    private JLabel flagsLabel, timerLabel, modeLabel;
    private JButton restartButton;
    private Timer timer, transitionTimer;
    private Minesweeper parentFrame;

    public GamePanel(int rows, int cols, int mines, Minesweeper.GameMode mode, Minesweeper parent) {
        this.NUM_ROWS = rows; this.NUM_COLS = cols; this.NUM_MINES = mines;
        this.mode = mode; this.parentFrame = parent;
        this.buttons = new CellButton[NUM_ROWS][NUM_COLS];
        this.minefield = new int[NUM_ROWS][NUM_COLS];

        setLayout(new BorderLayout());
        setOpaque(false);

        createHUD();
        createGrid();
        setupTimer();
    }

    public void cleanup() {
        if (timer != null) {
            timer.stop();
            timer = null;
        }
        if (transitionTimer != null) {
            transitionTimer.stop();
            transitionTimer = null;
        }
    }

    private void createHUD() {
        JPanel hudPanel = new JPanel(new BorderLayout());
        hudPanel.setOpaque(false);
        hudPanel.setBorder(new EmptyBorder(15, 30, 15, 30));

        flagsLabel = new JLabel("⚑ " + NUM_MINES);
        flagsLabel.setFont(new Font("Consolas", Font.BOLD, 24));
        flagsLabel.setForeground(new Color(200, 200, 200));

        String modeText = mode == Minesweeper.GameMode.ENDLESS ? "УРОВЕНЬ " + parentFrame.getEndlessLevel() :
                (mode == Minesweeper.GameMode.TIME_ATTACK ? "TIME ATTACK" : "CLASSIC");

        modeLabel = new JLabel(modeText, SwingConstants.CENTER);
        modeLabel.setFont(new Font("Serif", Font.BOLD, 18));
        modeLabel.setForeground(new Color(150, 150, 150));

        restartButton = new JButton("⟳");
        restartButton.setFont(new Font("SansSerif", Font.BOLD, 32));
        restartButton.setFocusPainted(false);
        restartButton.setContentAreaFilled(false);
        restartButton.setForeground(Color.LIGHT_GRAY);
        restartButton.setBorder(null);
        restartButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        restartButton.addActionListener(e -> resetGame());

        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 0));
        centerPanel.setOpaque(false);
        centerPanel.add(modeLabel);
        centerPanel.add(restartButton);

        timeValue = (mode == Minesweeper.GameMode.TIME_ATTACK) ? NUM_MINES * 5 : 0;
        timerLabel = new JLabel("⧗ " + String.format("%03d", timeValue));
        timerLabel.setFont(new Font("Consolas", Font.BOLD, 24));
        timerLabel.setForeground(Color.LIGHT_GRAY);

        hudPanel.add(flagsLabel, BorderLayout.WEST);
        hudPanel.add(centerPanel, BorderLayout.CENTER);
        hudPanel.add(timerLabel, BorderLayout.EAST);

        add(hudPanel, BorderLayout.NORTH);
    }

    private void createGrid() {
        JPanel gridPanel = new JPanel(new GridLayout(NUM_ROWS, NUM_COLS, 2, 2));
        gridPanel.setOpaque(false);
        gridPanel.setBorder(new EmptyBorder(0, 25, 25, 25));

        for (int r = 0; r < NUM_ROWS; r++) {
            for (int c = 0; c < NUM_COLS; c++) {
                buttons[r][c] = new CellButton(r, c);
                buttons[r][c].addMouseListener(new MouseAdapter() {
                    @Override
                    public void mousePressed(MouseEvent e) {
                        if (gameOver) return;
                        CellButton button = (CellButton) e.getSource();
                        if (SwingUtilities.isLeftMouseButton(e)) handleLeftClick(button.getRow(), button.getCol());
                        else if (SwingUtilities.isRightMouseButton(e)) handleRightClick(button);
                    }
                });
                gridPanel.add(buttons[r][c]);
            }
        }
        add(gridPanel, BorderLayout.CENTER);
    }

    private void setupTimer() {
        timer = new Timer(1000, e -> {
            if (mode == Minesweeper.GameMode.TIME_ATTACK) {
                timeValue--;
                if (timeValue <= 0) {
                    timer.stop();
                    revealAllMines(-1, -1);
                    gameOver = true;
                    showAtmosphericDialog("ВРЕМЯ ИСТЕКЛО", "Цикл завершен.");
                }
            } else {
                timeValue++;
            }
            timerLabel.setText("⧗ " + String.format("%03d", Math.max(0, timeValue)));
        });
    }

    public void resetGame() {
        firstClick = true; gameOver = false; cellsRevealed = 0; flagsPlaced = 0;
        timeValue = (mode == Minesweeper.GameMode.TIME_ATTACK) ? NUM_MINES * 5 : 0;
        minefield = new int[NUM_ROWS][NUM_COLS];

        if (timer != null) timer.stop();
        if (transitionTimer != null) transitionTimer.stop();

        String mText = mode == Minesweeper.GameMode.ENDLESS ? "УРОВЕНЬ " + parentFrame.getEndlessLevel() :
                (mode == Minesweeper.GameMode.TIME_ATTACK ? "TIME ATTACK" : "CLASSIC");
        modeLabel.setText(mText);
        modeLabel.setForeground(new Color(150, 150, 150));

        timerLabel.setText("⧗ " + String.format("%03d", timeValue));
        flagsLabel.setText("⚑ " + NUM_MINES);

        for (int r = 0; r < NUM_ROWS; r++) {
            for (int c = 0; c < NUM_COLS; c++) buttons[r][c].reset();
        }
    }

    private void handleLeftClick(int r, int c) {
        if (buttons[r][c].isFlagged()) return;

        if (buttons[r][c].isRevealed() && minefield[r][c] > 0) {
            int flagsAround = 0;
            for (int i = -1; i <= 1; i++) {
                for (int j = -1; j <= 1; j++) {
                    int nr = r + i, nc = c + j;
                    if (nr >= 0 && nr < NUM_ROWS && nc >= 0 && nc < NUM_COLS && buttons[nr][nc].isFlagged()) {
                        flagsAround++;
                    }
                }
            }
            if (flagsAround == minefield[r][c]) {
                for (int i = -1; i <= 1; i++) {
                    for (int j = -1; j <= 1; j++) {
                        int nr = r + i, nc = c + j;
                        if (nr >= 0 && nr < NUM_ROWS && nc >= 0 && nc < NUM_COLS && !buttons[nr][nc].isRevealed() && !buttons[nr][nc].isFlagged()) {
                            handleLeftClick(nr, nc);
                        }
                    }
                }
            }
            return;
        }

        if (buttons[r][c].isRevealed()) return;

        if (firstClick) {
            placeMines(r, c);
            calculateAdjacentMines();
            if (timer != null) timer.start();
            firstClick = false;
        }

        if (minefield[r][c] == -1) {
            if (timer != null) timer.stop();
            revealAllMines(r, c);
            gameOver = true;
            showAtmosphericDialog("ПОРАЖЕНИЕ", "Шаг в пустоту.");
        } else {
            revealCell(r, c);
            checkWinCondition();
        }
    }

    private void handleRightClick(CellButton button) {
        if (button.isRevealed() || firstClick) return;
        if (button.isFlagged()) {
            button.setFlagged(false); flagsPlaced--;
        } else if (flagsPlaced < NUM_MINES) {
            button.setFlagged(true); flagsPlaced++;
        }
        flagsLabel.setText("⚑ " + (NUM_MINES - flagsPlaced));
    }

    private void placeMines(int initialRow, int initialCol) {
        Random random = new Random();
        int minesToPlace = NUM_MINES;
        while (minesToPlace > 0) {
            int r = random.nextInt(NUM_ROWS), c = random.nextInt(NUM_COLS);
            if (Math.abs(r - initialRow) <= 1 && Math.abs(c - initialCol) <= 1) continue;
            if (minefield[r][c] != -1) { minefield[r][c] = -1; minesToPlace--; }
        }
    }

    private void calculateAdjacentMines() {
        for (int r = 0; r < NUM_ROWS; r++) {
            for (int c = 0; c < NUM_COLS; c++) {
                if (minefield[r][c] == -1) continue;
                int adjacentMines = 0;
                for (int i = -1; i <= 1; i++) {
                    for (int j = -1; j <= 1; j++) {
                        if (i == 0 && j == 0) continue;
                        int newR = r + i, newC = c + j;
                        if (newR >= 0 && newR < NUM_ROWS && newC >= 0 && newC < NUM_COLS && minefield[newR][newC] == -1) adjacentMines++;
                    }
                }
                minefield[r][c] = adjacentMines;
            }
        }
    }

    private void revealCell(int r, int c) {
        if (r < 0 || r >= NUM_ROWS || c < 0 || c >= NUM_COLS || buttons[r][c].isRevealed() || buttons[r][c].isFlagged()) return;
        buttons[r][c].reveal(minefield[r][c]);
        cellsRevealed++;
        if (minefield[r][c] == 0) {
            for (int i = -1; i <= 1; i++) {
                for (int j = -1; j <= 1; j++) { if (i == 0 && j == 0) continue; revealCell(r + i, c + j); }
            }
        }
    }

    private void checkWinCondition() {
        if (cellsRevealed == (NUM_ROWS * NUM_COLS) - NUM_MINES) {
            if (timer != null) timer.stop();
            gameOver = true;

            if (mode == Minesweeper.GameMode.ENDLESS) {
                modeLabel.setForeground(Color.WHITE);
                modeLabel.setText("ПЕРЕХОД...");
                transitionTimer = new Timer(1500, e -> {
                    cleanup();
                    parentFrame.nextEndlessLevel();
                });
                transitionTimer.setRepeats(false);
                transitionTimer.start();
            } else {
                showAtmosphericDialog("ВЫЖИВАНИЕ", "Сектор зачищен.");
            }
        }
    }

    private void revealAllMines(int killerRow, int killerCol) {
        for (int r = 0; r < NUM_ROWS; r++) {
            for (int c = 0; c < NUM_COLS; c++) {
                if (minefield[r][c] == -1) buttons[r][c].revealBomb(r == killerRow && c == killerCol);
                else if (buttons[r][c].isFlagged()) { buttons[r][c].setText("✕"); buttons[r][c].setForeground(Color.WHITE); }
            }
        }
    }

    private void showAtmosphericDialog(String mainText, String subText) {
        SwingUtilities.invokeLater(() -> {
            JDialog dialog = new JDialog(parentFrame, "", true);
            dialog.setUndecorated(true);
            dialog.setBackground(new Color(0, 0, 0, 0));

            JPanel panel = new JPanel(new BorderLayout()) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2d.setColor(new Color(15, 15, 15, 240));
                    g2d.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
                    g2d.setColor(new Color(80, 80, 80));
                    g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
                }
            };
            panel.setBorder(new EmptyBorder(40, 60, 40, 60));
            panel.setOpaque(false);

            JLabel mainTitle = new JLabel(mainText, SwingConstants.CENTER);
            mainTitle.setFont(new Font("Serif", Font.BOLD, 36));
            mainTitle.setForeground(Color.WHITE);

            JLabel subTitle = new JLabel(subText, SwingConstants.CENTER);
            subTitle.setFont(new Font("Serif", Font.ITALIC, 16));
            subTitle.setForeground(new Color(120, 120, 120));
            subTitle.setBorder(new EmptyBorder(10, 0, 0, 0));

            panel.add(mainTitle, BorderLayout.CENTER);
            panel.add(subTitle, BorderLayout.SOUTH);

            dialog.setContentPane(panel);
            dialog.pack();
            dialog.setLocationRelativeTo(parentFrame);

            dialog.addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) { dialog.dispose(); }
            });

            dialog.setVisible(true);
        });
    }
}

class CellButton extends JButton {
    private final int row, col;
    private boolean revealed, flagged;

    private static final Color[] COLORS = {
            new Color(200, 200, 200), new Color(215, 215, 215), new Color(230, 230, 230),
            new Color(245, 245, 245), Color.WHITE, Color.WHITE, Color.WHITE, Color.WHITE
    };

    private static final Color BG_HIDDEN = new Color(35, 35, 35);
    private static final Color BG_REVEALED = new Color(15, 15, 15);
    private static final Color BORDER_COLOR = new Color(50, 50, 50);

    public CellButton(int row, int col) {
        this.row = row; this.col = col;
        setPreferredSize(new Dimension(42, 42));
        setFont(new Font("Consolas", Font.BOLD, 20));
        setFocusPainted(false);
        setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        reset();
    }

    public void reset() {
        this.revealed = false;
        this.flagged = false;
        setEnabled(true);
        setText("");
        setBackground(BG_HIDDEN);
        setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
    }

    public void reveal(int value) {
        this.revealed = true; setBackground(BG_REVEALED);
        setBorder(BorderFactory.createLineBorder(new Color(25, 25, 25), 1));
        if (value > 0) {
            setText(String.valueOf(value));
            setForeground(COLORS[value - 1]);
        } else setText("");
    }

    public void revealBomb(boolean isKiller) {
        this.revealed = true; setText("☠");
        if (isKiller) {
            setBackground(Color.WHITE);
            setForeground(Color.BLACK);
        } else {
            setBackground(BG_REVEALED);
            setForeground(new Color(100, 100, 100));
        }
    }

    public void setFlagged(boolean flagged) {
        if (revealed) return;
        this.flagged = flagged;
        if (flagged) {
            setText("⚑");
            setForeground(Color.WHITE);
        } else setText("");
    }

    public int getRow() { return row; }
    public int getCol() { return col; }
    public boolean isRevealed() { return revealed; }
    public boolean isFlagged() { return flagged; }
}