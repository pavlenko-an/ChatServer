package ua.edu.znu.chat.server;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;

/**
 * Клас для обробки окремого клієнта у власному потоці.
 * Відповідає за прийом повідомлень,
 * їх розсилку та підтримку списку користувачів.
 */
public class ClientHandler implements Runnable {
    /**
     * Сокет клієнта.
     */
    private Socket sclientSocket;

    /**
     * Список клієнтських сокетів.
     */
    private ArrayList<Socket> clientSockets;

    /**
     * Список імен користувачів.
     */
    private ArrayList<String> usernames;

    /**
     * Ім’я користувача.
     */
    private String username;

    /**
     * Конструктор, який ініціалізує клієнта та додає його до списку.
     *
     * @param newSocket        сокет клієнта
     * @param newClientSockets список клієнтських сокетів
     * @param newUsersName     список імен користувачів
     */
    ClientHandler(final Socket newSocket, final ArrayList newClientSockets,
                  final ArrayList newUsersName) {
        this.sclientSocket = newSocket;
        this.clientSockets = newClientSockets;
        this.usernames = newUsersName;
        try {
            DataInputStream dis =
                    new DataInputStream(newSocket.getInputStream());
            username = dis.readUTF();
            newClientSockets.add(newSocket);
            newUsersName.add(username);
            broadcastMessage("****** " + username
                    + " Logged in at " + (new Date()) + " ******");
            broadcastUserList();
        } catch (Exception e) {
            System.err.println("MyThread constructor  " + e);
        }
    }

    /**
     * Повертає сокет клієнта.
     *
     * @return сокет клієнта
     */
    public Socket getSclientSocket() {
        return sclientSocket;
    }

    /**
     * Встановлює сокет клієнта.
     *
     * @param newSclientSocket новий сокет клієнта
     */
    public void setSclientSocket(final Socket newSclientSocket) {
        this.sclientSocket = newSclientSocket;
    }

    /**
     * Повертає список клієнтських сокетів.
     *
     * @return список клієнтських сокетів
     */
    public ArrayList<Socket> getClientSockets() {
        return clientSockets;
    }

    /**
     * Встановлює список клієнтських сокетів.
     *
     * @param newClientSockets новий список клієнтських сокетів
     */
    public void setClientSockets(final ArrayList<Socket> newClientSockets) {
        this.clientSockets = newClientSockets;
    }

    /**
     * Повертає список імен користувачів.
     *
     * @return список імен користувачів
     */
    public ArrayList<String> getUsernames() {
        return usernames;
    }

    /**
     * Встановлює список імен користувачів.
     *
     * @param newUsernames новий список імен користувачів
     */
    public void setUsernames(final ArrayList<String> newUsernames) {
        this.usernames = newUsernames;
    }

    /**
     * Повертає ім’я користувача.
     *
     * @return ім’я користувача
     */
    public String getUsername() {
        return username;
    }

    /**
     * Встановлює ім’я користувача.
     *
     * @param newUsername нове ім’я користувача
     */
    public void setUsername(final String newUsername) {
        this.username = newUsername;
    }


    /**
     * Основний метод потоку: слухає повідомлення
     * від клієнта та розсилає їх іншим.
     */
    public void run() {
        String s1;
        try {
            DataInputStream dis =
                    new DataInputStream(sclientSocket.getInputStream());
            do {
                s1 = dis.readUTF();
                if (s1.toLowerCase().equals(ChatServer.LOGOUT_COMMAND)) {
                    break;
                }
                broadcastMessage(username + " said: " + " : " + s1);
            } while (true);
            DataOutputStream tdos =
                    new DataOutputStream(sclientSocket.getOutputStream());
            tdos.writeUTF(ChatServer.LOGOUT_COMMAND);
            tdos.flush();
            usernames.remove(username);
            broadcastMessage("****** " + username
                    + " Logged out at " + (new Date()) + " ******");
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
     *
     * @param message текст повідомлення
     */
    public void broadcastMessage(final String message) {
        Iterator i = clientSockets.iterator();
        while (i.hasNext()) {
            try {
                Socket temp = (Socket) i.next();
                DataOutputStream dos =
                        new DataOutputStream(temp.getOutputStream());
                dos.writeUTF(message);
                dos.flush();
            } catch (Exception e) {
                System.err.println("TellEveryOne " + e);
            }
        }
    }
}
