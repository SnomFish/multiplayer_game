package github.snomfish;

import github.snomfish.server.Server;

public class ServerMain {
	public static void main(String[] args) {
		System.out.println("Starting Server");

		Server server = new Server(5555);
		server.init();
	}
}
