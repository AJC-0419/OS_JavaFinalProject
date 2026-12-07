package project;

import java.util.List;

public interface CPUSched {
    String getName();
    ScheduleResult schedule(List<ProcessInfo> processes);
}

class ScheduleResult {
    private final List<ProcessInfo> processes;
    private final List<GanttBlock> gantt;
    private final int totalTime;
    private final int busyTime;
    private final double avgWaiting;
    private final double avgTurnaround;
    private final double avgResponse;

    public ScheduleResult(List<ProcessInfo> processes, List<GanttBlock> gantt) {
        this.processes = processes;
        this.gantt = gantt;

        int total = 0;
        int busy = 0;
        for (GanttBlock b : gantt) {
            total = Math.max(total, b.getEnd());
            if (!b.isIdle()) {
                busy += b.getEnd() - b.getStart();
            }
        }
        this.totalTime = total;
        this.busyTime = busy;

        double waitingSum = 0;
        double turnaroundSum = 0;
        double responseSum = 0;
        for (ProcessInfo p : processes) {
            waitingSum += p.getWaitingTime();
            turnaroundSum += p.getTurnaroundTime();
            responseSum += p.getResponseTime();
        }

        int n = processes.size();
        this.avgWaiting = n == 0 ? 0 : waitingSum / n;
        this.avgTurnaround = n == 0 ? 0 : turnaroundSum / n;
        this.avgResponse = n == 0 ? 0 : responseSum / n;
    }

    public List<ProcessInfo> getProcesses() { return processes; }
    public List<GanttBlock> getGantt() { return gantt; }
    public int getTotalTime() { return totalTime; }
    public int getBusyTime() { return busyTime; }
    public double getAvgWaiting() { return avgWaiting; }
    public double getAvgTurnaround() { return avgTurnaround; }
    public double getAvgResponse() { return avgResponse; }

    public double getCpuUtilization() {
        return totalTime == 0 ? 0 : (busyTime * 100.0) / totalTime;
    }

    public double getThroughput() {
        return totalTime == 0 ? 0 : (double) processes.size() / totalTime;
    }
}

class ProcessInfo {
    private final String pid;
    private final int arrivalTime;
    private final int burstTime;
    private int remainingTime;
    private int firstStartTime = -1;
    private int completionTime;

    public ProcessInfo(String pid, int arrivalTime, int burstTime) {
        this.pid = pid;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.remainingTime = burstTime;
    }

    public static int comparePid(String a, String b) {
        int i = digitStart(a);
        int j = digitStart(b);
        int cmp = a.substring(0, i).compareToIgnoreCase(b.substring(0, j));
        if (cmp != 0) {
            return cmp;
        }
        if (i < a.length() && j < b.length()) {
            cmp = Long.compare(Long.parseLong(a.substring(i)), Long.parseLong(b.substring(j)));
            if (cmp != 0) {
                return cmp;
            }
        }
        return a.compareToIgnoreCase(b);
    }

    private static int digitStart(String s) {
        int i = s.length();
        while (i > 0 && Character.isDigit(s.charAt(i - 1))) {
            i--;
        }
        return i;
    }

    public ProcessInfo copy() { return new ProcessInfo(pid, arrivalTime, burstTime); }
    public String getPid() { return pid; }
    public int getArrivalTime() { return arrivalTime; }
    public int getBurstTime() { return burstTime; }
    public int getRemainingTime() { return remainingTime; }
    public int getFirstStartTime() { return firstStartTime; }
    public int getCompletionTime() { return completionTime; }
    public void setFirstStartTime(int t) { this.firstStartTime = t; }
    public void setCompletionTime(int t) { this.completionTime = t; }
    public void runOneUnit() { remainingTime--; }
    public void finish() { remainingTime = 0; }
    public int getTurnaroundTime() { return completionTime - arrivalTime; }
    public int getWaitingTime() { return getTurnaroundTime() - burstTime; }
    public int getResponseTime() { return firstStartTime - arrivalTime; }
}

class GanttBlock {
    public static final String IDLE = null;

    private final String pid;
    private final int start;
    private int end;

    public GanttBlock(String pid, int start, int end) {
        this.pid = pid;
        this.start = start;
        this.end = end;
    }

    public String getPid() { return pid; }
    public int getStart() { return start; }
    public int getEnd() { return end; }
    public void setEnd(int end) { this.end = end; }
    public boolean isIdle() { return pid == null; }
}
