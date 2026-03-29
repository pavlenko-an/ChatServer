package ua.edu.znu.chat.server;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;

public class ChatServer {

    ArrayList clientSockets = new ArrayList();
    ArrayList usernames = new ArrayList();
    ServerSocket serverSocket;
    Socket socket;

    public final static int SERVER_PORT = 10;
    public final static String UPDATE_USERS_LIST = "updateuserslist:";
    public final static String LOGOUT_COMMAND = "@@logoutme@@:";

    public ChatServer() {
        try {
            serverSocket = new ServerSocket(SERVER_PORT);
            System.out.println("Server Started " + serverSocket);
            while (true) {
                socket = serverSocket.accept();
                Runnable r = new ClientHandler(socket, clientSockets, usernames);
                Thread t = new Thread(r);
                t.start();
//	System.out.println("Total alive clients : "+ss.);
            }
        } catch (Exception e) {
            System.err.println("Server constructor" + e);
        }
    }

    public static void main(String[] args) {
        new ChatServer();
    }
}
