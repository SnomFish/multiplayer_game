package github.snomfish.protocol.packet.toClient;

import github.snomfish.protocol.packet.Packet;

public class NameChangePacket extends Packet {
	
	
	private final String newName;
	
	
	public NameChangePacket(
		String newName
	) {
		this.newName = newName;
	}


	public String name() {return "nameChange";}


	public String newName() {return newName;}
}
