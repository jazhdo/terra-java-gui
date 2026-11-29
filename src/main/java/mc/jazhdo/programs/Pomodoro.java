package mc.jazhdo.programs;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.OverlayLayout;
import javax.swing.Timer;

import mc.jazhdo.JProgressCircle;
import mc.jazhdo.JRoundPanel;
import mc.jazhdo.Main;
import mc.jazhdo.Program;

public class Pomodoro extends Program{
    private int shortBreakLength, longBreakLength;
    private enum Stage {
        WORK_1,
        BREAK_1,
        WORK_2,
        BREAK_2,
        WORK_3,
        BREAK_3,
        WORK_4,
        LONG_BREAK;

        public static Stage[] getList() {
            return new Stage[]{WORK_1, BREAK_1, WORK_2, BREAK_2, WORK_3, BREAK_3, WORK_4, LONG_BREAK};
        }

        public String getName() {
            return switch (this) {
                case WORK_1, WORK_2, WORK_3, WORK_4 -> "Work";
                case BREAK_1, BREAK_2, BREAK_3 -> "Break";
                case LONG_BREAK -> "Long Break";
            };
        }
    };

    public Pomodoro(String name) {
        super(name);

        // Settings
        shortBreakLength = Main.prefs.getInt("pomodoro.short", 5);
        longBreakLength = Main.prefs.getInt("pomodoro.long", 25);
        int fps = Main.prefs.getInt("pomodoro.fps", 60);

        Container contentPane = frame.getContentPane();
        contentPane.setLayout(new BorderLayout());
        contentPane.addMouseListener(new MouseAdapter() {
            @Override 
            public void mousePressed(MouseEvent e) {
                frame.getRootPane().requestFocusInWindow();
            }
        });

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        JLabel topTitle = new JLabel("Current Task");
        topTitle.setFont(topTitle.getFont().deriveFont(Font.BOLD, 35.0f));
        topTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        top.add(topTitle);
        JTextField topInput = new JTextField();
        topInput.setFont(topInput.getFont().deriveFont(26.0f));
        topInput.setAlignmentX(Component.CENTER_ALIGNMENT);
        topInput.setHorizontalAlignment(JTextField.CENTER);
        top.add(topInput);
        contentPane.add(top, BorderLayout.PAGE_START);

        JPanel center = new JPanel();
        center.setLayout(new OverlayLayout(center));
        JRoundPanel centerCenter = new JRoundPanel(500);
        centerCenter.setMaximumSize(new Dimension(500, 500));
        centerCenter.setLayout(new BoxLayout(centerCenter, BoxLayout.Y_AXIS));
        centerCenter.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerCenter.setAlignmentY(Component.CENTER_ALIGNMENT);
        JLabel centerStage = new JLabel("Work");
        centerStage.setFont(centerStage.getFont().deriveFont(Font.BOLD, 34.0f));
        centerStage.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel centerStatus = new JLabel("0/25m");
        centerStatus.setFont(centerStatus.getFont().deriveFont(28.0f));
        centerStatus.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerCenter.add(Box.createVerticalGlue());
        centerCenter.add(centerStage);
        centerCenter.add(centerStatus);
        centerCenter.add(Box.createVerticalGlue());
        center.add(centerCenter);
        JProgressCircle centerWheel = new JProgressCircle(Color.BLUE, Color.WHITE, 0.0);
        centerWheel.setMaximumSize(new Dimension(600, 600));
        centerWheel.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerWheel.setAlignmentY(Component.CENTER_ALIGNMENT);
        centerWheel.setBackground(Color.CYAN);
        centerWheel.setOpaque(false);
        center.add(centerWheel);
        contentPane.add(center, BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        buttons.setLayout(new BoxLayout(buttons, BoxLayout.X_AXIS));
        JButton pause = new JButton("Pause"), done = new JButton("Done"), cancel = new JButton("Cancel");
        buttons.add(Box.createHorizontalGlue());
        buttons.add(pause);
        buttons.add(done);
        buttons.add(cancel);
        buttons.add(Box.createHorizontalGlue());
        contentPane.add(buttons, BorderLayout.PAGE_END);

        frame.setVisible(true);

        new Timer(1000 / fps, new ActionListener() {
            private int stage = 0;
            private int minute = 0;

            @Override
            public void actionPerformed(ActionEvent e) {
                
            }
        }).start();
    }

    @Override
    protected Dimension getSize() {
        return new Dimension(1000, 1000);
    }

    @Override
    protected void wrapUp() {}
}
