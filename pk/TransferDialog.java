import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TransferDialog {

    public static void show(Component parent, String history, String journal) {
        List<String> chunks = buildChunks(history, journal);

        if (chunks.isEmpty()) {
            JOptionPane.showMessageDialog(parent, "Нет данных для передачи.");
            return;
        }

        List<String> sequence = new ArrayList<>();
        List<String> captions = new ArrayList<>();

        sequence.add("START:" + chunks.size());
        captions.add("Начало (" + chunks.size() + " кусков)");

        for (int i = 0; i < chunks.size(); i++) {
            sequence.add("CHUNK:" + (i + 1) + ":" + chunks.get(i));
            captions.add("Кусок " + (i + 1) + " из " + chunks.size());
        }

        sequence.add("END");
        captions.add("Конец");

        Frame owner = null;
        Window w = SwingUtilities.getWindowAncestor(parent);
        if (w instanceof Frame) owner = (Frame) w;

        final JDialog dialog = new JDialog(owner, "Передать на телефон", true);
        dialog.setSize(520, 640);
        dialog.setLocationRelativeTo(parent);
        dialog.setLayout(new BorderLayout(10, 10));

        final JLabel qrLabel = new JLabel("", SwingConstants.CENTER);
        final JLabel captionLabel = new JLabel("", SwingConstants.CENTER);
        captionLabel.setFont(new Font("Arial", Font.BOLD, 18));

        JButton stopButton = new JButton("Остановить передачу");
        stopButton.setFont(new Font("Arial", Font.BOLD, 16));

        JPanel south = new JPanel(new BorderLayout(5, 5));
        south.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        south.add(captionLabel, BorderLayout.CENTER);
        south.add(stopButton, BorderLayout.SOUTH);

        dialog.add(qrLabel, BorderLayout.CENTER);
        dialog.add(south, BorderLayout.SOUTH);

        final int[] index = {0};

        final Runnable showCurrent = new Runnable() {
            @Override
            public void run() {
                int i = index[0];
                String payload = sequence.get(i);
                BufferedImage img = generateQR(payload, 360);
                if (img != null) {
                    qrLabel.setIcon(new ImageIcon(img));
                    qrLabel.setText("");
                } else {
                    qrLabel.setIcon(null);
                    qrLabel.setText("Ошибка QR");
                }
                captionLabel.setText(captions.get(i));
            }
        };

        showCurrent.run();

        final Timer timer = new Timer(2000, e -> {
            index[0]++;
            if (index[0] >= sequence.size()) index[0] = 0;
            showCurrent.run();
        });
        timer.start();

        stopButton.addActionListener(e -> {
            timer.stop();
            dialog.dispose();
        });

        dialog.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                timer.stop();
            }
        });

        dialog.setVisible(true);
        timer.stop();
    }

    static List<String> buildChunks(String history, String journal) {
        List<String> chunks = new ArrayList<>();

        if (history != null) {
            for (String line : history.split("\\r?\\n")) {
                if (!line.trim().isEmpty()) chunks.add("H|" + line);
            }
        }
        if (journal != null) {
            for (String line : journal.split("\\r?\\n")) {
                if (!line.trim().isEmpty()) chunks.add("J|" + line);
            }
        }
        return chunks;
    }

    static BufferedImage generateQR(String text, int size) {
        try {
            QRCodeWriter writer = new QRCodeWriter();
            Map<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(EncodeHintType.MARGIN, 1);

            BitMatrix matrix = writer.encode(text, BarcodeFormat.QR_CODE, size, size, hints);
            BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);

            for (int x = 0; x < size; x++) {
                for (int y = 0; y < size; y++) {
                    img.setRGB(x, y, matrix.get(x, y) ? 0x000000 : 0xFFFFFF);
                }
            }
            return img;
        } catch (WriterException e) {
            return null;
        }
    }
}