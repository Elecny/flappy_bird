import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class FlappyBird extends JPanel implements ActionListener, KeyListener {
    // 游戏窗口尺寸
    private final int BOARD_WIDTH = 400;
    private final int BOARD_HEIGHT = 600;
    
    // 小鸟属性
    private int birdX = BOARD_WIDTH / 4;
    private int birdY = BOARD_HEIGHT / 2;
    private int birdWidth = 34;
    private int birdHeight = 24;
    private int velocity = 0;
    private final int GRAVITY = 1;
    private final int JUMP_STRENGTH = -12;
    
    // 管道属性
    private ArrayList<Rectangle> pipes;
    private int pipeWidth = 64;
    private int pipeGap = 150;
    private int pipeSpeed = 4;
    private Random random;
    
    // 游戏状态
    private Timer gameLoop;
    private Timer pipeTimer;
    private boolean gameOver = false;
    private int score = 0;
    private boolean gameStarted = false;
    
    // 游戏常量
    private final int GROUND_HEIGHT = 100;
    
    public FlappyBird() {
        // 设置面板
        setPreferredSize(new Dimension(BOARD_WIDTH, BOARD_HEIGHT));
        setBackground(Color.CYAN);
        setFocusable(true);
        addKeyListener(this);
        
        // 初始化管道列表
        pipes = new ArrayList<>();
        random = new Random();
        
        // 游戏主循环 (60 FPS)
        gameLoop = new Timer(1000/60, this);
        gameLoop.start();
        
        // 管道生成器
        pipeTimer = new Timer(1500, e -> placePipes());
        pipeTimer.start();
    }
    
    public void placePipes() {
        if (gameOver) return;
        
        // 随机管道高度
        int pipeHeight = random.nextInt(BOARD_HEIGHT - GROUND_HEIGHT - pipeGap - 100) + 50;
        
        // 上方管道
        Rectangle topPipe = new Rectangle(
            BOARD_WIDTH,
            0,
            pipeWidth,
            pipeHeight
        );
        pipes.add(topPipe);
        
        // 下方管道
        Rectangle bottomPipe = new Rectangle(
            BOARD_WIDTH,
            pipeHeight + pipeGap,
            pipeWidth,
            BOARD_HEIGHT - pipeHeight - pipeGap - GROUND_HEIGHT
        );
        pipes.add(bottomPipe);
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (!gameStarted || gameOver) return;
        
        // 更新小鸟位置
        velocity += GRAVITY;
        birdY += velocity;
        
        // 移动管道
        for (int i = pipes.size() - 1; i >= 0; i--) {
            Rectangle pipe = pipes.get(i);
            pipe.x -= pipeSpeed;
            
            // 移除屏幕外的管道
            if (pipe.x + pipe.width < 0) {
                pipes.remove(i);
                // 计分（每移除一对管道加一分）
                if (i % 2 == 0) {
                    score++;
                }
            }
        }
        
        // 碰撞检测
        checkCollision();
        
        // 检查是否触地或飞出屏幕
        if (birdY > BOARD_HEIGHT - GROUND_HEIGHT - birdHeight || birdY < 0) {
            endGame();
        }
        
        repaint();
    }
    
    private void checkCollision() {
        Rectangle birdRect = new Rectangle(birdX, birdY, birdWidth, birdHeight);
        
        for (Rectangle pipe : pipes) {
            if (birdRect.intersects(pipe)) {
                endGame();
                return;
            }
        }
    }
    
    private void endGame() {
        gameOver = true;
        gameLoop.stop();
        pipeTimer.stop();
    }
    
    private void resetGame() {
        birdY = BOARD_HEIGHT / 2;
        velocity = 0;
        pipes.clear();
        score = 0;
        gameOver = false;
        gameStarted = true;
        gameLoop.start();
        pipeTimer.start();
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }
    
    public void draw(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // 绘制天空渐变背景
        GradientPaint skyGradient = new GradientPaint(0, 0, new Color(78, 192, 202), 
                                                     0, BOARD_HEIGHT, new Color(78, 192, 202));
        g2d.setPaint(skyGradient);
        g2d.fillRect(0, 0, BOARD_WIDTH, BOARD_HEIGHT);
        
        // 绘制云朵（装饰）
        g.setColor(new Color(255, 255, 255, 150));
        g.fillOval(50, 50, 60, 30);
        g.fillOval(70, 40, 50, 30);
        g.fillOval(90, 50, 60, 30);
        
        g.fillOval(250, 100, 60, 30);
        g.fillOval(270, 90, 50, 30);
        g.fillOval(290, 100, 60, 30);
        
        // 绘制管道
        for (Rectangle pipe : pipes) {
            // 管道主体
            g.setColor(new Color(0, 150, 0));
            g.fillRect(pipe.x, pipe.y, pipe.width, pipe.height);
            
            // 管道边缘
            g.setColor(new Color(0, 120, 0));
            g.fillRect(pipe.x, pipe.y, 5, pipe.height);
            g.fillRect(pipe.x + pipe.width - 5, pipe.y, 5, pipe.height);
            
            // 管道顶部/底部装饰
            g.setColor(new Color(0, 180, 0));
            if (pipe.y == 0) {
                // 上方管道的底部
                g.fillRect(pipe.x - 5, pipe.y + pipe.height - 20, pipe.width + 10, 20);
            } else {
                // 下方管道的顶部
                g.fillRect(pipe.x - 5, pipe.y, pipe.width + 10, 20);
            }
        }
        
        // 绘制地面
        g.setColor(new Color(222, 216, 149));
        g.fillRect(0, BOARD_HEIGHT - GROUND_HEIGHT, BOARD_WIDTH, GROUND_HEIGHT);
        g.setColor(new Color(217, 210, 140));
        g.fillRect(0, BOARD_HEIGHT - GROUND_HEIGHT, BOARD_WIDTH, 5);
        
        // 绘制草
        g.setColor(new Color(100, 180, 70));
        for (int i = 0; i < BOARD_WIDTH; i += 20) {
            g.fillRect(i, BOARD_HEIGHT - GROUND_HEIGHT, 2, 10);
        }
        
        // 绘制小鸟
        drawBird(g);
        
        // 绘制分数
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 48));
        FontMetrics fm = g.getFontMetrics();
        String scoreText = String.valueOf(score);
        int textWidth = fm.stringWidth(scoreText);
        g.drawString(scoreText, BOARD_WIDTH/2 - textWidth/2, 70);
        
        // 游戏开始提示
        if (!gameStarted && !gameOver) {
            g.setColor(new Color(0, 0, 0, 150));
            g.setFont(new Font("Arial", Font.BOLD, 24));
            String startText = "Press SPACE to Start";
            fm = g.getFontMetrics();
            textWidth = fm.stringWidth(startText);
            g.drawString(startText, BOARD_WIDTH/2 - textWidth/2, BOARD_HEIGHT/2 - 50);
        }
        
        // 游戏结束画面
        if (gameOver) {
            // 半透明遮罩
            g.setColor(new Color(0, 0, 0, 100));
            g.fillRect(0, 0, BOARD_WIDTH, BOARD_HEIGHT);
            
            // 游戏结束文字
            g.setColor(Color.RED);
            g.setFont(new Font("Arial", Font.BOLD, 48));
            String gameOverText = "GAME OVER";
            fm = g.getFontMetrics();
            textWidth = fm.stringWidth(gameOverText);
            g.drawString(gameOverText, BOARD_WIDTH/2 - textWidth/2, BOARD_HEIGHT/2 - 30);
            
            // 最终分数
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 24));
            String finalScore = "Score: " + score;
            fm = g.getFontMetrics();
            textWidth = fm.stringWidth(finalScore);
            g.drawString(finalScore, BOARD_WIDTH/2 - textWidth/2, BOARD_HEIGHT/2 + 20);
            
            // 重新开始提示
            g.setFont(new Font("Arial", Font.PLAIN, 20));
            String restartText = "Press SPACE to Restart";
            fm = g.getFontMetrics();
            textWidth = fm.stringWidth(restartText);
            g.drawString(restartText, BOARD_WIDTH/2 - textWidth/2, BOARD_HEIGHT/2 + 60);
        }
    }
    
    private void drawBird(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        
        // 小鸟身体
        g.setColor(Color.YELLOW);
        g.fillOval(birdX, birdY, birdWidth, birdHeight);
        
        // 小鸟翅膀
        g.setColor(Color.ORANGE);
        if (velocity < 0) {
            // 上升时翅膀向上
            g.fillArc(birdX + 5, birdY + 5, 15, 10, 0, 180);
        } else {
            // 下降时翅膀向下
            g.fillArc(birdX + 5, birdY + 10, 15, 10, 180, 180);
        }
        
        // 小鸟眼睛
        g.setColor(Color.WHITE);
        g.fillOval(birdX + 20, birdY + 5, 12, 12);
        g.setColor(Color.BLACK);
        g.fillOval(birdX + 24, birdY + 7, 6, 6);
        
        // 小鸟嘴巴
        g.setColor(Color.ORANGE.darker());
        int[] beakX = {birdX + birdWidth, birdX + birdWidth + 10, birdX + birdWidth};
        int[] beakY = {birdY + 8, birdY + 12, birdY + 16};
        g.fillPolygon(beakX, beakY, 3);
        
        // 小鸟尾巴
        g.setColor(Color.ORANGE);
        int[] tailX = {birdX - 5, birdX - 10, birdX - 5};
        int[] tailY = {birdY + 5, birdY + 8, birdY + 15};
        g.fillPolygon(tailX, tailY, 3);
    }
    
    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_SPACE) {
            if (gameOver) {
                resetGame();
            } else if (!gameStarted) {
                gameStarted = true;
                velocity = JUMP_STRENGTH;
            } else {
                velocity = JUMP_STRENGTH;
            }
        }
    }
    
    @Override
    public void keyTyped(KeyEvent e) {}
    
    @Override
    public void keyReleased(KeyEvent e) {}
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Flappy Bird");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);
            
            FlappyBird game = new FlappyBird();
            frame.add(game);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}