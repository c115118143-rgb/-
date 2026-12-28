import javax.swing.*;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class LuckyWheel extends JFrame {
    private List<Integer> items = new ArrayList<>();
    private WheelPanel wheelPanel;
    private JTextField startField, endField;
    private JButton spinButton, resetButton;
    private JLabel statusLabel;

    private double currentAngle = 0; // 目前轉盤角度（度）
    private double spinSpeed = 0;    // 旋轉速度
    private Timer timer;
    private Random random = new Random();
    private boolean isSpinning = false;

    public LuckyWheel() {
        setTitle("幸運抽籤轉盤 (不重複)");
        setSize(550, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // 視窗置中
        setLayout(new BorderLayout(10, 10));

        // 頂部控制區：設定範圍
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        topPanel.add(new JLabel("起始號碼:"));
        startField = new JTextField("1", 4);
        topPanel.add(startField);

        topPanel.add(new JLabel("結束號碼:"));
        endField = new JTextField("10", 4);
        topPanel.add(endField);

        resetButton = new JButton("設定 / 重置轉盤");
        topPanel.add(resetButton);
        add(topPanel, BorderLayout.NORTH);

        // 中間：轉盤畫布
        wheelPanel = new WheelPanel();
        add(wheelPanel, BorderLayout.CENTER);

        // 底部：抽籤按鈕與狀態列
        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 15, 20));

        spinButton = new JButton("開始抽籤！");
        spinButton.setFont(new Font("Microsoft JhengHei", Font.BOLD, 18));
        spinButton.setPreferredSize(new Dimension(200, 45));

        statusLabel = new JLabel("剩餘人數：10", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Microsoft JhengHei", Font.PLAIN, 14));

        bottomPanel.add(statusLabel, BorderLayout.NORTH);
        bottomPanel.add(spinButton, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // 初始化資料
        resetWheel();

        // 按鈕事件
        resetButton.addActionListener(e -> resetWheel());
        spinButton.addActionListener(e -> startSpin());

        // 動畫計時器 (每 16 毫秒更新一次，約 60 FPS)
        timer = new Timer(16, e -> updateSpin());
    }

    private void resetWheel() {
        if (isSpinning) return;
        try {
            int start = Integer.parseInt(startField.getText().trim());
            int end = Integer.parseInt(endField.getText().trim());
            if (start > end) {
                JOptionPane.showMessageDialog(this, "起始號碼不能大於結束號碼！");
                return;
            }
            if (end - start + 1 > 100) {
                JOptionPane.showMessageDialog(this, "範圍過大，建議控制在 100 以內以免文字重疊。");
                return;
            }
            items.clear();
            for (int i = start; i <= end; i++) {
                items.add(i);
            }
            currentAngle = 0;
            updateStatus();
            wheelPanel.repaint();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "請輸入有效的整數！");
        }
    }

    private void startSpin() {
        if (isSpinning) return;
        if (items.isEmpty()) {
            JOptionPane.showMessageDialog(this, "已經全部抽完囉！請點擊「重置轉盤」重新開始。");
            return;
        }
        isSpinning = true;
        spinButton.setEnabled(false);
        resetButton.setEnabled(false);

        // 隨機給予初始旋轉速度 (確保每次停下的位置都不同)
        spinSpeed = 20 + random.nextDouble() * 15;
        timer.start();
    }

    private void updateSpin() {
        currentAngle = (currentAngle + spinSpeed) % 360;
        spinSpeed *= 0.985; // 摩擦力減速效果

        wheelPanel.repaint();

        if (spinSpeed < 0.15) {
            timer.stop();
            isSpinning = false;
            spinButton.setEnabled(true);
            resetButton.setEnabled(true);
            finishSpin();
        }
    }

    private void finishSpin() {
        int n = items.size();
        if (n == 0) return;

        // 計算指針 (固定在正上方 90 度) 指向的區塊索引
        double sliceAngle = 360.0 / n;
        double pointerAngle = (90 - currentAngle) % 360;
        if (pointerAngle < 0) pointerAngle += 360;

        int winningIndex = (int) (pointerAngle / sliceAngle) % n;
        int winner = items.get(winningIndex);

        // 跳出中獎提示
        JOptionPane.showMessageDialog(this,
                "恭喜抽中號碼： " + winner + " 號！\n(點擊確定後將從轉盤移除)",
                "抽籤結果",
                JOptionPane.INFORMATION_MESSAGE);

        // 移除已抽中的號碼
        items.remove(winningIndex);
        updateStatus();
        wheelPanel.repaint();
    }

    private void updateStatus() {
        statusLabel.setText("目前剩餘： " + items.size() + " 個");
        spinButton.setEnabled(!items.isEmpty());
    }

    // 自訂畫布：繪製轉盤與指針
    private class WheelPanel extends JPanel {
        private final Color[] palette = {
            new Color(255, 107, 107), new Color(78, 205, 196),
            new Color(255, 230, 109), new Color(168, 230, 207),
            new Color(255, 179, 186), new Color(149, 225, 211),
            new Color(243, 129, 129), new Color(170, 150, 218)
        };

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            // 開啟反鋸齒讓邊緣平滑
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int size = Math.min(getWidth(), getHeight()) - 60;
            int x = (getWidth() - size) / 2;
            int y = (getHeight() - size) / 2 + 10;
            int cx = x + size / 2;
            int cy = y + size / 2;

            if (items.isEmpty()) {
                g2.setColor(Color.LIGHT_GRAY);
                g2.fillOval(x, y, size, size);
                g2.setColor(Color.DARK_GRAY);
                g2.setFont(new Font("Microsoft JhengHei", Font.BOLD, 24));
                String msg = "已全部抽完！";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(msg, cx - fm.stringWidth(msg) / 2, cy + 8);
                return;
            }

            int n = items.size();
            double sliceAngle = 360.0 / n;

            // 繪製每一個扇形與數字
            for (int i = 0; i < n; i++) {
                double startDeg = currentAngle + i * sliceAngle;
                g2.setColor(palette[i % palette.length]);
                g2.fillArc(x, y, size, size, (int) Math.round(startDeg), (int) Math.ceil(sliceAngle));

                // 繪製邊框線
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2));
                g2.drawArc(x, y, size, size, (int) Math.round(startDeg), (int) Math.ceil(sliceAngle));

                // 繪製扇形內的數字
                double midDeg = Math.toRadians(startDeg + sliceAngle / 2.0);
                int textRadius = (int) (size * 0.35);
                int tx = cx + (int) (textRadius * Math.cos(midDeg));
                int ty = cy - (int) (textRadius * Math.sin(midDeg));

                g2.setColor(new Color(40, 40, 40));
                int fontSize = n > 20 ? 12 : (n > 12 ? 16 : 20);
                g2.setFont(new Font("Arial", Font.BOLD, fontSize));
                String label = String.valueOf(items.get(i));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(label, tx - fm.stringWidth(label) / 2, ty + fm.getAscent() / 2 - 2);
            }

            // 繪製外框
            g2.setColor(new Color(50, 50, 50));
            g2.setStroke(new BasicStroke(4));
            g2.drawOval(x, y, size, size);

            // 繪製正上方指針 (倒三角形)
            int[] px = {cx - 12, cx + 12, cx};
            int[] py = {y - 18, y - 18, y + 12};
            g2.setColor(new Color(220, 53, 69));
            g2.fillPolygon(px, py, 3);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2));
            g2.drawPolygon(px, py, 3);
        }
    }

    public static void main(String[] args) {
        // 讓介面套用系統預設樣式，看起來更自然
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            new LuckyWheel().setVisible(true);
        });
    }
}