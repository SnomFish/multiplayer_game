package github.snomfish.server;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import github.snomfish.log.Logger;
import github.snomfish.protocol.packet.Packet;

public class Server {


	private final int PORT;
	private final Logger logger;
	private ServerSocket serverSocket;

    private volatile boolean isRunning;
	private Thread serverThread;

	private final AtomicInteger nextClientId;
	private final Map<Integer, ClientSession> clients;

    
	public Server(int PORT) {
		this.PORT = PORT;
		this.logger = new Logger();

		this.isRunning = false;

		this.nextClientId = new AtomicInteger(0);
		this.clients = new ConcurrentHashMap<>();
	}


	// starts the server
	public void init() {
		try {
			this.serverSocket = new ServerSocket(this.PORT);
		} catch (IOException e) {
			throw new UncheckedIOException("Failed to bind port " + this.PORT, e);
		}

		this.isRunning = true;
		this.serverThread = new Thread(this::serverLoop, "server-loop");
		this.serverThread.start();

		log("started server");
	}


	public void serverLoop() {
		while (isRunning) {
			try {
				Socket clientSocket = serverSocket.accept();
				addClient(clientSocket);


			} catch (IOException e) {
				if (!isRunning) break; // stops stack traces caused when the loop shutdowns
				e.printStackTrace();
			}
		}
	}

	public void broadcast(Packet packet) {
		for (ClientSession client : clients.values()) {
			client.sendToClient(packet);
		}
	}



	public void log(String message) {
		this.logger.log("server", message);
	}




	public void addClient(Socket socket) {
		int id = nextClientId.getAndIncrement();
		ClientSession client = new ClientSession(id, this, socket, logger);
		clients.put(id, client);
		log("Client " + id + " connected");
		client.init();
	}

	// called by client.close() and removes that client from the Map<>
	public void removeClient(int id) {
		ClientSession removed = clients.remove(id);
		if (removed != null) {
			log("Client " + id + " disconnected");
		}
	}

	// calls close on a specific client
	public void closeClient(int id) {
		ClientSession session = clients.get(id);
		if (session != null) {
			session.close();
		}
	}




	public void shutdown() {
		if (!this.isRunning) return;
		this.isRunning = false;

		try { if (serverSocket != null) { serverSocket.close(); }} catch (IOException ignored) {}

		clients.values().stream().toList().forEach(ClientSession::close);
		clients.clear();
	}
}
