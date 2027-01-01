package github.snomfish.log;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class Logger {
	

	private final List<Log> logs;
	private boolean printIncomingLogs = true;


	public Logger() {
		this.logs = new ArrayList<>();
	}


	public Logger(
		boolean printIncomingLogs
	) {
		this.logs = new ArrayList<>();
		this.printIncomingLogs = printIncomingLogs;
	}


	// settings
	public void setPrintIncomingLogs(boolean bool) {
		this.printIncomingLogs = bool;
	}


	public List<String> getLogMessages() {
		return logs.stream().map(Log::toString).toList();
	}


	public void log(String source, String message) {
		Log log = new Log(Instant.now(), source, message);
		if (printIncomingLogs) System.out.println(log);
		this.logs.add(log);
	}
	public void logWarning(String source, String message) {
		Log log = new Log(Instant.now(), source, "WARNING "+message);
		if (printIncomingLogs) System.out.println(log);
		this.logs.add(log);
	}
}
