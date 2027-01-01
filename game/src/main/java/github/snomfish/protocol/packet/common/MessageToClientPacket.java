package github.snomfish.protocol.packet.common;

import java.io.Serial;

import github.snomfish.protocol.packet.Packet;

public class MessageToClientPacket extends Packet {


    @Serial
    private static final long serialVersionUID = 1L;
	private final String senderName;
	private final String message;


	public MessageToClientPacket(
		String senderName,
		String message
	) {
		this.senderName = senderName;
		this.message = message;
	}


	public String name() {return "message";}


	public String senderName() {return senderName;}
	public String message() {return message;}
}
