package ua.edu.znu.chat.server;

import java.io.DataInputStream;
import java.util.StringTokenizer;
import java.util.Vector;

/**
 * Клас слухача повідомлень на стороні клієнта.
 * Отримує повідомлення від сервера та оновлює інтерфейс користувача.
 */
public class ClientListener implements Runnable {

    /**
     * Вхідний потік даних.
     */
    private DataInputStream dis;

    /**
     * Клієнтський інтерфейс.
     */
    private ChatClient client;



    /**
     * Конструктор слухача.
     *
     * @param newDataInputStream    вхідний потік даних
     * @param newClient клієнтський інтерфейс
     */
    ClientListener(final DataInputStream newDataInputStream,
                   final ChatClient newClient) {
        this.dis = newDataInputStream;
        this.client = newClient;
    }

    /**
     * Повертає вхідний потік даних.
     *
     * @return вхідний потік даних
     */
    public DataInputStream getDis() {
        return dis;
    }

    /**
     * Встановлює вхідний потік даних.
     *
     * @param newDis новий вхідний потік даних
     */
    public void setDis(final DataInputStream newDis) {
        this.dis = newDis;
    }

    /**
     * Повертає клієнтський інтерфейс.
     *
     * @return клієнтський інтерфейс
     */
    public ChatClient getClient() {
        return client;
    }

    /**
     * Встановлює клієнтський інтерфейс.
     *
     * @param newClient новий клієнтський інтерфейс
     */
    public void setClient(final ChatClient newClient) {
        this.client = newClient;
    }
    /**
     * Основний метод потоку: слухає повідомлення від сервера.
     */
    public void run() {
        String s2 = "";
        do {
            try {
                s2 = dis.readUTF();
                if (s2.startsWith(ChatServer.UPDATE_USERS_LIST)) {
                    updateOnlineUsers(s2);
                } else if (s2.equals(ChatServer.LOGOUT_COMMAND)) {
                    break;
                } else {
                    client.getBroadcastArea().append("\n" + s2);
                }
                int lineOffset = client
                        .getBroadcastArea()
                        .getLineStartOffset(client.getBroadcastArea()
                                .getLineCount() - 1);
                client.getBroadcastArea().setCaretPosition(lineOffset);
            } catch (Exception e) {
                client.getBroadcastArea().append("\nClientThread run : " + e);
            }
        }
        while (true);
    }
    /**
     * Оновлює список користувачів у клієнтському інтерфейсі.
     *
     * @param usersListMessage повідомлення зі списком користувачів
     */
    public void updateOnlineUsers(final String usersListMessage) {
        Vector<String> ulist = new Vector<>();

        String cleanedMessage = usersListMessage
                .replace("[", "")
                .replace("]", "")
                .replace(ChatServer.UPDATE_USERS_LIST, "");

        StringTokenizer st = new StringTokenizer(cleanedMessage, ",");

        while (st.hasMoreTokens()) {
            String temp = st.nextToken();
            ulist.add(temp);
        }
        client.getOnlineUsersList().setListData(ulist);
    }

}
