package github.snomfish.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class Server {


	private final int PORT;
    private volatile boolean isRunning;

	private ServerSocket serverSocket;
	private Thread acceptThread;
    private Thread gameThread;

	private final AtomicInteger nextClientId;
	private final Map<Integer, ClientSession> clients;

    
	public Server(int PORT) {
		this.PORT = PORT;
		this.isRunning = false;

		this.nextClientId = new AtomicInteger(0);
		this.clients = new ConcurrentHashMap<>();
	}


	public void init() {
		if (isRunning) return;

		try {
            serverSocket = new ServerSocket(PORT);

            isRunning = true;
			acceptThread = new Thread(this::acceptLoop, "accept-loop");
            gameThread = new Thread(this::gameLoop, "game-loop");
			acceptThread.start();
			gameThread.start();

        } catch (Exception e) {
            if (isRunning) {
                e.printStackTrace();
            }
        }
	}

	
	private void acceptLoop() {
		System.out.println("accepting client connections");
		while (isRunning) {
			try {
				Socket clientSocket = serverSocket.accept();
				addClient(clientSocket);
			
			} 
			catch (Exception e) {
				e.printStackTrace();
			}
		}
	}
	private void gameLoop() {
		while (isRunning) {

		}
	}


	public void shutdown() {
		System.out.println("shutting down server");
		isRunning = false;

        if (serverSocket != null && !serverSocket.isClosed()) {
            try {
                serverSocket.close(); // unblocks acceptLoop()
            } catch (IOException ignored) {
            }
        }

        for (Integer id : clients.keySet()) {
            removeClient(id);
        }
	}


	public int addClient(Socket socket) {
		int id = nextClientId.getAndIncrement();
		ClientSession client = new ClientSession(socket);
        clients.put(id, client);
		System.out.println("client [" + id + "] connected");
		client.init();
        return id;
	}


	public void removeClient(Integer clientId) {
		ClientSession client = clients.remove(clientId);
		Socket socket = client.socket();
		System.out.println("client [" + clientId + "] connected");
		if (socket != null) {
			try {
				socket.close();
			} catch (Exception ignored) {
			}
		}
	}
}
