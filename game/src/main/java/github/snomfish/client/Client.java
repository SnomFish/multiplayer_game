package github.snomfish.client;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.net.Socket;

public class Client {


	private Socket socket;
	private ObjectOutputStream out;
	private ObjectInputStream in;


    public Client() {}


    public void connect(
		String ip,	
		int port
	) {
		try {
        	disconnect();
        	this.socket = new Socket(ip, port);
			this.out = new ObjectOutputStream(socket.getOutputStream());
    		this.out.flush();
    		this.in = new ObjectInputStream(socket.getInputStream());

		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	

	public void sendToServer(Serializable packet) throws IOException {
		out.writeObject(packet);
		out.flush();
	}


    public void disconnect() {
        if (socket != null) {
            try {
                socket.close();
            } catch (IOException ignored) {
            } finally {
                socket = null;
            }
        }
    }
}
