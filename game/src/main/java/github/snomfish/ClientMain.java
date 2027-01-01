package github.snomfish;

import github.snomfish.client.Client;
import github.snomfish.protocol.packet.common.MessagePacket;

public class ClientMain {
	public static void main(String[] args) {
		
		Client client = new Client();
		client.connect("127.0.0.1", 5555);
		client.sendToServer(new MessagePacket("test message"));
		client.disconnect();
	}
}
