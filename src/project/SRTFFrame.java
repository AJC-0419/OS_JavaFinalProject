package project;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/*
 * SRTF module - all SRTF classes combined in one file (MainUI is separate).
 * Classes in this file:
 *   SRTFFrame, SRTFResultFrame, SRTFScheduler, CPUScheduler,
 *   ScheduleResult, ProcessInfo, GanttBlock, SRTFTest
 * Only SRTFFrame is public because Java allows one public class per file.
 */

/**
 * Input screen of the SRTF module. Uses the same layout as Algo1 in MainUI
 * (header row, one row of text fields per process, submit panel, scroll pane).
 * All computation is done by SRTFScheduler; results are shown in SRTFResultFrame.
 * Owner: Karl Johann Trillana
 */
public class SRTFFrame {

    // Input limits used by the validation
    private static final int MAX_PID = 9999;
    private static final int MAX_ARRIVAL = 10000;
    private static final int MAX_BURST = 1000;

    private JFrame f;
    private JPanel mainPanel, headerPanel, submitPanel;
    private JPanel[] rows;
    private JLabel l1, l2, l3;
    private JTextField[] pid, at, bt;
    private JButton b1, bReset;
    private int n;
    private final CPUScheduler scheduler = new SRTFScheduler();

    public SRTFFrame(int n) {
        this.n = n;
        f = new JFrame("Process Details - SRTF");
        mainPanel = new JPanel(new GridLayout(n + 2, 1));
        headerPanel = new JPanel(new GridLayout(1, 3));
        submitPanel = new JPanel();
        l1 = new JLabel("PID", SwingConstants.CENTER);
        l2 = new JLabel("Arrival Time", SwingConstants.CENTER);
        l3 = new JLabel("Burst Time", SwingConstants.CENTER);
        b1 = new JButton("Submit");
        bReset = new JButton("Reset");
        rows = new JPanel[n];
        pid = new JTextField[n];
        at = new JTextField[n];
        bt = new JTextField[n];
        for (int i = 0; i < n; i++) {
            rows[i] = new JPanel(new GridLayout(1, 3, 5, 5));
            pid[i] = new JTextField(8);
            at[i] = new JTextField(8);
            bt[i] = new JTextField(8);
            rows[i].add(pid[i]);
            rows[i].add(at[i]);
            rows[i].add(bt[i]);
        }

        b1.addActionListener(e -> {
            List<ProcessInfo> list = readAndValidate();
            if (list == null) return; // error message already shown
            ScheduleResult result = scheduler.schedule(list);
            SRTFResultFrame out = new SRTFResultFrame(result);
            out.startResult();
        });
        bReset.addActionListener(e -> resetFields());
    }

    public void startSRTF() {
        f.setLocationRelativeTo(null);
        headerPanel.add(l1);
        headerPanel.add(l2);
        headerPanel.add(l3);
        mainPanel.add(headerPanel);
        for (int i = 0; i < n; i++) {
            mainPanel.add(rows[i]);
        }
        submitPanel.add(b1);
        submitPanel.add(bReset);
        mainPanel.add(submitPanel);
        f.add(new JScrollPane(mainPanel));
        f.setSize(450, 400);
        f.setLocationRelativeTo(null);
        f.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        f.setVisible(true);
    }

    // ---------------------------------------------------------------- actions

    private void resetFields() {
        for (int i = 0; i < n; i++) {
            pid[i].setText("");
            at[i].setText("");
            bt[i].setText("");
        }
    }

    // ------------------------------------------------------------- validation

    /** Returns the list of processes, or null after showing an error message. */
    private List<ProcessInfo> readAndValidate() {
        List<ProcessInfo> list = new ArrayList<>();
        Set<Integer> usedPids = new HashSet<>();

        for (int i = 0; i < n; i++) {
            int row = i + 1;
            String sPid = pid[i].getText().trim();
            String sAt = at[i].getText().trim();
            String sBt = bt[i].getText().trim();

            if (sPid.isEmpty() || sAt.isEmpty() || sBt.isEmpty()) {
                return error("Row " + row + " is incomplete. Fill in PID, Arrival Time and Burst Time.");
            }
            Integer p = parseInt(sPid), a = parseInt(sAt), b = parseInt(sBt);
            if (p == null) return error("Row " + row + ": PID must be a whole number.");
            if (a == null) return error("Row " + row + ": Arrival Time must be a whole number.");
            if (b == null) return error("Row " + row + ": Burst Time must be a whole number.");

            if (p < 1 || p > MAX_PID)
                return error("Row " + row + ": PID must be from 1 to " + MAX_PID + ".");
            if (a < 0 || a > MAX_ARRIVAL)
                return error("Row " + row + ": Arrival Time must be from 0 to " + MAX_ARRIVAL + " (no negatives).");
            if (b < 1 || b > MAX_BURST)
                return error("Row " + row + ": Burst Time must be from 1 to " + MAX_BURST + ".");
            if (!usedPids.add(p))
                return error("Row " + row + ": PID " + p + " is already used. PIDs must be unique.");

            list.add(new ProcessInfo(p, a, b));
        }
        return list;
    }

    private Integer parseInt(String s) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private List<ProcessInfo> error(String message) {
        JOptionPane.showMessageDialog(f, message, "Invalid", JOptionPane.ERROR_MESSAGE);
        return null;
    }

    // ------------------------------------------------------- standalone test

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SRTFFrame(10).startSRTF());
    }
}

/**
 * Output screen of the SRTF module: Gantt chart on a time scale (with idle),
 * per-process table, averages, CPU utilization and throughput.
 * Owner: Karl Johann Trillana
 */
class SRTFResultFrame {
    private JFrame f;
    private JPanel buttonPanel;
    private GanttPanel ganttPanel;
    private JTable resultTable;
    private DefaultTableModel resultModel;
    private JLabel summary;
    private JButton close;
    private ScheduleResult result;

    public SRTFResultFrame(ScheduleResult result) {
        this.result = result;
        f = new JFrame("SRTF Results");
        buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        ganttPanel = new GanttPanel(result.getGantt(), result.getTotalTime());
        resultModel = new DefaultTableModel(
                new String[]{"PID", "Arrival", "Burst", "Completion", "Turnaround", "Waiting", "Response"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        resultTable = new JTable(resultModel);
        resultTable.setRowHeight(22);
        summary = new JLabel();
        summary.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        close = new JButton("Close");
        close.addActionListener(e -> f.dispose());
    }

    public void startResult() {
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

    /** Draws the Gantt chart on a time scale, including idle intervals. */
    private static class GanttPanel extends JPanel {
        private static final int UNIT = 30;   // pixels per time unit
        private static final int MARGIN = 20;
        private static final int BAR_Y = 15;
        private static final int BAR_H = 45;

        private final List<GanttBlock> blocks;

        GanttPanel(List<GanttBlock> blocks, int totalTime) {
            this.blocks = blocks;
            setPreferredSize(new Dimension(MARGIN * 2 + totalTime * UNIT, 90));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (blocks == null || blocks.isEmpty()) return;

            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
            FontMetrics fm = g2.getFontMetrics();

            for (GanttBlock b : blocks) {
                int x = MARGIN + b.getStart() * UNIT;
                int w = (b.getEnd() - b.getStart()) * UNIT;

                g2.setColor(b.isIdle() ? new Color(215, 215, 215)
                        : Color.getHSBColor((b.getPid() * 0.137f) % 1f, 0.35f, 0.97f));
                g2.fillRect(x, BAR_Y, w, BAR_H);
                g2.setColor(Color.BLACK);
                g2.drawRect(x, BAR_Y, w, BAR_H);

                String label = b.isIdle() ? "Idle" : "P" + b.getPid();
                if (fm.stringWidth(label) < w - 2) {
                    g2.drawString(label, x + (w - fm.stringWidth(label)) / 2,
                            BAR_Y + (BAR_H + fm.getAscent()) / 2 - 2);
                }
                String t = String.valueOf(b.getStart());
                g2.drawString(t, x - fm.stringWidth(t) / 2, BAR_Y + BAR_H + 16);
            }
            GanttBlock last = blocks.get(blocks.size() - 1);
            String endMark = String.valueOf(last.getEnd());
            int endX = MARGIN + last.getEnd() * UNIT;
            g2.drawString(endMark, endX - fm.stringWidth(endMark) / 2, BAR_Y + BAR_H + 16);
        }
    }
}

/**
 * Shortest Remaining Time First (SRTF) - preemptive CPU scheduling.
 * Owner: Karl Johann Trillana
 *
 * Conventions (project guide, section 4.3):
 *  - time starts at 0 in whole units; context switch time is 0
 *  - if no process is ready, the CPU is idle and the idle interval is recorded
 *  - SRTF preempts only if a process has STRICTLY less remaining time
 *    than the running process
 *  - ties (remaining time): earlier arrival first, then lower PID
 *
 * The simulation advances one time unit at a time, so every arrival and
 * preemption decision is checked at each unit.
 */
class SRTFScheduler implements CPUScheduler {

    @Override
    public String getName() {
        return "Shortest Remaining Time First (SRTF)";
    }

    @Override
    public ScheduleResult schedule(List<ProcessInfo> input) {
        // Work on copies so the caller's data stays untouched
        List<ProcessInfo> procs = new ArrayList<>();
        for (ProcessInfo p : input) procs.add(p.copy());

        List<GanttBlock> gantt = new ArrayList<>();
        int total = procs.size();
        int finished = 0;
        int time = 0;
        ProcessInfo running = null;

        while (finished < total) {
            ProcessInfo best = pickShortest(procs, time);

            if (best == null) {
                // Nothing has arrived yet (or all arrived ones are done): CPU idle
                running = null;
                addToGantt(gantt, GanttBlock.IDLE, time);
                time++;
                continue;
            }

            // Keep the running process unless the candidate is strictly shorter
            if (running != null && running.getRemainingTime() > 0
                    && best.getRemainingTime() >= running.getRemainingTime()) {
                best = running;
            }
            running = best;

            if (running.getFirstStartTime() < 0) {
                running.setFirstStartTime(time); // used for response time
            }

            running.runOneUnit();
            addToGantt(gantt, running.getPid(), time);
            time++;

            if (running.getRemainingTime() == 0) {
                running.setCompletionTime(time);
                finished++;
                running = null;
            }
        }
        return new ScheduleResult(procs, gantt);
    }

    /**
     * Among arrived, unfinished processes returns the one with the least
     * remaining time (tie: earlier arrival, then lower PID). Null if none.
     */
    private ProcessInfo pickShortest(List<ProcessInfo> procs, int time) {
        ProcessInfo best = null;
        for (ProcessInfo p : procs) {
            if (p.getArrivalTime() > time || p.getRemainingTime() == 0) continue;
            if (best == null || isBetter(p, best)) best = p;
        }
        return best;
    }

    private boolean isBetter(ProcessInfo a, ProcessInfo b) {
        if (a.getRemainingTime() != b.getRemainingTime())
            return a.getRemainingTime() < b.getRemainingTime();
        if (a.getArrivalTime() != b.getArrivalTime())
            return a.getArrivalTime() < b.getArrivalTime();
        return a.getPid() < b.getPid();
    }

    /** Adds one time unit to the Gantt chart, merging with the previous block if same. */
    private void addToGantt(List<GanttBlock> gantt, int pid, int time) {
        if (!gantt.isEmpty()) {
            GanttBlock last = gantt.get(gantt.size() - 1);
            if (last.getPid() == pid && last.getEnd() == time) {
                last.setEnd(time + 1);
                return;
            }
        }
        gantt.add(new GanttBlock(pid, time, time + 1));
    }
}

/**
 * Shared interface for all CPU scheduling modules (SJF, SRTF, ...).
 * Keeps algorithm logic separate from the user interface.
 */
interface CPUScheduler {
    String getName();

    /** Computes the schedule. Must not modify the input list. */
    ScheduleResult schedule(List<ProcessInfo> processes);
}

/**
 * Output of a CPU scheduler: Gantt chart, per-process results and the averages.
 * Owner: Karl Johann Trillana (SRTF module)
 */
class ScheduleResult {
    private final List<ProcessInfo> processes;
    private final List<GanttBlock> gantt;
    private final int totalTime;
    private final int busyTime;
    private final double avgWaiting, avgTurnaround, avgResponse;

    public ScheduleResult(List<ProcessInfo> processes, List<GanttBlock> gantt) {
        this.processes = processes;
        this.gantt = gantt;

        int total = 0;
        int busy = 0;
        for (GanttBlock b : gantt) {
            total = Math.max(total, b.getEnd());
            if (!b.isIdle()) busy += b.getEnd() - b.getStart();
        }
        this.totalTime = total;
        this.busyTime = busy;

        double w = 0, t = 0, r = 0;
        for (ProcessInfo p : processes) {
            w += p.getWaitingTime();
            t += p.getTurnaroundTime();
            r += p.getResponseTime();
        }
        int n = processes.size();
        this.avgWaiting = n == 0 ? 0 : w / n;
        this.avgTurnaround = n == 0 ? 0 : t / n;
        this.avgResponse = n == 0 ? 0 : r / n;
    }

    public List<ProcessInfo> getProcesses() { return processes; }
    public List<GanttBlock> getGantt() { return gantt; }
    public int getTotalTime() { return totalTime; }
    public int getBusyTime() { return busyTime; }
    public double getAvgWaiting() { return avgWaiting; }
    public double getAvgTurnaround() { return avgTurnaround; }
    public double getAvgResponse() { return avgResponse; }

    /** Utilization = busy time / total time x 100 */
    public double getCpuUtilization() {
        return totalTime == 0 ? 0 : (busyTime * 100.0) / totalTime;
    }

    /** Throughput = processes / total time */
    public double getThroughput() {
        return totalTime == 0 ? 0 : (double) processes.size() / totalTime;
    }
}

/**
 * Holds the input values and the computed results of one process.
 * Owner: Karl Johann Trillana (SRTF module)
 */
class ProcessInfo {
    private final int pid;
    private final int arrivalTime;
    private final int burstTime;
    private int remainingTime;
    private int firstStartTime = -1;
    private int completionTime;

    public ProcessInfo(int pid, int arrivalTime, int burstTime) {
        this.pid = pid;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.remainingTime = burstTime;
    }

    /** Fresh copy so a scheduler never changes the caller's data. */
    public ProcessInfo copy() {
        return new ProcessInfo(pid, arrivalTime, burstTime);
    }

    public int getPid() { return pid; }
    public int getArrivalTime() { return arrivalTime; }
    public int getBurstTime() { return burstTime; }
    public int getRemainingTime() { return remainingTime; }
    public int getFirstStartTime() { return firstStartTime; }
    public int getCompletionTime() { return completionTime; }

    public void setFirstStartTime(int t) { this.firstStartTime = t; }
    public void setCompletionTime(int t) { this.completionTime = t; }

    /** Runs the process for one time unit. */
    public void runOneUnit() { remainingTime--; }

    // Formulas from section 4.3 of the project guide
    public int getTurnaroundTime() { return completionTime - arrivalTime; }
    public int getWaitingTime() { return getTurnaroundTime() - burstTime; }
    public int getResponseTime() { return firstStartTime - arrivalTime; }
}

/**
 * One slice of the Gantt chart: a process (or idle) running from start to end.
 * Owner: Karl Johann Trillana (SRTF module)
 */
class GanttBlock {
    public static final int IDLE = -1;

    private final int pid;
    private final int start;
    private int end;

    public GanttBlock(int pid, int start, int end) {
        this.pid = pid;
        this.start = start;
        this.end = end;
    }

    public int getPid() { return pid; }
    public int getStart() { return start; }
    public int getEnd() { return end; }
    public void setEnd(int end) { this.end = end; }
    public boolean isIdle() { return pid == IDLE; }
}

/** Console check of SRTFScheduler against hand-solved answers. (testing only, not part of the GUI) */
class SRTFTest {
    public static void main(String[] args) {
        List<ProcessInfo> in = Arrays.asList(
            new ProcessInfo(1, 0, 8), new ProcessInfo(2, 1, 4),
            new ProcessInfo(3, 2, 9), new ProcessInfo(4, 3, 5));
        print(new SRTFScheduler().schedule(in));
        System.out.println("--- idle + tie case ---");
        in = Arrays.asList(new ProcessInfo(1, 2, 3), new ProcessInfo(2, 2, 3), new ProcessInfo(3, 10, 2));
        print(new SRTFScheduler().schedule(in));
    }
    static void print(ScheduleResult r) {
        for (GanttBlock b : r.getGantt())
            System.out.print("[" + b.getStart() + (b.isIdle() ? " Idle " : " P" + b.getPid() + " ") + b.getEnd() + "] ");
        System.out.println();
        for (ProcessInfo p : r.getProcesses())
            System.out.println("P" + p.getPid() + " CT=" + p.getCompletionTime() + " TAT=" + p.getTurnaroundTime()
                + " WT=" + p.getWaitingTime() + " RT=" + p.getResponseTime());
        System.out.printf("avgWT=%.2f avgTAT=%.2f avgRT=%.2f util=%.2f%% thr=%.4f%n",
            r.getAvgWaiting(), r.getAvgTurnaround(), r.getAvgResponse(), r.getCpuUtilization(), r.getThroughput());
    }
}
