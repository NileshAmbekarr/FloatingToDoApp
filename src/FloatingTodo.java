import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;


public class FloatingTodo {
    private static final String TODO_FILE = "todos.txt";
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FloatingTodo().createUI());
    }

    private void createUI() {
        JFrame frame = new JFrame();

        frame.setUndecorated(true);
        frame.setAlwaysOnTop(true);
        frame.setBackground(new Color(0, 0, 0, 0)); // fully transparent background

        // initial size with 9:16 ratio (horizontal "movie frame" style)
        int width = 480;
        int height = 270;
        frame.setSize(width, height);
        frame.setLocationRelativeTo(null);


        // Rounded transparent panel
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // constant semi-transparent background color
                Color bgColor = new Color(15, 15, 15, 120);
                g2.setColor(bgColor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);

                g2.dispose();
            }
        };
        panel.setLayout(new BorderLayout(10, 10));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        // Top bar (title + close + minimize)
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel title = new JLabel("To-Do Widget");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(Color.WHITE);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        buttons.setOpaque(false);

        JButton minimizeBtn = new JButton("-");
        JButton closeBtn = new JButton("x");

        for (JButton btn : new JButton[]{minimizeBtn, closeBtn}) {
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setBackground(new Color(255, 255, 255, 50));
            btn.setForeground(Color.WHITE);
            btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
            btn.setPreferredSize(new Dimension(30, 25));
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        minimizeBtn.addActionListener(e -> frame.setState(Frame.ICONIFIED));
        closeBtn.addActionListener(e -> System.exit(0));

        buttons.add(minimizeBtn);
        buttons.add(closeBtn);
        topBar.add(title, BorderLayout.WEST);
        topBar.add(buttons, BorderLayout.EAST);

        // To-do list and controls
        DefaultListModel<String> model = new DefaultListModel<>();
        loadTodos(model); // load saved to does from txt file

        JList<String> todoList = new JList<>(model);
        todoList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {

                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                label.setOpaque(true);
                label.setFont(new Font("Segoe UI", Font.PLAIN, 14));

                if (isSelected) {
                    label.setBackground(new Color(40, 40, 40, 180)); // darker shade when selected
                    label.setForeground(Color.WHITE);
                } else {
                    label.setBackground(new Color(0, 0, 0, 0)); // transparent for normal items
                    label.setForeground(Color.WHITE);
                }

                return label;
            }
        });

        todoList.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        todoList.setBackground(new Color(0, 0, 0, 0));
        todoList.setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(todoList);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        JTextField input = new JTextField();
        input.setOpaque(false);
        input.setBackground(new Color(0, 0, 0, 0)); // fully transparent
        input.setForeground(Color.WHITE);
        input.setCaretColor(Color.WHITE);
        input.setBorder(BorderFactory.createMatteBorder(1, 1, 2, 1, new Color(255, 255, 255, 70))); // subtle white underline
        input.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JButton addBtn = new JButton("Add");
        JButton delBtn = new JButton("Remove");

        for (JButton btn : new JButton[]{addBtn, delBtn}) {
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setBackground(new Color(76, 100, 255, 150));
            btn.setForeground(Color.WHITE);
            btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.setPreferredSize(new Dimension(90, 35));
            btn.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        }

        addBtn.addActionListener(e -> {
            String text = input.getText().trim();
            if (!text.isEmpty()) {
                model.addElement("• " + text);
                input.setText("");
                saveTodos(model);
                todoList.revalidate();  // ✅ recompute layout
                todoList.repaint(); 
            }
        });

        delBtn.addActionListener(e -> {
            int selected = todoList.getSelectedIndex();
            if (selected != -1) {
                model.remove(selected);
                saveTodos(model);
                todoList.revalidate();  // ✅ recompute layout
                todoList.repaint(); 
            }
        });

        JPanel inputPanel = new JPanel(new BorderLayout(5, 5));
        inputPanel.setOpaque(false);
        inputPanel.add(input, BorderLayout.CENTER);
        inputPanel.setBackground(new Color(0, 0, 0, 0));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(addBtn);
        btnPanel.add(delBtn);
        inputPanel.add(btnPanel, BorderLayout.EAST);

        panel.add(topBar, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(inputPanel, BorderLayout.SOUTH);

        frame.add(panel);

        // Global Dragging (anywhere)
        final Point[] dragPoint = {null};
        MouseAdapter dragListener = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                dragPoint[0] = e.getPoint();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                Point current = frame.getLocation();
                frame.setLocation(current.x + e.getX() - dragPoint[0].x, current.y + e.getY() - dragPoint[0].y);
            }
        };

        // Apply drag to all components
        Component[] comps = {panel, topBar, title, scrollPane, todoList, input, addBtn, delBtn};
        for (Component c : comps) {
            c.addMouseListener(dragListener);
            c.addMouseMotionListener(dragListener);
        }

        // Allow resizing (but keep ratio)
        frame.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int newWidth = frame.getWidth();
                int newHeight = (int) (newWidth * 9.0 / 16.0);
                frame.setSize(newWidth, newHeight);
            }
        });

        frame.setVisible(true);
    }

    private void saveTodos(DefaultListModel<String> model) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(TODO_FILE))) {
            for (int i = 0; i < model.size(); i++) {
                writer.println(model.getElementAt(i));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadTodos(DefaultListModel<String> model) {
        File file = new File(TODO_FILE);
        if (!file.exists()) return;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                model.addElement(line);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }



}
