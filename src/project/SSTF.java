package project;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JPanel;

public class SSTF implements DISKSched {
	public static final int MAX_LIMIT = 500;
    private JFrame j;
    private ChartPanel chart;
    private DiskResult result;
    private int limitSize;


    public SSTF(DiskResult result, int diskSize) {
        this.result = result;
        if (diskSize > MAX_LIMIT) {
            this.limitSize = MAX_LIMIT;
        } else if (diskSize < 1) {
            this.limitSize = 1;
        } else {
            this.limitSize = diskSize;
        }

        j = new JFrame("SSTF Disk Scheduling");
        chart = new ChartPanel();
        chart.setBackground(Color.WHITE);
    }

    public String getName() {
        return "SSTF";
    }
    public DiskResult schedule(int head, int diskSize, boolean movingRight, List<Integer> cylList) {
        int maxAllowed = MAX_LIMIT;
        if (diskSize < MAX_LIMIT) {
            maxAllowed = diskSize;
        }

        if (head < 0 || head >= maxAllowed) {
            throw new IllegalArgumentException("Head position must be from 0 to " + (maxAllowed - 1) + ".");
        }

        List<Integer> remaining = new ArrayList<>();
        for (int i = 0; i < cylList.size(); i++) {
            int cyl = cylList.get(i);

            if (cyl < 0 || cyl >= maxAllowed) {
                throw new IllegalArgumentException("Cylinder " + cyl + " is out of range. Allowed range is 0 to " + (maxAllowed - 1) + ".");
            }

            remaining.add(cyl);
        }

        List<Integer> path = new ArrayList<>();
        int current = head;
        path.add(current);

        while (!remaining.isEmpty()) {
            int bestIndex = 0;
            int bestDist = current - remaining.get(0);
            if (bestDist < 0) {
                bestDist = -bestDist;
            }

            for (int i = 1; i < remaining.size(); i++) {
                int dist = current - remaining.get(i);
                if (dist < 0) {
                    dist = -dist;
                }
                if (dist < bestDist) {
                    bestDist = dist;
                    bestIndex = i;
                }
            }

            current = remaining.remove(bestIndex);
            path.add(current);
        }

        return new DiskResult(path);
    }

    public void startDraw() {
        if (j == null || result == null) {
            return;
        }

        int height = 180 + (result.getPath().size() * 35);
        if (height < 300) {
            height = 300;
        }

 
        j.add(chart);
        j.setSize(920, height);
        j.setLocationRelativeTo(null);
        j.setVisible(true);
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

            for (int i = 0; i <= MAX_LIMIT; i += 20) {
                int x = leftMargin + (i * lineWidth) / MAX_LIMIT;
                g.drawLine(x, topY - 5, x, topY + 5);
                g.drawString("" + i, x - 8, topY - 12);
            }


            List<Integer> path = result.getPath();
            List<Integer> steps = result.getStepMoves();
            int startY = 95;
            int rowGap = 32;

            for (int i = 0; i < path.size(); i++) {
                int cyl = path.get(i);
                int x = leftMargin + (cyl * lineWidth) / MAX_LIMIT;
                int y = startY + (i * rowGap);

                if (i > 0) {
                    int prevCyl = path.get(i - 1);
                    int prevX = leftMargin + (prevCyl * lineWidth) / MAX_LIMIT;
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