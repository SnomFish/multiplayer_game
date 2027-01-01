package github.snomfish.log;

import java.time.Instant;

public record Log(
	Instant time,
	String source,
	String message


	// eventually have log tags for sorting by packets etc??
) {


	public String toString() {
		return "[" + time.toString() + "] [" + source + "]: " + message;
	}
}
