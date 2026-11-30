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

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.OverlayLayout;
import javax.swing.Timer;

import mc.jazhdo.JProgressCircle;
import mc.jazhdo.JRoundPanel;
import mc.jazhdo.Main;
import mc.jazhdo.Program;

public class Pomodoro extends Program{
    private final int shortBreakLength, longBreakLength;

    public Pomodoro(String name) {
        super(name);

        // Settings
        shortBreakLength = Main.prefs.getInt("pomodoro.short", 5);
        longBreakLength = Main.prefs.getInt("pomodoro.long", 25);
        int fps = Main.prefs.getInt("pomodoro.fps", 100);

        frame.setResizable(false);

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
        top.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel topTitle = new JLabel("Current Task");
        topTitle.setFont(topTitle.getFont().deriveFont(Font.BOLD, 34.0f));
        topTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        top.add(topTitle);
        JTextField topInput = new JTextField();
        topInput.setFont(topInput.getFont().deriveFont(28.0f));
        topInput.setAlignmentX(Component.CENTER_ALIGNMENT);
        topInput.setHorizontalAlignment(JTextField.CENTER);
        top.add(topInput);
        contentPane.add(top, BorderLayout.PAGE_START);

        JPanel center = new JPanel();
        center.setLayout(new OverlayLayout(center));
        JRoundPanel centerCenter = new JRoundPanel(400);
        Dimension centerCenterSize = new Dimension(400, 400);
        centerCenter.setMinimumSize(centerCenterSize);
        centerCenter.setPreferredSize(centerCenterSize);
        centerCenter.setMaximumSize(centerCenterSize);
        centerCenter.setLayout(new BoxLayout(centerCenter, BoxLayout.Y_AXIS));
        centerCenter.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerCenter.setAlignmentY(Component.CENTER_ALIGNMENT);
        JLabel centerStage = new JLabel("Work");
        centerStage.setFont(centerStage.getFont().deriveFont(Font.BOLD, 34.0f));
        centerStage.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel centerStatus = new JLabel("0:00/25:00");
        centerStatus.setFont(centerStatus.getFont().deriveFont(28.0f));
        centerStatus.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerCenter.add(Box.createVerticalGlue());
        centerCenter.add(centerStage);
        centerCenter.add(centerStatus);
        centerCenter.add(Box.createVerticalGlue());
        center.add(centerCenter);
        JProgressCircle centerWheel = new JProgressCircle(Color.BLUE, Color.WHITE, 0.0);
        Dimension centerWheelSize = new Dimension(500, 500);
        centerWheel.setMinimumSize(centerWheelSize);
        centerWheel.setPreferredSize(centerWheelSize);
        centerWheel.setMaximumSize(centerWheelSize);
        centerWheel.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerWheel.setAlignmentY(Component.CENTER_ALIGNMENT);
        centerWheel.setBackground(Color.CYAN);
        centerWheel.setOpaque(false);
        center.add(centerWheel);
        contentPane.add(center, BorderLayout.CENTER);

        LoopListener loopListener = new LoopListener(centerStage, centerStatus, centerWheel, centerWheel, fps);
        Timer loop = new Timer(1000 / fps, loopListener);

        JPanel buttons = new JPanel();
        buttons.setLayout(new BoxLayout(buttons, BoxLayout.X_AXIS));
        JButton pause = new JButton("Pause"), reset = new JButton("Reset");
        pause.addActionListener((ActionEvent e) -> {
            if (loop.isRunning()) {
                loop.stop();
                pause.setText("Unpause");
                centerStage.setText(centerStage.getText() + " (Paused)");
            } else {
                centerStage.setText(centerStage.getText().substring(0, centerStage.getText().length() - 9));
                loop.start();
                pause.setText("Pause");
            }
        });
        pause.setPreferredSize(new Dimension(100, 50));
        reset.addActionListener((ActionEvent e) -> {
            loop.stop();
            loopListener.reset();
            loop.restart();
        });
        reset.setPreferredSize(new Dimension(100, 50));
        buttons.add(Box.createHorizontalGlue());
        buttons.add(pause);
        buttons.add(reset);
        buttons.add(Box.createHorizontalGlue());
        contentPane.add(buttons, BorderLayout.PAGE_END);

        frame.setVisible(true);

        loop.start();
    }

    private class LoopListener implements ActionListener {
        private final JLabel centerStage, centerStatus;
        private final JProgressCircle centerWheel;
        private final JPanel center;
        private final int fps;
        private int stage = 0;
        private int minute = 0, second = 0;
        private int tick = 1;

        public LoopListener(JLabel centerStage, JLabel centerStatus, JProgressCircle centerWheel, JPanel center, int fps) {
            this.centerStage = centerStage;
            this.centerStatus = centerStatus;
            this.centerWheel = centerWheel;
            this.center = center;
            this.fps = fps;
        }

        private String getTitle(int stageFor) {
            return stageFor % 2 == 0 ? "Work" : (stageFor == 7 ? "Long Break" : "Break");
        }
        private int getStageLength(int stageFor) {
            return stageFor % 2 == 0 ? 25 : (stageFor == 7 ? longBreakLength : shortBreakLength);
        }
        private String pad(String i) {
            return i.length() < 2 ? "0" + i : i;
        }

        public void reset() {
            this.stage = 0;
            this.minute = 0;
            this.second = 0;
            centerStage.setText("Work");
            centerStatus.setText("0:00/25:00");
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            int currentStageLength = getStageLength(stage);

            if (tick == 0) {
                second++;
                if (second == 60) {
                    second = 0;
                    minute++;
                    if (minute == currentStageLength) {
                        stage++;
                        if (stage == 8) {
                            stage = 0;
                            JOptionPane.showMessageDialog(center, "Restarting pomodoro cycle. Entering Work Stage.");
                        } else JOptionPane.showMessageDialog(center, "Entering " + getTitle(stage) + " stage.");
                        currentStageLength = getStageLength(stage);
                        minute = 0;
                        centerStage.setText(getTitle(stage));
                        centerStatus.setText("0:00/" + Integer.toString(currentStageLength) + ":00");
                        centerWheel.setCurrent(0.0);
                    } else {
                        centerStatus.setText(Integer.toString(minute) + ":00/" + Integer.toString(currentStageLength) + ":00");
                    }
                } else {
                    centerStatus.setText(Integer.toString(minute) + ":" + pad(Integer.toString(second)) + "/" + Integer.toString(currentStageLength) + ":00");
                }
            }
            centerWheel.setCurrent(((double) minute + (((double) second + ((double) tick / (double) fps)) / 60.0)) / (double) currentStageLength);

            // Increment tick
            tick++;
            if (tick == fps) tick = 0;
        }
    }

    @Override
    protected Dimension getSize() {
        return new Dimension(530, 693);
    }

    @Override
    protected void wrapUp() {}
}
