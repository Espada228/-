import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class BillingForm {

    static final String COMPANY = "Биллинг дома «Квартплата»";
    static final String DESCRIPTION =
            "Расчётному отделу дома нужно начисление по квартире: лицевой счёт, площадь и сколько жильцов";

    static String currentUser() {
        try {
            String name = System.getProperty("user.name");
            return (name == null) ? "" : name;
        } catch (Exception e) {
            return "";
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                createAndShowGUI();
            }
        });
    }

    static ImageIcon loadCompanyIcon(int size) {
        java.io.File f = new java.io.File("icon.png");
        if (f.exists()) {
            ImageIcon ic = new ImageIcon(f.getAbsolutePath());
            Image img = ic.getImage().getScaledInstance(size, size, Image.SCALE_SMOOTH);
            return new ImageIcon(img);
        }

        java.awt.image.BufferedImage img =
                new java.awt.image.BufferedImage(size, size,
                        java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        g.setColor(new Color(0, 110, 200));
        g.fillRoundRect(0, 0, size, size, 16, 16);

        g.setColor(Color.WHITE);
        int cx = size / 2;
        int roofTop = size / 5;
        int houseTop = size / 3;
        int houseBottom = size * 4 / 5;
        int houseW = size * 3 / 5;
        int houseX = cx - houseW / 2;

        int[] rx = { cx, houseX - 3, houseX + houseW + 3 };
        int[] ry = { roofTop, houseTop, houseTop };
        g.fillPolygon(rx, ry, 3);

        g.fillRect(houseX, houseTop, houseW, houseBottom - houseTop);

        g.setColor(new Color(0, 110, 200));
        int winW = houseW / 5;
        int winH = winW;
        g.fillRect(houseX + houseW / 6, houseTop + winH / 2, winW, winH);
        g.fillRect(houseX + houseW * 2 / 3 - winW, houseTop + winH / 2, winW, winH);

        g.dispose();
        return new ImageIcon(img);
    }

    private static void createAndShowGUI() {
        final JFrame frame = new JFrame(COMPANY);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(720, 640);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout(10, 10));

        // ---- Шапка: иконка + название + описание ----
        ImageIcon companyIcon = loadCompanyIcon(64);
        JLabel iconLabel = new JLabel(companyIcon);
        iconLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 15));

        JLabel nameLabel = new JLabel(COMPANY);
        nameLabel.setFont(new Font("Arial", Font.BOLD, 22));
        nameLabel.setForeground(new Color(0, 110, 200));

        JLabel descLabel = new JLabel(DESCRIPTION);
        descLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        descLabel.setForeground(new Color(80, 80, 100));

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 4));
        textPanel.setOpaque(false);
        textPanel.add(nameLabel);
        textPanel.add(descLabel);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));
        headerPanel.add(iconLabel, BorderLayout.WEST);
        headerPanel.add(textPanel, BorderLayout.CENTER);

        // ---- Поля ----
        JLabel empLabel = new JLabel("Сотрудник:");
        empLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        final JTextField empField = new JTextField(currentUser());
        empField.setFont(new Font("Arial", Font.PLAIN, 18));

        JLabel accountLabel = new JLabel("Счёт:");
        accountLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        final JTextField accountField = new JTextField();
        accountField.setFont(new Font("Arial", Font.PLAIN, 18));

        JLabel areaLabel = new JLabel("Площадь:");
        areaLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        final JTextField areaField = new JTextField();
        areaField.setFont(new Font("Arial", Font.PLAIN, 18));

        JLabel peopleLabel = new JLabel("Жильцы:");
        peopleLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        final JTextField peopleField = new JTextField();
        peopleField.setFont(new Font("Arial", Font.PLAIN, 18));

        final JButton calcButton = new JButton("Рассчитать");
        calcButton.setFont(new Font("Arial", Font.BOLD, 16));
        calcButton.setFocusPainted(false);

        final JButton clearButton = new JButton("Очистить");
        clearButton.setFont(new Font("Arial", Font.BOLD, 16));
        clearButton.setFocusPainted(false);

        final JButton transferButton = new JButton("Передать на телефон");
        transferButton.setFont(new Font("Arial", Font.BOLD, 16));
        transferButton.setFocusPainted(false);

        JPanel buttonsRow = new JPanel(new GridLayout(1, 3, 10, 0));
        buttonsRow.add(calcButton);
        buttonsRow.add(clearButton);
        buttonsRow.add(transferButton);

        final JLabel resultLabel = new JLabel(" ", SwingConstants.CENTER);
        resultLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        resultLabel.setForeground(new Color(20, 20, 30));

        JLabel histLabel = new JLabel("История:");
        histLabel.setFont(new Font("Arial", Font.BOLD, 16));

        final JTextArea historyArea = new JTextArea();
        historyArea.setEditable(false);
        historyArea.setFont(new Font("Monospaced", Font.PLAIN, 14));

        String loaded = BillingCalc.loadHistory();
        historyArea.setText(loaded);

        JScrollPane histScroll = new JScrollPane(historyArea);
        histScroll.setPreferredSize(new Dimension(660, 160));

        final JLabel histEmptyLabel = new JLabel("История пуста", SwingConstants.CENTER);
        histEmptyLabel.setFont(new Font("Arial", Font.ITALIC, 14));
        histEmptyLabel.setForeground(new Color(120, 120, 130));
        histEmptyLabel.setVisible(loaded.isEmpty());

        JPanel form = new JPanel(new GridLayout(11, 1, 0, 6));
        form.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));
        form.add(empLabel);
        form.add(empField);
        form.add(accountLabel);
        form.add(accountField);
        form.add(areaLabel);
        form.add(areaField);
        form.add(peopleLabel);
        form.add(peopleField);
        form.add(buttonsRow);
        form.add(resultLabel);
        form.add(histLabel);

        calcButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String emp = empField.getText();
                if (emp == null) emp = "";

                BillingCalc.Result r = BillingCalc.calculate(
                        emp,
                        accountField.getText(),
                        areaField.getText(),
                        peopleField.getText());

                resultLabel.setText(r.phrase);
                if (r.accepted) {
                    resultLabel.setForeground(new Color(20, 20, 30));
                    if (historyArea.getText().isEmpty()) {
                        historyArea.setText(r.historyLine);
                    } else {
                        historyArea.append("\n" + r.historyLine);
                    }
                    BillingCalc.saveHistory(historyArea.getText());
                    histEmptyLabel.setVisible(false);
                } else {
                    resultLabel.setForeground(new Color(200, 30, 30));
                    BillingCalc.logReject(emp);
                }
            }
        });

        clearButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                historyArea.setText("");
                BillingCalc.clearHistoryFile();
                histEmptyLabel.setVisible(true);

                String emp = empField.getText();
                BillingCalc.logClear(emp);
            }
        });

        transferButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                TransferDialog.show(
                        frame,
                        BillingCalc.loadHistory(),
                        BillingCalc.loadJournal());
            }
        });

        JPanel historyPanel = new JPanel(new BorderLayout(5, 5));
        historyPanel.setBorder(BorderFactory.createEmptyBorder(0, 30, 15, 30));
        historyPanel.add(histScroll, BorderLayout.CENTER);
        historyPanel.add(histEmptyLabel, BorderLayout.SOUTH);

        frame.add(headerPanel, BorderLayout.NORTH);
        frame.add(form, BorderLayout.CENTER);
        frame.add(historyPanel, BorderLayout.SOUTH);

        frame.setVisible(true);
        accountField.requestFocusInWindow();
    }
}