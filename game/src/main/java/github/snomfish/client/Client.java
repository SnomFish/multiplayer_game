package github.snomfish.client;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.net.SocketException;

import github.snomfish.log.Logger;
import github.snomfish.protocol.packet.Packet;
import github.snomfish.protocol.packet.PacketId;
import github.snomfish.protocol.packet.common.MessageToClientPacket;
import github.snomfish.protocol.packet.common.MessageToServerPacket;
import github.snomfish.protocol.packet.common.StatusPacket;

public class Client {


	private Logger logger;
	private boolean isRunning;
	private Thread clientThread;

	private Socket socket;
	private ObjectOutputStream out;
	private ObjectInputStream in;


    public Client() {
		this.logger = new Logger(false);
		this.isRunning = false;
	}



	public void log(String message) {
		this.logger.log("client", message);
	}
	public void logWarning(String message) {
		this.logger.logWarning("client", message);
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

		log("started server");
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
					case MessageToClientPacket p -> handleMessagePacket(p);
					case StatusPacket p -> handleStatusPacket(p);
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
			log("sent " + packet.name() + " packet to server");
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


	public void sendMessage(String message) {
		MessageToServerPacket packet = new MessageToServerPacket(message);
		sendToServer(packet);
	}
	public void handleMessagePacket(MessageToClientPacket packet) {
		String senderName = packet.senderName();
		String message = packet.message();
		// this should not be a part of logs
		System.out.println(senderName + ": " + message);
	}


	public void handleStatusPacket(StatusPacket statusPacket) {
		PacketId packetId = statusPacket.packetId();
		switch (packetId) {
			case NAME_CHANGE	 -> handleStatus_NameChangePacket(statusPacket);
			default              -> logWarning("Unhandled status: " + packetId);
		}
	}
	public void handleStatus_NameChangePacket(StatusPacket packet) {
		int status = packet.status();
		switch (status) {
			case 0				-> log("successful name change");
			case 1				-> log("unsuccessful name chang");
			default				-> logWarning("unhandled status for name change: " + status);
		}
	}
}
