package github.snomfish;

import github.snomfish.client.Client;

public class ClientMain {
	public static void main(String[] args) {
		System.out.println("Starting Client");
		
		Client client = new Client();
		client.connect("127.0.0.1", 5555);
		client.disconnect();
	}
}
