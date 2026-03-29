package ua.edu.znu.chat.server;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;

/**
 * Клас для обробки окремого клієнта у власному потоці.
 * Відповідає за прийом повідомлень, їх розсилку та підтримку списку користувачів.
 */
public class ClientHandler implements Runnable {

    /** Сокет клієнта */
    Socket sclientSocket;

    /** Список клієнтських сокетів */
    ArrayList clientSockets;

    /** Список імен користувачів */
    ArrayList usernames;

    /** Ім’я користувача */
    String username;

    /**
     * Конструктор, який ініціалізує клієнта та додає його до списку.
     * @param socket сокет клієнта
     * @param clientSockets список клієнтських сокетів
     * @param usersName список імен користувачів
     */
    ClientHandler(Socket socket, ArrayList clientSockets, ArrayList usersName) {
        this.sclientSocket = socket;
        this.clientSockets = clientSockets;
        this.usernames = usersName;
        try {
            DataInputStream dis = new DataInputStream(socket.getInputStream());
            username = dis.readUTF();
            clientSockets.add(socket);
            usersName.add(username);
            broadcastMessage("****** " + username + " Logged in at " + (new Date()) + " ******");
            broadcastUserList();
        } catch (Exception e) {
            System.err.println("MyThread constructor  " + e);
        }
    }

    /**
     * Основний метод потоку: слухає повідомлення від клієнта та розсилає їх іншим.
     */
    public void run() {
        String s1;
        try {
            DataInputStream dis = new DataInputStream(sclientSocket.getInputStream());
            do {
                s1 = dis.readUTF();
                if (s1.toLowerCase().equals(ChatServer.LOGOUT_COMMAND)) break;
//	System.out.println("received from "+s.getPort());
                broadcastMessage(username + " said: " + " : " + s1);
            }
            while (true);
            DataOutputStream tdos = new DataOutputStream(sclientSocket.getOutputStream());
            tdos.writeUTF(ChatServer.LOGOUT_COMMAND);
            tdos.flush();
            usernames.remove(username);
            broadcastMessage("****** " + username + " Logged out at " + (new Date()) + " ******");
            broadcastUserList();
            clientSockets.remove(sclientSocket);
            sclientSocket.close();

        } catch (Exception e) {
            System.out.println("MyThread Run" + e);
        }
    }

    /**
     * Розсилає оновлений список користувачів усім клієнтам.
     */
    public void broadcastUserList() {
        broadcastMessage(ChatServer.UPDATE_USERS_LIST + usernames.toString());

    }

    /**
     * Розсилає повідомлення усім клієнтам.
     * @param message текст повідомлення
     */
    public void broadcastMessage(String message) {
        Iterator i = clientSockets.iterator();
        while (i.hasNext()) {
            try {
                Socket temp = (Socket) i.next();
                DataOutputStream dos = new DataOutputStream(temp.getOutputStream());
                dos.writeUTF(message);
                dos.flush();
                //System.out.println("sent to : "+temp.getPort()+"  : "+ message);
            } catch (Exception e) {
                System.err.println("TellEveryOne " + e);
            }
        }
    }
}
