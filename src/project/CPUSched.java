package project;

import java.util.List;

public interface CPUSched {
		String getName();
	    ScheduleResult schedule(List<ProcessInfo> processes);
}


