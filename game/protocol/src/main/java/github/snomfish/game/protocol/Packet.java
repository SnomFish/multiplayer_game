package github.snomfish.game.protocol;

import java.io.Serializable;

public record Packet (String message) implements Serializable {}
