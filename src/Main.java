import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().createUI());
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
                // translucent white with gradient
                GradientPaint gradient = new GradientPaint(0, 0, new Color(255, 255, 255, 80),
                        0, getHeight(), new Color(255, 255, 255, 30));
                g2.setPaint(gradient);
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

        JLabel title = new JLabel("📝 To-Do Widget");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(Color.WHITE);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        buttons.setOpaque(false);

        JButton minimizeBtn = new JButton("–");
        JButton closeBtn = new JButton("×");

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
        JList<String> todoList = new JList<>(model);
        todoList.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        todoList.setBackground(new Color(255, 255, 255, 60));
        todoList.setForeground(Color.BLACK);

        JScrollPane scrollPane = new JScrollPane(todoList);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        JTextField input = new JTextField();
        JButton addBtn = new JButton("Add");
        JButton delBtn = new JButton("Remove");

        for (JButton btn : new JButton[]{addBtn, delBtn}) {
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setBackground(new Color(76, 100, 255, 180));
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
            }
        });

        delBtn.addActionListener(e -> {
            int selected = todoList.getSelectedIndex();
            if (selected != -1) model.remove(selected);
        });

        JPanel inputPanel = new JPanel(new BorderLayout(5, 5));
        inputPanel.setOpaque(false);
        inputPanel.add(input, BorderLayout.CENTER);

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
}

