package github.snomfish.client;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.net.SocketException;

import github.snomfish.log.Logger;
import github.snomfish.protocol.packet.Packet;
import github.snomfish.protocol.packet.common.MessagePacket;

public class Client {


	private Logger logger;
	private boolean isRunning;
	private Thread clientThread;

	private Socket socket;
	private ObjectOutputStream out;
	private ObjectInputStream in;


    public Client() {
		this.logger = new Logger();
		this.isRunning = false;
	}



	public void log(String message) {
		this.logger.log("client", message);
	}




    public void connect(
		String ip,	
		int port
	) {
		this.isRunning = true;

		try {
        	this.socket = new Socket(ip, port);
			this.out = new ObjectOutputStream(socket.getOutputStream());
    		this.out.flush();
    		this.in = new ObjectInputStream(socket.getInputStream());

		} catch (IOException e) {
			e.printStackTrace();
		}

		this.clientThread = new Thread(this::clientLoop, "clinet-loop");
		this.clientThread.start();
	}


	public void clientLoop() {
		while (isRunning) {
			try {
				Object obj = in.readObject();
				if (!(obj instanceof Packet packet)) {
					System.err.println("Unexpected object: " + obj);
					continue;
				}

				switch (packet) {
					case MessagePacket p -> handleMessagePacket(p);
					default              -> System.err.println("Unhandled packet: " + packet.getClass().getName());
				}

			} catch (EOFException | SocketException e) {
				break; // server closed connection or socket was shut down

			} catch (ClassNotFoundException e) {
				e.printStackTrace();
				break;

			} catch (IOException e) {
				if (isRunning) e.printStackTrace();
				break;

			}
		}
		disconnect();
	}


	public synchronized void sendToServer(Packet packet) {
		if (!isRunning || out == null || packet == null) return;
		
		try { 
			out.writeObject(packet); 
			out.flush();
			out.reset();
		} catch (IOException e)  {
			e.printStackTrace();
		}
	}


    public void disconnect() {
		if (socket == null && in == null && out == null) return;
        try { if (out 	!= null) out.close(); 	} catch (IOException ignored) {}
		try { if (in 	!= null) in.close(); 	} catch (IOException ignored) {}
		try { if (socket != null) socket.close(); } catch (IOException ignored) {}
		this.out = null;
		this.in = null;
		this.socket = null;
		log("disconnected from server");
    }


	public void handleMessagePacket(MessagePacket packet) {
		String message = packet.message();
		log("received message: \"" + message + "\"");
	}
}
