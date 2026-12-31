package github.snomfish.server;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;

public class ClientSession {
	

	private final Socket socket;
	private ObjectOutputStream out;
	private ObjectInputStream in;

	private boolean isRunning;
	private Thread readThread;


	public ClientSession(Socket socket) {
		this.socket = socket;
		this.isRunning = false;

		try {
			this.out = new ObjectOutputStream(socket.getOutputStream());
			this.out.flush();
			this.in = new ObjectInputStream(socket.getInputStream());
		} catch (IOException e) {
			e.printStackTrace();
		}
	}


	public Socket socket() {return socket;}


	public void init() {
		if (isRunning) return;

		try {
            isRunning = true;
            readThread = new Thread(this::readLoop, "read-loop");
			readThread.start();

        } catch (Exception e) {
            if (isRunning) {
                e.printStackTrace();
            }
        }
	}


	public void readLoop() {
		while (isRunning) {
			
		}
	}


	public void disconnect() {

	}
}
