package project;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ScrollPaneConstants;
import javax.swing.table.DefaultTableModel;

public class CPUSchedUI {

    private final String title;
    private final ScheduleResult result;

    public CPUSchedUI(String title, ScheduleResult result) {
        this.title = title;
        this.result = result;
    }

    public void startResult() {
        if (result == null) {
            return;
        }

        JFrame frame = new JFrame(title);

        DefaultTableModel model = new DefaultTableModel(
                new String[]{"PID", "Arrival", "Burst", "Completion", "Turnaround", "Waiting", "Response"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        List<ProcessInfo> sorted = new ArrayList<>(result.getProcesses());
        sorted.sort((a, b) -> ProcessInfo.comparePid(a.getPid(), b.getPid()));
        for (ProcessInfo p : sorted) {
            model.addRow(new Object[]{
                p.getPid(), p.getArrivalTime(), p.getBurstTime(), p.getCompletionTime(),
                p.getTurnaroundTime(), p.getWaitingTime(), p.getResponseTime()
            });
        }

        JTable table = new JTable(model);
        table.setRowHeight(22);

        JLabel summary = new JLabel(String.format(
            "<html>Average Waiting Time: <b>%.2f</b> &nbsp;|&nbsp; Average Turnaround Time: <b>%.2f</b>"
            + " &nbsp;|&nbsp; Average Response Time: <b>%.2f</b><br>"
            + "CPU Utilization: <b>%.2f%%</b> &nbsp;|&nbsp; Throughput: <b>%.4f</b> processes/unit"
            + " &nbsp;|&nbsp; Total Time: <b>%d</b></html>",
            result.getAvgWaiting(), result.getAvgTurnaround(), result.getAvgResponse(),
            result.getCpuUtilization(), result.getThroughput(), result.getTotalTime()));
        summary.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

        JButton close = new JButton("Close");
        close.addActionListener(e -> frame.dispose());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.add(close);

        JPanel south = new JPanel(new BorderLayout());
        south.add(summary, BorderLayout.CENTER);
        south.add(buttonPanel, BorderLayout.SOUTH);

        JScrollPane ganttScroll = new JScrollPane(new GanttPanel(result.getGantt()),
                ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        ganttScroll.setBorder(BorderFactory.createTitledBorder("Gantt Chart"));
        ganttScroll.setPreferredSize(new Dimension(700, 130));

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Results per Process"));

        frame.setLayout(new BorderLayout());
        frame.add(ganttScroll, BorderLayout.NORTH);
        frame.add(tableScroll, BorderLayout.CENTER);
        frame.add(south, BorderLayout.SOUTH);
        frame.setSize(740, 560);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setVisible(true);
    }

    private static class GanttPanel extends JPanel {
        private static final int MIN_CELL_W = 65;
        private static final int MARGIN = 20;
        private static final int BAR_Y = 15;
        private static final int BAR_H = 45;
        private static final Font LABEL_FONT = new Font(Font.SANS_SERIF, Font.PLAIN, 12);

        private final List<GanttBlock> blocks;
        private final int cellW;

        GanttPanel(List<GanttBlock> blocks) {
            this.blocks = blocks;
            int width = MIN_CELL_W;
            if (blocks != null) {
                FontMetrics fm = getFontMetrics(LABEL_FONT);
                for (GanttBlock b : blocks) {
                    String label = b.isIdle() ? "Idle" : b.getPid();
                    width = Math.max(width, fm.stringWidth(label) + 16);
                }
            }
            this.cellW = width;
            int count = blocks == null ? 0 : blocks.size();
            setPreferredSize(new Dimension(MARGIN * 2 + count * cellW, 90));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (blocks == null || blocks.isEmpty()) {
                return;
            }

            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setFont(LABEL_FONT);
            FontMetrics fm = g2.getFontMetrics();

            for (int i = 0; i < blocks.size(); i++) {
                GanttBlock b = blocks.get(i);
                int x = MARGIN + i * cellW;

                g2.setColor(b.isIdle() ? new Color(215, 215, 215)
                        : Color.getHSBColor(((b.getPid().hashCode() & 0x7fffffff) * 0.137f) % 1f, 0.35f, 0.97f));
                g2.fillRect(x, BAR_Y, cellW, BAR_H);
                g2.setColor(Color.BLACK);
                g2.drawRect(x, BAR_Y, cellW, BAR_H);

                String label = b.isIdle() ? "Idle" : b.getPid();
                g2.drawString(label, x + (cellW - fm.stringWidth(label)) / 2,
                        BAR_Y + (BAR_H + fm.getAscent()) / 2 - 2);

                String startMark = String.valueOf(b.getStart());
                g2.drawString(startMark, x - fm.stringWidth(startMark) / 2, BAR_Y + BAR_H + 16);
            }

            GanttBlock last = blocks.get(blocks.size() - 1);
            String endMark = String.valueOf(last.getEnd());
            int endX = MARGIN + blocks.size() * cellW;
            g2.drawString(endMark, endX - fm.stringWidth(endMark) / 2, BAR_Y + BAR_H + 16);
        }
    }
}
