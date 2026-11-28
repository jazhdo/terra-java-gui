package mc.jazhdo.programs;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import javax.swing.event.ChangeEvent;

import mc.jazhdo.JRoundPanel;
import mc.jazhdo.Main;
import mc.jazhdo.Program;

public class Todo extends Program {
    private ImageIcon uncheckedIcon, checkedIcon;
    private final JRootPane root;
    private final Container contentPane;
    private final JPanel main = new JPanel(), tasksContainer = new JPanel();
    private final JScrollPane tasksScroll = new JScrollPane(tasksContainer);

    public Todo(String name) {
        super(name);

        root = frame.getRootPane();
        contentPane = frame.getContentPane();

        try {
            uncheckedIcon = Main.getScaledIconResource("unchecked.png", 32, 32);
            checkedIcon = Main.getScaledIconResource("checked.png", 32, 32);
        } catch (IOException ex) {
            Main.logger.error("There was an error getting the checked and unchecked png resources.");
            JOptionPane.showMessageDialog(root, "Error: Getting the checkbox images failed.");
            throw new ExceptionInInitializerError(ex);
        }

        frame.setMinimumSize(new Dimension(360, 180));

        contentPane.setLayout(new BoxLayout(contentPane, BoxLayout.Y_AXIS));

        main.setLayout(new BorderLayout());
        main.setAlignmentX(Component.CENTER_ALIGNMENT);
        main.addMouseListener(new MouseAdapter() {
            @Override 
            public void mousePressed(MouseEvent e) {
                root.requestFocusInWindow();
            }
        });

        JPanel header = new JPanel();
        header.setLayout(new BorderLayout());
        header.setOpaque(true);
        header.setBackground(Color.CYAN);
        header.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));

        JLabel title = new JLabel(name);
        title.setFont(title.getFont().deriveFont(60f));
        header.add(title, BorderLayout.LINE_START);

        ImageIcon settingsIcon;
        try {
            settingsIcon = new ImageIcon(Main.getResource("settings_icon.png"));
        } catch (IOException ex) {
            Main.logger.error("There was an error getting the settings logo. Error: {}", ex.getMessage());
            JOptionPane.showMessageDialog(root, "Error: Getting the settings logo failed.");
            System.exit(500);
            return;
        }
        JButton settingsButton = new JButton(settingsIcon);
        settingsButton.addActionListener((ActionEvent e) -> {
            JDialog settings = new JDialog(frame);
            
        });
        header.add(settingsButton, BorderLayout.LINE_END);

        tasksContainer.setLayout(new BoxLayout(tasksContainer, BoxLayout.Y_AXIS));
        tasksContainer.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        tasksContainer.setBackground(Color.getHSBColor(0.0f, 0.0f, 0.80f));

        tasksScroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        tasksScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        tasksScroll.getVerticalScrollBar().setUnitIncrement(16);
        tasksScroll.setBorder(BorderFactory.createEmptyBorder());

        main.add(header, BorderLayout.PAGE_START);
        main.add(tasksScroll, BorderLayout.CENTER);
        contentPane.add(main);

        frame.setVisible(true);

        Main.db.run(conn -> {
            // Init tables
            try (Statement s = conn.createStatement()) {
                s.executeUpdate("CREATE TABLE IF NOT EXISTS tasks (color INTEGER NOT NULL, content TEXT NOT NULL, done INTEGER NOT NULL DEFAULT 0, timestamp INTEGER NOT NULL DEFAULT (CAST(unixepoch('subsec') * 1000 AS INTEGER))) STRICT");
            } catch (SQLException ex) {
                Main.logger.error("There was an error creating the tasks table. Error: {}", ex.getMessage());
                return;
            }

            try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM tasks")) {
                ResultSet results = ps.executeQuery();
                while (results.next()) {
                    int color = results.getInt("color");
                    String content = results.getString("content");
                    boolean done = results.getInt("done") == 1;
                    SwingUtilities.invokeLater(() -> createTask(color, content, done));
                }
                SwingUtilities.invokeLater(() -> {
                    tasksContainer.revalidate();
                    tasksContainer.repaint();
                });
            } catch (SQLException ex) {
                Main.logger.info("There was an error getting tasks from the tasks table. Error: {}", ex.getMessage());
                JOptionPane.showMessageDialog(root, "Error: Failed to get tasks.");
            }
        });
    }

    @Override
    public Dimension getSize() {
        return new Dimension(800, 800);
    }

    @Override 
    public void wrapUp() {
    }

    private void createTask(int bgColor, String content, boolean checked) {
        JRoundPanel bg = new JRoundPanel(60);
        bg.setLayout(new BoxLayout(bg, BoxLayout.X_AXIS));
        bg.setBackground(Color.getHSBColor(bgColor / 100.0f, 0.65f, 0.94f));
        bg.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        bg.setPreferredSize(new Dimension(tasksScroll.getWidth() - 40, 60));
        frame.addComponentListener(new ComponentAdapter() {
            @Override 
            public void componentResized(ComponentEvent e) {
                bg.setPreferredSize(new Dimension(tasksScroll.getWidth() - 40, 60));
            }
        });
        bg.setMinimumSize(new Dimension(0, 60));
        bg.setFocusable(true);
        bg.setOpaque(false);
        bg.setBorder(BorderFactory.createLineBorder(Main.TRANSPARENT, 2, true));
        bg.addFocusListener(new FocusAdapter() {
            @Override 
            public void focusGained(FocusEvent e) {
                bg.setBorder(BorderFactory.createLineBorder(Color.BLUE, 2, true));
                bg.setOpaque(false);
            }

            @Override 
            public void focusLost(FocusEvent e) {
                bg.setBorder(BorderFactory.createLineBorder(Main.TRANSPARENT, 2, true));
            }
        });
        InputMap focusedInputs = bg.getInputMap(JComponent.WHEN_FOCUSED);
        focusedInputs.put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "trigger");
        focusedInputs.put(KeyStroke.getKeyStroke(KeyEvent.VK_F10, InputEvent.SHIFT_DOWN_MASK), "other_trigger");

        ActionMap actionMap = bg.getActionMap();
        actionMap.put("trigger", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                bg.dispatchEvent(new MouseEvent(bg, MouseEvent.MOUSE_PRESSED, System.currentTimeMillis(), 0, 0, 0, 1, false, MouseEvent.BUTTON1));
            }
        });
        actionMap.put("other_trigger", new AbstractAction() {
            @Override 
            public void actionPerformed(ActionEvent e) {
                bg.dispatchEvent(new MouseEvent(bg, MouseEvent.MOUSE_PRESSED, System.currentTimeMillis(), 0, 0, 0, 1, false, MouseEvent.BUTTON3));
            }
        });

        JLabel check = new JLabel(uncheckedIcon);
        check.setSize(50, 50);
        check.setVisible(true);
        check.setBorder(BorderFactory.createEmptyBorder(0, 13, 0, 10));

        JLabel contents = new JLabel(content);
        contents.setFont(contents.getFont().deriveFont(Font.PLAIN, 30f));
        contents.setVisible(true);

        bg.addMouseListener(new MouseAdapter() {
            boolean checkState = checked;
            boolean optionsOpened = false;
            boolean editOpen = false;
            boolean colorMenuOpen = false;
            String taskContent = content;
            int taskColor = bgColor;
            
            @Override
            public void mousePressed(MouseEvent e) {
                // Button order: Left, Scroll Wheel, Right
                if (e.getButton() == MouseEvent.BUTTON1) {
                    // bg.requestFocusInWindow();
                    checkState = !checkState;
                    check.setIcon(checkState ? checkedIcon : uncheckedIcon);
                    check.setOpaque(false);
                } else if (e.getButton() == MouseEvent.BUTTON3) {
                    if (optionsOpened) {
                        JOptionPane.showMessageDialog(bg, "You can only have one instance of the options menu open.");
                        return;
                    }
                    optionsOpened = true;

                    JDialog options = new JDialog(frame);
                    options.setLayout(new BorderLayout());
                    options.setTitle("Options");
                    options.setSize(180, 110);
                    options.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
                    options.setResizable(false);
                    Runnable closeOptions = () -> {
                        optionsOpened = false;
                        options.dispose();
                    };
                    Main.addCtrlOrCmdKeyPlusWCloseKey(options, options.getRootPane(), () -> closeOptions.run());
                    options.addWindowListener(new WindowAdapter() {
                        @Override 
                        public void windowClosing(WindowEvent e) {
                            closeOptions.run();
                        }
                    });
                    options.setLocation(Main.getCenterWithOffsets(180, 110));

                    JButton edit = new JButton("Edit Task"), color = new JButton("Change Color"), delete = new JButton("Delete Task");
                    edit.addActionListener((ActionEvent e1) -> {
                        if (editOpen) {
                            JOptionPane.showMessageDialog(edit, "You can only have one instance of the edit menu open.");
                            return;
                        }
                        editOpen = true;

                        JDialog newContent = new JDialog();
                        newContent.setTitle("Edit Task");
                        newContent.setLayout(new BorderLayout());
                        newContent.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
                        newContent.setResizable(false);
                        newContent.setSize(180, 110);
                        newContent.setLocation(Main.getCenterWithOffsets(180, 110));
                        Runnable close = () -> {
                            editOpen = false;
                            newContent.dispose();
                        };
                        Main.addCtrlOrCmdKeyPlusWCloseKey(newContent, newContent.getRootPane(), () -> close.run());
                        newContent.addWindowListener(new WindowAdapter() {
                            @Override
                            public void windowClosing(WindowEvent e) {
                                close.run();
                            }
                        });

                        JTextField input = new JTextField(taskContent);
                        newContent.addWindowListener(new WindowAdapter() {
                            @Override
                            public void windowClosing(WindowEvent e) {
                                close.run();
                            }
                        });

                        JButton ok = new JButton("Save");
                        ok.addActionListener((ActionEvent e2) -> {
                            taskContent = input.getText();
                            contents.setText(taskContent);
                            close.run();
                        });

                        newContent.add(input, BorderLayout.CENTER);
                        newContent.add(ok, BorderLayout.PAGE_END);
                        newContent.setVisible(true);
                    });
                    color.addActionListener((ActionEvent e1) -> {
                        if (colorMenuOpen) {
                            JOptionPane.showMessageDialog(color, "You can only have one instance of the color menu open.");
                            return;
                        }
                        colorMenuOpen = true;
                        
                        JDialog colorMenu = new JDialog(frame);
                        colorMenu.setLayout(new BorderLayout());
                        colorMenu.setTitle("Change Color");
                        colorMenu.setSize(250, 350);
                        colorMenu.setResizable(false);
                        colorMenu.setLocation(Main.getCenterWithOffsets(250, 350));
                        colorMenu.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
                        Runnable close = () -> {
                            colorMenuOpen = false;
                            colorMenu.dispose();
                        };
                        Main.addCtrlOrCmdKeyPlusWCloseKey(colorMenu, colorMenu.getRootPane(), () -> close.run());
                        colorMenu.addWindowListener(new WindowAdapter() {
                            @Override
                            public void windowClosing(WindowEvent e) {
                                close.run();
                            }
                        });

                        JRoundPanel preview = new JRoundPanel(300);
                        preview.setBackground(Color.getHSBColor(taskColor / 100.0f, 0.65f, 0.94f));
                        preview.setPreferredSize(new Dimension(250, 250));
                        colorMenu.add(preview, BorderLayout.PAGE_START);

                        JLabel label = new JLabel("Hue");
                        label.setFont(label.getFont().deriveFont(Font.BOLD, 28.0f));
                        label.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 0));
                        colorMenu.add(label, BorderLayout.LINE_START);

                        JSlider slider = new JSlider(JSlider.HORIZONTAL);
                        slider.setValue(taskColor);
                        slider.addChangeListener((ChangeEvent e2) -> {
                            preview.setBackground(Color.getHSBColor(slider.getValue() / 100.0f, 0.65f, 0.94f));
                            preview.setOpaque(false);
                        });
                        colorMenu.add(slider, BorderLayout.LINE_END);

                        JButton save = new JButton("Save");
                        save.setFont(save.getFont().deriveFont(Font.BOLD, 24.0f));
                        save.addActionListener((ActionEvent e2) -> {
                            taskColor = slider.getValue();
                            bg.setBackground(Color.getHSBColor(taskColor / 100.0f, 0.65f, 0.94f));
                            close.run();
                        });
                        colorMenu.add(save, BorderLayout.PAGE_END);

                        colorMenu.setVisible(true);
                    });
                    delete.addActionListener((ActionEvent e1) -> {
                        if (JOptionPane.showConfirmDialog(delete, "Are you sure you want to delete?", "Select an Option", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == 0) {
                            tasksContainer.remove(bg);
                            options.dispose();
                            frame.revalidate();
                            frame.repaint();
                        }
                    });

                    options.add(edit, BorderLayout.PAGE_START);
                    options.add(color, BorderLayout.CENTER);
                    options.add(delete, BorderLayout.PAGE_END);

                    options.setVisible(true);
                }
            }
        });

        bg.add(check);
        bg.add(contents);
        tasksContainer.add(bg);
    }

    // private String point2String(Point input) {
    //     return "(x: " + Double.toString(input.getX()) + ", y: " + Double.toString(input.getY()) + ")";
    // }
}
