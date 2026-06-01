import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class Main extends JFrame {
    private Barbershop shop;
    private Hairdresser[] hairdressers;
    private JLabel timeLabel;
    private JPanel hairdressersPanel;
    private JTextArea eventLog;
    private boolean isPaused = false;
    private boolean simulationRunning = false;

    private final Color COLOR_BG = new Color(245, 240, 235);
    private final Color COLOR_PRIMARY = new Color(128, 0, 32);
    private final Color COLOR_SECONDARY = new Color(180, 50, 70);
    private final Color COLOR_ACCENT = new Color(220, 180, 120);
    private final Color COLOR_CARD_BG = new Color(255, 248, 240);
    private final Color COLOR_BORDER = new Color(200, 130, 140);

    public Main(Barbershop shop, Hairdresser[] hairdressers) {
        this.shop = shop;
        this.hairdressers = hairdressers;
        shop.setEventConsumer(this::addEvent);
        initUI();
        startSimulationThread();
    }

    private void initUI() {
        setTitle("Парикмахерская");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1300, 750);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(COLOR_BG);

        add(createTopPanel(), BorderLayout.NORTH);

        JPanel leftPanel = createHairdressersPanel();
        JPanel rightPanel = createEventLogPanel();

        leftPanel.setPreferredSize(new Dimension(0, 0));
        rightPanel.setPreferredSize(new Dimension(0, 0));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        split.setResizeWeight(0.55);
        split.setDividerSize(8);
        add(split, BorderLayout.CENTER);

        setVisible(true);
    }

    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        panel.setBackground(COLOR_PRIMARY);
        panel.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));

        JButton startBtn = createStyledButton("Запустить");
        JButton pauseBtn = createStyledButton("Пауза");
        JButton statsBtn = createStyledButton("Статистика");

        startBtn.setFocusPainted(false);
        pauseBtn.setFocusPainted(false);
        statsBtn.setFocusPainted(false);

        timeLabel = new JLabel("Текущее время: 0 мин (День 1)");
        timeLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        timeLabel.setForeground(Color.WHITE);
        timeLabel.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));

        startBtn.addActionListener(e -> startSimulation());
        pauseBtn.addActionListener(e -> pauseSimulation());
        statsBtn.addActionListener(e -> showStatisticsWindow());

        panel.add(startBtn);
        panel.add(pauseBtn);
        panel.add(statsBtn);
        panel.add(timeLabel);
        return panel;
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setContentAreaFilled(false);
        button.setOpaque(false);

        button.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = c.getWidth();
                int h = c.getHeight();
                GradientPaint gp = new GradientPaint(0, 0, COLOR_SECONDARY, 0, h, COLOR_PRIMARY);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, w, h, 30, 30);
                g2.setColor(COLOR_ACCENT);
                g2.drawRoundRect(0, 0, w - 1, h - 1, 30, 30);
                g2.dispose();
                super.paint(g, c);
            }
        });
        return button;
    }

    private JPanel createHairdressersPanel() {
        hairdressersPanel = new JPanel();
        hairdressersPanel.setLayout(new BoxLayout(hairdressersPanel, BoxLayout.Y_AXIS));
        hairdressersPanel.setBackground(COLOR_BG);
        hairdressersPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("ПАРИКМАХЕРЫ", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(COLOR_PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        hairdressersPanel.add(title);
        hairdressersPanel.add(Box.createVerticalStrut(10));

        return hairdressersPanel;
    }

    private void updateHairdressersDisplay() {
        if (hairdressersPanel == null) return;

        Component[] components = hairdressersPanel.getComponents();
        for (int i = components.length - 1; i >= 0; i--) {
            if (components[i] instanceof JPanel) {
                hairdressersPanel.remove(components[i]);
            }
        }

        JPanel cardsPanel = new JPanel(new GridLayout(0, 2, 20, 20));
        cardsPanel.setBackground(COLOR_BG);
        cardsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        for (Hairdresser h : hairdressers) {
            cardsPanel.add(createHairdresserCard(h));
        }

        hairdressersPanel.add(cardsPanel);
        hairdressersPanel.revalidate();
        hairdressersPanel.repaint();
    }

    private JPanel createHairdresserCard(Hairdresser h) {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(COLOR_CARD_BG);
        card.setOpaque(true);
        card.setMaximumSize(new Dimension(320, 170));

        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(COLOR_BORDER, 1, true) {
                    @Override
                    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
                        Graphics2D g2 = (Graphics2D) g;
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(COLOR_BORDER);
                        g2.drawRoundRect(x, y, width - 1, height - 1, 20, 20);
                    }
                },
                new EmptyBorder(15, 10, 15, 10)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.fill = GridBagConstraints.NONE;
        gbc.insets = new Insets(5, 0, 5, 0);

        String statusText;
        Color statusColor;
        if (!shop.isWorkingToday(h)) {
            statusText = "Выходной";
            statusColor = new Color(140, 140, 140);
        } else if (h.isBusy()) {
            statusText = "Занят";
            statusColor = new Color(200, 50, 60);
        } else {
            statusText = "Свободен";
            statusColor = new Color(50, 150, 70);
        }

        JLabel nameLabel = new JLabel(h.getName() + " (" + h.getLevel() + ")");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        nameLabel.setForeground(COLOR_PRIMARY);

        JLabel statusLabel = new JLabel(statusText);
        statusLabel.setForeground(statusColor);
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JLabel earningsLabel = new JLabel("Выручка: " + String.format("%.0f", h.getEarnings()) + " руб.");
        earningsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        earningsLabel.setForeground(COLOR_PRIMARY.darker());

        JLabel queueLabel = new JLabel("Очередь: " + h.getQueue().size() + " чел.");
        queueLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        queueLabel.setForeground(COLOR_PRIMARY.darker());

        card.add(nameLabel, gbc);
        card.add(statusLabel, gbc);
        card.add(earningsLabel, gbc);
        card.add(queueLabel, gbc);

        return card;
    }

    private JPanel createEventLogPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(COLOR_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("ЛЕНТА СОБЫТИЙ", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(COLOR_PRIMARY);
        panel.add(title, BorderLayout.NORTH);

        eventLog = new JTextArea();
        eventLog.setEditable(false);
        eventLog.setFont(new Font("Consolas", Font.PLAIN, 12));
        eventLog.setBackground(new Color(255, 252, 248));
        eventLog.setBorder(BorderFactory.createLineBorder(COLOR_BORDER, 1));
        JScrollPane scroll = new JScrollPane(eventLog);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        panel.add(scroll, BorderLayout.CENTER);

        JButton clearBtn = createStyledButton("Очистить ленту");
        clearBtn.addActionListener(e -> eventLog.setText(""));
        panel.add(clearBtn, BorderLayout.SOUTH);

        return panel;
    }

    private void addEvent(String event) {
        SwingUtilities.invokeLater(() -> {
            eventLog.append("[" + shop.getTotalTime() + " мин] " + event + "\n");
            eventLog.setCaretPosition(eventLog.getDocument().getLength());
        });
    }

    private String buildStatistics() {
        StringBuilder sb = new StringBuilder();

        sb.append("ОБЩАЯ ИНФОРМАЦИЯ\n\n");
        sb.append("  Общее время: ").append(shop.getTotalTime()).append(" минут\n");
        sb.append("  Общая выручка: ").append(String.format("%,.2f", shop.getTotalEarnings())).append(" руб.\n\n");

        sb.append("ВЫРУЧКА ПО ПАРИКМАХЕРАМ\n\n");
        for (Hairdresser h : hairdressers) {
            sb.append(String.format("  %-15s (%-12s): %,10.2f руб.\n",
                    h.getName(), h.getLevel(), h.getEarnings()));
        }
        sb.append("\n");

        sb.append("ВЫРУЧКА ПО УРОВНЯМ\n\n");
        sb.append(String.format("  %-15s: %,10.2f руб.\n", "Начинающие", shop.getBeginnerEarnings()));
        sb.append(String.format("  %-15s: %,10.2f руб.\n", "Опытные", shop.getExperiencedEarnings()));
        sb.append(String.format("  %-15s: %,10.2f руб.\n", "Мастера", shop.getMasterEarnings()));
        sb.append("\n");

        sb.append("ВЫРУЧКА ПО ТИПАМ УСЛУГ\n\n");
        sb.append(String.format("  %-15s: %,10.2f руб.\n", "Базовая", shop.getBaseEarnings()));
        sb.append(String.format("  %-15s: %,10.2f руб.\n", "Обычная", shop.getOrdinaryEarnings()));
        sb.append(String.format("  %-15s: %,10.2f руб.\n", "Сложная", shop.getComplexEarnings()));
        sb.append(String.format("  %-15s: %,10.2f руб.\n", "Нестандартная", shop.getUnconventionalEarnings()));
        sb.append("\n");

        sb.append("ОБСЛУЖИВАНИЕ\n\n");
        sb.append("  Обслужено клиентов: ").append(shop.getTotalServed()).append("\n");
        sb.append("  Среднее время ожидания: ").append(String.format("%.2f", shop.getAverageWaitingTime())).append(" мин\n");
        sb.append("\n");

        sb.append("УШЕДШИЕ КЛИЕНТЫ\n\n");
        sb.append("  Всего: ").append(shop.getTotalLeft()).append("\n");
        sb.append("  Постоянных: ").append(shop.getRegularLeft()).append("\n");
        sb.append("  Случайных: ").append(shop.getRandomLeft()).append("\n");
        sb.append("\n");

        sb.append("ПРОСТОЙ ПАРИКМАХЕРОВ (минут)\n\n");
        for (Hairdresser h : hairdressers) {
            sb.append("  ").append(h.getName()).append(": ").append(h.getIdleTime()).append("\n");
        }

        return sb.toString();
    }

    private void showStatisticsWindow() {
        JDialog statsDialog = new JDialog(this, "Итоговая статистика", true);
        statsDialog.setSize(750, 800);
        statsDialog.setLocationRelativeTo(this);
        statsDialog.setLayout(new BorderLayout());
        statsDialog.getContentPane().setBackground(COLOR_BG);

        JLabel titleLabel = new JLabel("ИТОГОВАЯ СТАТИСТИКА", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(COLOR_PRIMARY);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 15, 0));
        statsDialog.add(titleLabel, BorderLayout.NORTH);

        JTextArea statsArea = new JTextArea();
        statsArea.setEditable(false);
        statsArea.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        statsArea.setBackground(COLOR_CARD_BG);
        statsArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDER, 1),
                BorderFactory.createEmptyBorder(15, 30, 15, 15)
        ));
        statsArea.setText(buildStatistics());

        statsDialog.add(new JScrollPane(statsArea), BorderLayout.CENTER);

        JButton closeBtn = createStyledButton("Закрыть");
        closeBtn.addActionListener(e -> statsDialog.dispose());
        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(COLOR_BG);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 20, 0));
        bottomPanel.add(closeBtn);
        statsDialog.add(bottomPanel, BorderLayout.SOUTH);

        statsDialog.setVisible(true);
    }

    private void startSimulation() {
        if (!simulationRunning && !isPaused) {
            simulationRunning = true;
            isPaused = false;
            addEvent("Симуляция запущена");
        } else if (isPaused) {
            isPaused = false;
            addEvent("Симуляция продолжена");
        }
    }

    private void pauseSimulation() {
        if (simulationRunning && !isPaused) {
            isPaused = true;
            addEvent("Симуляция на паузе");
        }
    }

    private void startSimulationThread() {
        new Thread(() -> {
            while (true) {
                if (!simulationRunning || isPaused) {
                    try { Thread.sleep(100); } catch (InterruptedException ignored) {}
                    continue;
                }
                if (shop.isRunning()) {
                    shop.simulateOneMinute();
                    SwingUtilities.invokeLater(() -> {
                        updateHairdressersDisplay();
                        updateTimeDisplay();
                    });
                }
                try { Thread.sleep(50); } catch (InterruptedException ignored) {}
            }
        }).start();
    }

    private void updateTimeDisplay() {
        int total = shop.getTotalTime();
        int day = total / 480 + 1;
        timeLabel.setText("Текущее время: " + total + " мин (День " + day + ")");
    }

    private static Hairdresser[] createHairdressers() {
        Hairdresser h1 = new Hairdresser(1, "Анна", "beginner", 0);
        h1.addSkill(1); h1.addSkill(2); h1.addSkill(3); h1.addSkill(8); h1.addSkill(9);

        Hairdresser h2 = new Hairdresser(2, "Сергей", "beginner", 0);
        h2.addSkill(1); h2.addSkill(2); h2.addSkill(3); h2.addSkill(10); h2.addSkill(11);

        ExperiencedHairdresser h3 = new ExperiencedHairdresser(3, "Мария", 1);
        h3.addSkill(1); h3.addSkill(2); h3.addSkill(3); h3.addSkill(4);
        h3.addSkill(10); h3.addSkill(11);

        ExperiencedHairdresser h4 = new ExperiencedHairdresser(4, "Дмитрий", 1);
        h4.addSkill(1); h4.addSkill(2); h4.addSkill(3); h4.addSkill(5);

        MasterHairdresser h5 = new MasterHairdresser(5, "Елена", 2);
        h5.addSkill(1); h5.addSkill(2); h5.addSkill(3); h5.addSkill(4);
        h5.addSkill(6); h5.addSkill(8); h5.addSkill(10);

        MasterHairdresser h6 = new MasterHairdresser(6, "Ольга", 2);
        h6.addSkill(1); h6.addSkill(2); h6.addSkill(3); h6.addSkill(4);
        h6.addSkill(5); h6.addSkill(7);

        return new Hairdresser[]{h1, h2, h3, h4, h5, h6};
    }

    public static void main(String[] args) {
        Service[] services = {
                new Service(1, "Men's haircut", 35, 450, "base"),
                new Service(2, "Women's haircut", 55, 850, "base"),
                new Service(3, "Beard trim", 15, 200, "base"),
                new Service(4, "Styling", 25, 300, "ordinary"),
                new Service(5, "Hair coloring roots", 40, 600, "ordinary"),
                new Service(6, "Full coloring", 75, 1450, "complex"),
                new Service(7, "Balayage", 90, 2000, "complex"),
                new Service(8, "Japanese straightening", 180, 8000, "unconventional"),
                new Service(9, "Bio-curling", 150, 6500, "unconventional"),
                new Service(10, "Scalp treatment", 90, 3500, "unconventional"),
                new Service(11, "Hair botox", 120, 5500, "unconventional")
        };

        Hairdresser[] allHairdressers = createHairdressers();
        Barbershop shop = new Barbershop(allHairdressers, services);

        SwingUtilities.invokeLater(() -> new Main(shop, allHairdressers));
    }
}