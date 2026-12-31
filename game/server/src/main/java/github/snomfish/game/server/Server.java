package github.snomfish.game.server;

import github.snomfish.game.protocol.Packet;
import java.io.ObjectInputStream;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {
    public static void main(String[] args) throws Exception {
        try (ServerSocket server = new ServerSocket(5555);
             Socket client = server.accept();
             ObjectInputStream in = new ObjectInputStream(client.getInputStream())) {

            Packet packet = (Packet) in.readObject();
            System.out.println(packet.message());
        }
    }
}
