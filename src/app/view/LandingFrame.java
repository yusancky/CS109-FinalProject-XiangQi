package app.view;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * 启动着陆页。显示“中国象棋”标题与“快速开始”按钮；点击“快速开始”按钮后，关闭着陆页，进入对局。
 */
public final class LandingFrame extends JFrame {
    /**
     * 创建着陆页窗口。
     *
     * @param onStart 点击“快速开始”后的回调
     */
    public LandingFrame(Runnable onStart) {
        super("中国象棋");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 400);
        setResizable(false);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BoardPanel.BOARD_BACKGROUND);

        JLabel title = new JLabel("中国象棋", SwingConstants.CENTER);
        title.setFont(new Font("Serif", Font.BOLD, 48));
        root.add(title, BorderLayout.CENTER);

        JButton startButton = new JButton("快速开始");
        startButton.setFont(new Font("SansSerif", Font.PLAIN, 24));
        startButton.addActionListener((ActionEvent e) -> {
            dispose();
            onStart.run();
        });

        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.add(startButton);
        root.add(buttonPanel, BorderLayout.SOUTH);

        setContentPane(root);
    }
}
