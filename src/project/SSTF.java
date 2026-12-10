package project;

import java.util.ArrayList;
import java.util.List;

public class SSTF implements DISKSched {

    public static final int MAX_LIMIT = 500;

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
        new DISKSchedUI("SSTF Disk Scheduling", result, MAX_LIMIT).show();
    }
}