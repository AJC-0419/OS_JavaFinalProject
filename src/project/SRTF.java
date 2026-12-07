package project;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class SRTF implements CPUSched {

    @Override
    public String getName() {
        return "Shortest Remaining Time First (SRTF)";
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
        ProcessInfo running = null;

        while (finished < total) {
            ProcessInfo best = pickShortest(procs, time);

            if (best == null) {
                running = null;
                addToGantt(gantt, GanttBlock.IDLE, time);
                time++;
                continue;
            }

            if (running != null && running.getRemainingTime() > 0
                    && best.getRemainingTime() >= running.getRemainingTime()) {
                best = running;
            }
            running = best;

            if (running.getFirstStartTime() < 0) {
                running.setFirstStartTime(time);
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
        if (a.getRemainingTime() != b.getRemainingTime()) {
            return a.getRemainingTime() < b.getRemainingTime();
        }
        if (a.getArrivalTime() != b.getArrivalTime()) {
            return a.getArrivalTime() < b.getArrivalTime();
        }
        return ProcessInfo.comparePid(a.getPid(), b.getPid()) < 0;
    }

    private void addToGantt(List<GanttBlock> gantt, String pid, int time) {
        if (!gantt.isEmpty()) {
            GanttBlock last = gantt.get(gantt.size() - 1);
            if (Objects.equals(last.getPid(), pid) && last.getEnd() == time) {
                last.setEnd(time + 1);
                return;
            }
        }
        gantt.add(new GanttBlock(pid, time, time + 1));
    }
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

    public List<ProcessInfo> getProcesses() {
        return processes;
    }

    public List<GanttBlock> getGantt() {
        return gantt;
    }

    public int getTotalTime() {
        return totalTime;
    }

    public int getBusyTime() {
        return busyTime;
    }

    public double getAvgWaiting() {
        return avgWaiting;
    }

    public double getAvgTurnaround() {
        return avgTurnaround;
    }

    public double getAvgResponse() {
        return avgResponse;
    }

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
        int i = a.length();
        while (i > 0 && Character.isDigit(a.charAt(i - 1))) {
            i--;
        }
        int j = b.length();
        while (j > 0 && Character.isDigit(b.charAt(j - 1))) {
            j--;
        }
        String prefixA = a.substring(0, i);
        String prefixB = b.substring(0, j);
        int prefixCmp = prefixA.compareToIgnoreCase(prefixB);
        if (prefixCmp != 0) {
            return prefixCmp;
        }
        String numA = a.substring(i);
        String numB = b.substring(j);
        if (!numA.isEmpty() && !numB.isEmpty()) {
            String trimmedA = numA.replaceFirst("^0+(?!$)", "");
            String trimmedB = numB.replaceFirst("^0+(?!$)", "");
            if (trimmedA.length() != trimmedB.length()) {
                return Integer.compare(trimmedA.length(), trimmedB.length());
            }
            int cmp = trimmedA.compareTo(trimmedB);
            if (cmp != 0) {
                return cmp;
            }
        }
        return a.compareToIgnoreCase(b);
    }

    public ProcessInfo copy() {
        return new ProcessInfo(pid, arrivalTime, burstTime);
    }

    public String getPid() {
        return pid;
    }

    public int getArrivalTime() {
        return arrivalTime;
    }

    public int getBurstTime() {
        return burstTime;
    }

    public int getRemainingTime() {
        return remainingTime;
    }

    public int getFirstStartTime() {
        return firstStartTime;
    }

    public int getCompletionTime() {
        return completionTime;
    }

    public void setFirstStartTime(int t) {
        this.firstStartTime = t;
    }

    public void setCompletionTime(int t) {
        this.completionTime = t;
    }

    public void runOneUnit() {
        remainingTime--;
    }

    public int getTurnaroundTime() {
        return completionTime - arrivalTime;
    }

    public int getWaitingTime() {
        return getTurnaroundTime() - burstTime;
    }

    public int getResponseTime() {
        return firstStartTime - arrivalTime;
    }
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

    public String getPid() {
        return pid;
    }

    public int getStart() {
        return start;
    }

    public int getEnd() {
        return end;
    }

    public void setEnd(int end) {
        this.end = end;
    }

    public boolean isIdle() {
        return pid == null;
    }
}
