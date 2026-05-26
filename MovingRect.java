import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MovingRect extends JPanel implements ActionListener {
    // 方块初始位置和速度
    private Rectangle rect = new Rectangle(0, 100, 30, 30);
    private int xSpeed = 2;
    // 创建定时器：每 10 毫秒触发一次
    private Timer timer = new Timer(10, this);

    public MovingRect() {
        setPreferredSize(new Dimension(400, 200));
        timer.start(); // 启动动画
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(Color.RED);
        g.fillRect(rect.x, rect.y, rect.width, rect.height);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        // 移动方块
        rect.translate(xSpeed, 0);

        // 简单的边界反弹逻辑
        if (rect.x < 0 || rect.x + rect.width > getWidth()) {
            xSpeed = -xSpeed; // 反向
        }

        repaint(); // 请求重绘，调用 paintComponent
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Swing Timer 动画");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(new MovingRect());
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}