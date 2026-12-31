package github.snomfish.protocol.packets.common;

import java.io.Serializable;

public record Message(String message) implements Serializable {}
