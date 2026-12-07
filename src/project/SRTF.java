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
        int finished = 0;
        int time = 0;
        ProcessInfo running = null;

        while (finished < procs.size()) {
            ProcessInfo best = pickShortest(procs, time);

            if (best == null) {
                running = null;
                addToGantt(gantt, GanttBlock.IDLE, time);
                time++;
                continue;
            }

            if (running != null && best.getRemainingTime() >= running.getRemainingTime()) {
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
