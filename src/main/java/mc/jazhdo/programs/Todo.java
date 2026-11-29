package mc.jazhdo.programs;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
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
import javax.swing.OverlayLayout;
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

        contentPane.setLayout(new OverlayLayout(contentPane));

        JPanel addContainer = new JPanel(new GridBagLayout());
        addContainer.setOpaque(false);

        JRoundPanel add = new JRoundPanel(70);
        add.setPreferredSize(new Dimension(70, 70));
        add.setBackground(Color.RED);
        add.setLayout(new GridBagLayout());
        add.addMouseListener(new MouseAdapter() {
            private boolean newTaskOpen = false;

            @Override 
            public void mousePressed(MouseEvent e) {
                if (e.getButton() == MouseEvent.BUTTON3) JOptionPane.showMessageDialog(add, "Left click the add button to add a task.");
                else if (newTaskOpen) JOptionPane.showMessageDialog(add, "You can only have one instance of the task add popup open.");
                else if (e.getButton() != MouseEvent.BUTTON1) return;
                newTaskOpen = true;

                JDialog newTask = new JDialog(frame);
                newTask.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
                Runnable close = () -> {
                    newTaskOpen = false;
                    newTask.dispose();
                };
                newTask.addWindowListener(new WindowAdapter() {
                    @Override 
                    public void windowClosing(WindowEvent e) {
                        close.run();
                    }
                });
                Main.addCtrlOrCmdKeyPlusWCloseKey(newTask, newTask.getRootPane(), close);
                newTask.setLayout(new BoxLayout(newTask.getContentPane(), BoxLayout.Y_AXIS));
                newTask.setSize(250, 177);
                newTask.setTitle("Add a New Task");
                newTask.setResizable(false);
                newTask.setLocation(Main.getCenterWithOffsets(250, 177));

                JPanel colorChooser = new JPanel(new BorderLayout());
                JLabel colorTitle = new JLabel("Choose a color");
                colorTitle.setFont(colorTitle.getFont().deriveFont(Font.BOLD, 14.0f));
                colorTitle.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 0));
                colorChooser.add(colorTitle, BorderLayout.PAGE_START);
                JRoundPanel preview = new JRoundPanel(50);
                preview.setPreferredSize(new Dimension(50, 50));
                preview.setBackground(getTaskColor(0));
                colorChooser.add(preview, BorderLayout.LINE_START);
                JSlider slider = new JSlider(0, 100, 0);
                slider.addChangeListener((ChangeEvent e1) -> {
                    preview.setBackground(getTaskColor(slider.getValue()));
                    preview.setOpaque(false);
                });
                colorChooser.add(slider, BorderLayout.LINE_END);
                newTask.add(colorChooser);

                JPanel input = new JPanel(new BorderLayout());
                JLabel inputTitle = new JLabel("What do you want to do?");
                inputTitle.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 0));
                input.add(inputTitle, BorderLayout.PAGE_START);
                inputTitle.setFont(inputTitle.getFont().deriveFont(Font.BOLD, 14.0f));
                JTextField contentInput = new JTextField();
                input.add(contentInput, BorderLayout.CENTER);
                newTask.add(input);

                JPanel buttonRow = new JPanel();
                buttonRow.setLayout(new BoxLayout(buttonRow, BoxLayout.X_AXIS));
                JButton finishButton = new JButton("Add Task");
                finishButton.addActionListener((ActionEvent e1) -> {
                    int selectedColor = slider.getValue();
                    String chosenContent = contentInput.getText();
                    Main.db.run(conn -> {
                        PreparedStatement ps = conn.prepareStatement("INSERT INTO tasks (color, content) VALUES (?, ?)");
                        ps.setInt(1, selectedColor);
                        ps.setString(2, chosenContent);
                        ps.executeUpdate();

                        Statement s = conn.createStatement();
                        ResultSet result = s.executeQuery("SELECT last_insert_rowid()");
                        result.next();
                        long rowid = result.getLong(1);
                        SwingUtilities.invokeLater(() -> {
                            createTask(selectedColor, chosenContent, false, rowid);
                            frame.revalidate();
                            frame.repaint();
                        });
                    });
                    close.run();
                });
                JButton cancelButton = new JButton("Cancel");
                cancelButton.addActionListener((ActionEvent e1) -> close.run());
                buttonRow.add(finishButton);
                buttonRow.add(cancelButton);
                newTask.add(buttonRow);

                newTask.setVisible(true);
            }
        });

        JLabel addLabel = new JLabel("Add");
        addLabel.setFont(addLabel.getFont().deriveFont(Font.BOLD, 24.0f));
        add.add(addLabel);

        GridBagConstraints addConstraints = new GridBagConstraints();
        addConstraints.gridx = 0;
        addConstraints.gridy = 0;
        addConstraints.anchor = GridBagConstraints.SOUTHWEST;
        addConstraints.weightx = 1.0;
        addConstraints.weighty = 1.0;
        addConstraints.insets = new Insets(0, 20, 20, 0);
        addContainer.add(add, addConstraints);

        contentPane.add(addContainer);

        main.setLayout(new BorderLayout());
        main.setAlignmentX(JPanel.CENTER_ALIGNMENT);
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

        // No time to do this; also there's nothing to set in settings 
        // ImageIcon settingsIcon;
        // try {
        //     settingsIcon = new ImageIcon(Main.getResource("settings_icon.png"));
        // } catch (IOException ex) {
        //     Main.logger.error("There was an error getting the settings logo. Error: {}", ex.getMessage());
        //     JOptionPane.showMessageDialog(root, "Error: Getting the settings logo failed.");
        //     System.exit(500);
        //     return;
        // }
        // JButton settingsButton = new JButton(settingsIcon);
        // settingsButton.addActionListener((ActionEvent e) -> {
        //     JDialog settings = new JDialog(frame);
            
        // });
        // header.add(settingsButton, BorderLayout.LINE_END);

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
            Statement s = conn.createStatement();
            s.executeUpdate("CREATE TABLE IF NOT EXISTS tasks (color INTEGER NOT NULL, content TEXT NOT NULL, done INTEGER NOT NULL DEFAULT 0, timestamp INTEGER NOT NULL DEFAULT (CAST(unixepoch('subsec') * 1000 AS INTEGER))) STRICT");

            // Load tasks
            PreparedStatement ps = conn.prepareStatement("SELECT color, content, rowid FROM tasks WHERE done = ?");
            for (int i = 0; i < 2; i++) {
                boolean done = i == 1;
                ps.setInt(1, i);
                ResultSet results = ps.executeQuery();
                while (results.next()) {
                    int color = results.getInt("color");
                    long rowid = results.getLong("rowid");
                    String content = results.getString("content");
                    SwingUtilities.invokeLater(() -> createTask(color, content, done, rowid));
                }
            }

            SwingUtilities.invokeLater(() -> {
                root.requestFocusInWindow();
                frame.revalidate();
                frame.repaint();
            });
        });
    }

    @Override
    public Dimension getSize() {
        return new Dimension(800, 800);
    }

    @Override 
    public void wrapUp() {
    }

    private Color getTaskColor(int hue) {
        return Color.getHSBColor(hue / 100.0f, 0.65f, 0.94f);
    }

    private void createTask(int bgColor, String content, boolean checked, long rowid) {
        JRoundPanel bg = new JRoundPanel(60);
        bg.setLayout(new BoxLayout(bg, BoxLayout.X_AXIS));
        bg.setBackground(getTaskColor(bgColor));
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

        JLabel check = new JLabel(checked ? checkedIcon : uncheckedIcon);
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
                if (e.getButton() == MouseEvent.BUTTON1) {
                    checkState = !checkState;
                    check.setIcon(checkState ? checkedIcon : uncheckedIcon);
                    check.setOpaque(false);
                    if (checkState) tasksContainer.add(bg);
                    else tasksContainer.add(bg, 0);
                    Main.db.run(conn -> {
                        PreparedStatement ps = conn.prepareStatement("UPDATE tasks SET done = ? WHERE rowid = ?");
                        ps.setInt(1, checkState ? 1 : 0);
                        ps.setLong(2, rowid);
                        ps.executeUpdate();
                    });
                    frame.revalidate();
                    frame.repaint();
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
                    Main.addCtrlOrCmdKeyPlusWCloseKey(options, options.getRootPane(), closeOptions);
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

                        JDialog newContent = new JDialog(options);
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
                        Main.addCtrlOrCmdKeyPlusWCloseKey(newContent, newContent.getRootPane(), close);
                        newContent.addWindowListener(new WindowAdapter() {
                            @Override
                            public void windowClosing(WindowEvent e) {
                                close.run();
                            }
                        });

                        JTextField input = new JTextField(taskContent);

                        JButton ok = new JButton("Save");
                        ok.addActionListener((ActionEvent e2) -> {
                            taskContent = input.getText();
                            contents.setText(taskContent);
                            Main.db.run(conn -> {
                                PreparedStatement ps = conn.prepareStatement("UPDATE tasks SET content = ? WHERE rowid = ?");
                                ps.setString(1, taskContent);
                                ps.setLong(2, rowid);
                                ps.executeUpdate();
                            });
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
                        
                        JDialog colorMenu = new JDialog(options);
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
                        Main.addCtrlOrCmdKeyPlusWCloseKey(colorMenu, colorMenu.getRootPane(), close);
                        colorMenu.addWindowListener(new WindowAdapter() {
                            @Override
                            public void windowClosing(WindowEvent e) {
                                close.run();
                            }
                        });

                        JRoundPanel preview = new JRoundPanel(300);
                        preview.setBackground(getTaskColor(taskColor));
                        preview.setPreferredSize(new Dimension(250, 250));
                        colorMenu.add(preview, BorderLayout.PAGE_START);

                        JLabel label = new JLabel("Hue");
                        label.setFont(label.getFont().deriveFont(Font.BOLD, 28.0f));
                        label.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 0));
                        colorMenu.add(label, BorderLayout.LINE_START);

                        JSlider slider = new JSlider(JSlider.HORIZONTAL);
                        slider.setMinimum(0);
                        slider.setMaximum(100);
                        slider.setValue(taskColor);
                        slider.addChangeListener((ChangeEvent e2) -> {
                            preview.setBackground(getTaskColor(slider.getValue()));
                            preview.setOpaque(false);
                        });
                        colorMenu.add(slider, BorderLayout.LINE_END);

                        JButton save = new JButton("Save");
                        save.setFont(save.getFont().deriveFont(Font.BOLD, 24.0f));
                        save.addActionListener((ActionEvent e2) -> {
                            taskColor = slider.getValue();
                            bg.setBackground(getTaskColor(taskColor));
                            Main.db.run(conn -> {
                                PreparedStatement ps = conn.prepareStatement("UPDATE tasks SET color = ? WHERE rowid = ?");
                                ps.setInt(1, taskColor);
                                ps.setLong(2, rowid);
                                ps.executeUpdate();
                            });
                            close.run();
                        });
                        colorMenu.add(save, BorderLayout.PAGE_END);

                        colorMenu.setVisible(true);
                    });
                    delete.addActionListener((ActionEvent e1) -> {
                        if (JOptionPane.showConfirmDialog(delete, "Are you sure you want to delete?", "Keep or Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == 0) {
                            tasksContainer.remove(bg);
                            options.dispose();
                            frame.revalidate();
                            frame.repaint();
                            Main.db.run(conn -> {
                                PreparedStatement ps = conn.prepareStatement("DELETE FROM tasks WHERE rowid = ?");
                                ps.setLong(1, rowid);
                                ps.executeUpdate();
                            });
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
