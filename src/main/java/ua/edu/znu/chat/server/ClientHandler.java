package ua.edu.znu.chat.server;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;

public class ClientHandler implements Runnable {
    Socket sclientSocket;
    ArrayList clientSockets;
    ArrayList usernames;
    String username;

    ClientHandler(Socket socket, ArrayList clientSocket, ArrayList usersName) {
        this.sclientSocket = socket;
        this.clientSockets = clientSocket;
        this.usernames = usersName;
        try {
            DataInputStream dis = new DataInputStream(socket.getInputStream());
            username = dis.readUTF();
            clientSocket.add(socket);
            usersName.add(username);
            tellEveryOne("****** " + username + " Logged in at " + (new Date()) + " ******");
            sendNewUserList();
        } catch (Exception e) {
            System.err.println("MyThread constructor  " + e);
        }
    }

    public void run() {
        String s1;
        try {
            DataInputStream dis = new DataInputStream(sclientSocket.getInputStream());
            do {
                s1 = dis.readUTF();
                if (s1.toLowerCase().equals(ChatServer.LOGOUT_COMMAND)) break;
//	System.out.println("received from "+s.getPort());
                tellEveryOne(username + " said: " + " : " + s1);
            }
            while (true);
            DataOutputStream tdos = new DataOutputStream(sclientSocket.getOutputStream());
            tdos.writeUTF(ChatServer.LOGOUT_COMMAND);
            tdos.flush();
            usernames.remove(username);
            tellEveryOne("****** " + username + " Logged out at " + (new Date()) + " ******");
            sendNewUserList();
            clientSockets.remove(sclientSocket);
            sclientSocket.close();

        } catch (Exception e) {
            System.out.println("MyThread Run" + e);
        }
    }

    /// /////////////////////
    public void sendNewUserList() {
        tellEveryOne(ChatServer.UPDATE_USERS_LIST + usernames.toString());

    }

    /// /////////////////////
    public void tellEveryOne(String s1) {
        Iterator i = clientSockets.iterator();
        while (i.hasNext()) {
            try {
                Socket temp = (Socket) i.next();
                DataOutputStream dos = new DataOutputStream(temp.getOutputStream());
                dos.writeUTF(s1);
                dos.flush();
                //System.out.println("sent to : "+temp.getPort()+"  : "+ s1);
            } catch (Exception e) {
                System.err.println("TellEveryOne " + e);
            }
        }
    }
}
