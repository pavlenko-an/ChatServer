package ua.edu.znu.chat.server;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;

/**
 * Головний клас серверної частини чат-застосунку.
 * Відповідає за прийом клієнтів, створення потоків для їх обробки
 * та підтримку списку активних користувачів.
 */
public class ChatServer {
    /**
     * Порт для з’єднання.
     */
    public static final int SERVER_PORT = 10;

    /**
     * Службове повідомлення для оновлення списку користувачів.
     */
    public static final String UPDATE_USERS_LIST = "updateuserslist:";

    /**
     * Службове повідомлення для виходу користувача.
     */
    public static final String LOGOUT_COMMAND = "@@logoutme@@:";


    /**
     * Список активних клієнтських сокетів.
     */
    private ArrayList<Socket> clientSockets = new ArrayList<>();

    /**
     * Список імен користувачів.
     */
    private ArrayList<String> usernames = new ArrayList<>();

    /**
     * Серверний сокет.
     */
    private ServerSocket serverSocket;

    /**
     * Тимчасовий клієнтський сокет.
     */
    private Socket socket;


    /**
     * Конструктор, який запускає сервер та приймає нові підключення.
     */
    public ChatServer() {
        try {
            serverSocket = new ServerSocket(SERVER_PORT);
            System.out.println("Server Started " + serverSocket);
            while (true) {
                socket = serverSocket.accept();
                Runnable r =
                        new ClientHandler(socket, clientSockets, usernames);
                Thread t = new Thread(r);
                t.start();
            }
        } catch (Exception e) {
            System.err.println("Server constructor" + e);
        }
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
     * Повертає серверний сокет.
     *
     * @return серверний сокет
     */
    public ServerSocket getServerSocket() {
        return serverSocket;
    }

    /**
     * Встановлює серверний сокет.
     *
     * @param newServerSocket новий серверний сокет
     */
    public void setServerSocket(final ServerSocket newServerSocket) {
        this.serverSocket = newServerSocket;
    }

    /**
     * Повертає клієнтський сокет.
     *
     * @return клієнтський сокет
     */
    public Socket getSocket() {
        return socket;
    }

    /**
     * Встановлює клієнтський сокет.
     *
     * @param newSocket новий клієнтський сокет
     */
    public void setSocket(final Socket newSocket) {
        this.socket = newSocket;
    }

    /**
     * Точка входу для запуску серверної частини.
     *
     * @param args аргументи командного рядка
     */
    public static void main(final String[] args) {
        new ChatServer();
    }

}
