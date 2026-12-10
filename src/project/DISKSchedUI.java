package project;

import java.awt.*;
import java.util.List;
import javax.swing.*;

public class DISKSchedUI {

    private final String title;
    private final DiskResult result;
    private final int maxLimit;

    public DISKSchedUI(String title, DiskResult result, int maxLimit) {
        this.title = title;
        this.result = result;
        this.maxLimit = maxLimit;
    }

    public void show() {
        if (result == null) {
            return;
        }

        JFrame frame = new JFrame(title);
        ChartPanel chart = new ChartPanel();
        chart.setBackground(Color.WHITE);

        int height = 220 + (result.getPath().size() * 35);
        if (height < 340) {
            height = 340;
        }

        frame.add(chart);
        frame.setSize(920, height);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private class ChartPanel extends JPanel {

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            int leftMargin = 50;
            int lineWidth = 800;
            int topY = 60;

            g.setColor(Color.BLACK);
            g.drawLine(leftMargin, topY, leftMargin + lineWidth, topY);

            for (int i = 0; i <= maxLimit; i += 20) {
                int x = leftMargin + (i * lineWidth) / maxLimit;
                g.drawLine(x, topY - 5, x, topY + 5);
                g.drawString("" + i, x - 8, topY - 12);
            }

            List<Integer> path = result.getPath();
            List<Integer> steps = result.getStepMoves();
            int startY = 95;
            int rowGap = 32;

            for (int i = 0; i < path.size(); i++) {
                int cyl = path.get(i);
                int x = leftMargin + (cyl * lineWidth) / maxLimit;
                int y = startY + (i * rowGap);

                if (i > 0) {
                    int prevCyl = path.get(i - 1);
                    int prevX = leftMargin + (prevCyl * lineWidth) / maxLimit;
                    int prevY = startY + ((i - 1) * rowGap);

                    g.setColor(Color.BLUE);
                    g.drawLine(prevX, prevY, x, y);

                    int move = steps.get(i - 1);
                    g.setColor(Color.DARK_GRAY);
                    g.setFont(new Font("SansSerif", Font.PLAIN, 11));
                    g.drawString("+" + move, Math.min(prevX, x) - 28, (prevY + y) / 2);
                    g.setFont(new Font("SansSerif", Font.PLAIN, 12));
                }

                if (i == 0) {
                    g.setColor(Color.GREEN);
                } else {
                    g.setColor(Color.RED);
                }
                g.fillOval(x - 5, y - 5, 10, 10);

                g.setColor(Color.BLACK);
                g.drawString("" + cyl, x + 8, y + 4);
            }

            int bottomY = startY + (path.size() * rowGap) + 15;
            g.setFont(new Font("SansSerif", Font.BOLD, 13));
            g.drawString("Total Seek Distance: " + result.getTotalSeek(), leftMargin, bottomY);
            g.drawString(String.format("Average Seek Distance: %.2f", result.getAvgSeek()), leftMargin, bottomY + 20);
            g.drawString("Sequence: " + path, leftMargin, bottomY + 40);
            g.drawString("Step Movements: " + steps, leftMargin, bottomY + 60);
        }
    }
}
