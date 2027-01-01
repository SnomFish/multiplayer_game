package github.snomfish.log;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class Logger {
	

	private List<Log> logs = new ArrayList<>();


	public Logger() {
		this.logs = new ArrayList<>();
	}


	public List<String> getLogMessages() {
		return logs.stream().map(Log::toString).toList();
	}


	public void log(String source, String message) {
		Log log = new Log(Instant.now(), source, message);
		System.out.println(log);
		this.logs.add(log);
	}
}
