package github.snomfish.protocol.packet.common;

import java.io.Serial;

import github.snomfish.protocol.packet.Packet;

public class MessageToServerPacket extends Packet {


    @Serial
    private static final long serialVersionUID = 1L;
	private final String message;


	public MessageToServerPacket(
		String message
	) {
		this.message = message;
	}


	public String name() {return "message";}


	public String message() {return message;}
}
