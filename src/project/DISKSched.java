package project;

import java.util.List;

public interface DISKSched {
	    String getName();
	    DiskResult schedule(int head, int diskSize, boolean movingRight, List<Integer> requests);
}
