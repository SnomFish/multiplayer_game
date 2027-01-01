package github.snomfish.protocol.packet.common;

import java.io.Serial;

import github.snomfish.protocol.packet.Packet;

public class MessagePacket extends Packet {


    @Serial
    private static final long serialVersionUID = 1L;
	private final String message;


	public MessagePacket(
		String message
	) {
		this.message = message;
	}


	public String message() {return message;}
}
