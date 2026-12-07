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

public class SJF implements CPUSched {

    private JFrame f;
    private JPanel buttonPanel;
    private GanttPanel ganttPanel;
    private JTable resultTable;
    private DefaultTableModel resultModel;
    private JLabel summary;
    private JButton close;
    private ScheduleResult result;

    public SJF() {
    }

    public SJF(ScheduleResult result) {
        this.result = result;
        f = new JFrame("SJF Results");
        buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        ganttPanel = new GanttPanel(result.getGantt());
        resultModel = new DefaultTableModel(
                new String[]{"PID", "Arrival", "Burst", "Completion", "Turnaround", "Waiting", "Response"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        resultTable = new JTable(resultModel);
        resultTable.setRowHeight(22);
        summary = new JLabel();
        summary.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        close = new JButton("Close");
        close.addActionListener(e -> f.dispose());
    }

    @Override
    public String getName() {
        return "Shortest Job First (SJF)";
    }

    @Override
    public ScheduleResult schedule(List<ProcessInfo> input) {
        List<ProcessInfo> procs = new ArrayList<>();
        for (ProcessInfo p : input) {
            procs.add(p.copy());
        }

        List<GanttBlock> gantt = new ArrayList<>();
        int total = procs.size();
        int finished = 0;
        int time = 0;

        while (finished < total) {
            ProcessInfo best = pickShortest(procs, time);

            if (best == null) {
                int nextArrival = findNextArrival(procs);
                gantt.add(new GanttBlock(GanttBlock.IDLE, time, nextArrival));
                time = nextArrival;
                continue;
            }

            best.setFirstStartTime(time);
            int end = time + best.getBurstTime();
            for (int i = 0; i < best.getBurstTime(); i++) {
                best.runOneUnit();
            }
            best.setCompletionTime(end);
            gantt.add(new GanttBlock(best.getPid(), time, end));
            time = end;
            finished++;
        }

        return new ScheduleResult(procs, gantt);
    }

    private ProcessInfo pickShortest(List<ProcessInfo> procs, int time) {
        ProcessInfo best = null;
        for (ProcessInfo p : procs) {
            if (p.getArrivalTime() > time || p.getRemainingTime() == 0) {
                continue;
            }
            if (best == null || isBetter(p, best)) {
                best = p;
            }
        }
        return best;
    }

    private boolean isBetter(ProcessInfo a, ProcessInfo b) {
        if (a.getBurstTime() != b.getBurstTime()) {
            return a.getBurstTime() < b.getBurstTime();
        }
        if (a.getArrivalTime() != b.getArrivalTime()) {
            return a.getArrivalTime() < b.getArrivalTime();
        }
        return a.getPid() < b.getPid();
    }

    private int findNextArrival(List<ProcessInfo> procs) {
        int next = Integer.MAX_VALUE;
        for (ProcessInfo p : procs) {
            if (p.getRemainingTime() > 0 && p.getArrivalTime() < next) {
                next = p.getArrivalTime();
            }
        }
        return next;
    }

    public void startResult() {
        if (f == null || result == null) {
            return;
        }

        List<ProcessInfo> sorted = new ArrayList<>(result.getProcesses());
        sorted.sort((a, b) -> Integer.compare(a.getPid(), b.getPid()));
        for (ProcessInfo p : sorted) {
            resultModel.addRow(new Object[]{
                p.getPid(), p.getArrivalTime(), p.getBurstTime(), p.getCompletionTime(),
                p.getTurnaroundTime(), p.getWaitingTime(), p.getResponseTime()
            });
        }

        summary.setText(String.format(
            "<html>Average Waiting Time: <b>%.2f</b> &nbsp;|&nbsp; Average Turnaround Time: <b>%.2f</b>"
            + " &nbsp;|&nbsp; Average Response Time: <b>%.2f</b><br>"
            + "CPU Utilization: <b>%.2f%%</b> &nbsp;|&nbsp; Throughput: <b>%.4f</b> processes/unit"
            + " &nbsp;|&nbsp; Total Time: <b>%d</b></html>",
            result.getAvgWaiting(), result.getAvgTurnaround(), result.getAvgResponse(),
            result.getCpuUtilization(), result.getThroughput(), result.getTotalTime()));

        JScrollPane ganttScroll = new JScrollPane(ganttPanel,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        ganttScroll.setBorder(BorderFactory.createTitledBorder("Gantt Chart"));
        ganttScroll.setPreferredSize(new Dimension(700, 130));

        JScrollPane tableScroll = new JScrollPane(resultTable);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Results per Process"));

        buttonPanel.add(close);
        JPanel south = new JPanel(new BorderLayout());
        south.add(summary, BorderLayout.CENTER);
        south.add(buttonPanel, BorderLayout.SOUTH);

        f.setLayout(new BorderLayout());
        f.add(ganttScroll, BorderLayout.NORTH);
        f.add(tableScroll, BorderLayout.CENTER);
        f.add(south, BorderLayout.SOUTH);
        f.setSize(740, 560);
        f.setLocationRelativeTo(null);
        f.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        f.setVisible(true);
    }

    private class GanttPanel extends JPanel {
        private static final int CELL_W = 65;
        private static final int MARGIN = 20;
        private static final int BAR_Y = 15;
        private static final int BAR_H = 45;

        private final List<GanttBlock> blocks;

        GanttPanel(List<GanttBlock> blocks) {
            this.blocks = blocks;
            int count = blocks == null ? 0 : blocks.size();
            setPreferredSize(new Dimension(MARGIN * 2 + count * CELL_W, 90));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (blocks == null || blocks.isEmpty()) {
                return;
            }

            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
            FontMetrics fm = g2.getFontMetrics();

            for (int i = 0; i < blocks.size(); i++) {
                GanttBlock b = blocks.get(i);
                int x = MARGIN + i * CELL_W;

                g2.setColor(b.isIdle() ? new Color(215, 215, 215)
                        : Color.getHSBColor((b.getPid() * 0.137f) % 1f, 0.35f, 0.97f));
                g2.fillRect(x, BAR_Y, CELL_W, BAR_H);
                g2.setColor(Color.BLACK);
                g2.drawRect(x, BAR_Y, CELL_W, BAR_H);

                String label = b.isIdle() ? "Idle" : "P" + b.getPid();
                g2.drawString(label, x + (CELL_W - fm.stringWidth(label)) / 2,
                        BAR_Y + (BAR_H + fm.getAscent()) / 2 - 2);

                String startMark = String.valueOf(b.getStart());
                g2.drawString(startMark, x - fm.stringWidth(startMark) / 2, BAR_Y + BAR_H + 16);
            }

            GanttBlock last = blocks.get(blocks.size() - 1);
            String endMark = String.valueOf(last.getEnd());
            int endX = MARGIN + blocks.size() * CELL_W;
            g2.drawString(endMark, endX - fm.stringWidth(endMark) / 2, BAR_Y + BAR_H + 16);
        }
    }
}
