package github.snomfish.server;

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
import github.snomfish.protocol.packet.toClient.NameChangePacket;

public class ClientSession {


	private final int id;
	private final Server server;
	private final Socket socket;
	private final Logger logger;

	private boolean isRunning;
	private Thread sessionThread;

	private ObjectOutputStream out;
	private ObjectInputStream in;

	private String name;
	

	public ClientSession(
		int id,
		Server server,
		Socket socket,
		Logger logger
	) {
		this.id = id;
		this.server = server;
		this.socket = socket;
		this.logger = logger;
		this.isRunning = false;
		this.name = "client_" + id;
	}


	public void log(String message) {
		this.logger.log("client " + id + " session", message);
	}


	public void init() {
		this.isRunning = true;
		try {
			this.out = new ObjectOutputStream(socket.getOutputStream());
			this.out.flush();
			this.in = new ObjectInputStream(socket.getInputStream());
		} catch (IOException e ) {
			e.printStackTrace();
			close();
		}

		this.sessionThread = new Thread(this::sessionLoop, "client-session-loop");
		this.sessionThread.start();
	}




	public void sessionLoop() {
		while (isRunning) {
			try {
				Object obj = in.readObject();
				if (!(obj instanceof Packet packet)) {
					System.err.println("Unexpected object: " + obj);
					continue;
				}

				switch (packet) {
					case MessageToServerPacket p -> handleMessagePacket(p);
					default              -> System.err.println("Unhandled packet: " + packet.getClass().getName());
				}

			} catch (EOFException | SocketException e) {
				break; // client disconnected or socket was closed

			} catch (ClassNotFoundException e) {
				e.printStackTrace();
				break;

			} catch (IOException e) {
				if (isRunning) e.printStackTrace();
				break;

			}
		}
		close();
	}

	public synchronized void sendToClient(Packet packet) {
		if (!isRunning || out == null || packet == null) return;
		
		try { 
			out.writeObject(packet); 
			out.flush();
			out.reset();
			log("sent " + packet.name() + " packet to client");
		} catch (IOException e)  {
			e.printStackTrace();
			close();
		}
	}




	public synchronized void close() {
		if (!isRunning) return;
		isRunning = false;
		server.removeClient(id); // removes the client from the list

		try { if (out 	!= null) out.close(); 	} catch (IOException ignored) {}
		try { if (in 	!= null) in.close(); 	} catch (IOException ignored) {}
		try { if (socket != null) socket.close(); } catch (IOException ignored) {}
	}


	// getters
	public int id() {
		return id;
	}
	public Socket socket() {
		return socket;
	}


	public void handleMessagePacket(MessageToServerPacket toServerPacket) {
		String message = toServerPacket.message();
		MessageToClientPacket toClientPacket = new MessageToClientPacket(name, message);
		log("received and broadcasting message: \"" + message + "\"");
		server.broadcast(toClientPacket);
	}
	public void handleNameChangePacket(NameChangePacket packet) {
		String newName = packet.newName();
		//santitize
		this.name = newName;
		sendToClient(new StatusPacket(PacketId.NAME_CHANGE, 0, "name changed successfully"));
	}
}