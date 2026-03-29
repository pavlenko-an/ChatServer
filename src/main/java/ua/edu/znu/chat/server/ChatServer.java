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
     * Список активних клієнтських сокетів
     */
    ArrayList clientSockets = new ArrayList();

    /**
     * Список імен користувачів
     */
    ArrayList usernames = new ArrayList();
    /**
     * Серверний сокет
     */
    ServerSocket serverSocket;
    /**
     * Тимчасовий клієнтський сокет
     */
    Socket socket;

    /**
     * Порт для з’єднання
     */
    public final static int SERVER_PORT = 10;

    /**
     * Службове повідомлення для оновлення списку користувачів
     */
    public final static String UPDATE_USERS_LIST = "updateuserslist:";

    /**
     * Службове повідомлення для виходу користувача
     */
    public final static String LOGOUT_COMMAND = "@@logoutme@@:";

    /**
     * Конструктор, який запускає сервер та приймає нові підключення.
     */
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

    /**
     * Точка входу для запуску серверної частини.
     */
    public static void main(String[] args) {
        new ChatServer();
    }
}
