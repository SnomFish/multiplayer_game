package github.snomfish.protocol.packet.common;

import github.snomfish.protocol.packet.Packet;
import github.snomfish.protocol.packet.PacketId;

public class StatusPacket extends Packet {
	

	private final PacketId packetId;
	private final int status;
	private final String message;


	public StatusPacket(
		PacketId packetId,
		int status,
		String message
	) {
		this.packetId = packetId;
		this.status = status;
		this.message = message;
	}


	public String name() {return "status";}
	

	public PacketId packetId() {return packetId;}
	public int status() {return status;}
	public String message() {return message;}
}
