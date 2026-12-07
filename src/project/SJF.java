package project;

import java.util.ArrayList;
import java.util.List;

public class SJF implements CPUSched {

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
        return ProcessInfo.comparePid(a.getPid(), b.getPid()) < 0;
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
}
