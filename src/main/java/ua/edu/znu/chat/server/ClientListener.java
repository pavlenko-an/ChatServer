package ua.edu.znu.chat.server;

import java.io.DataInputStream;
import java.util.StringTokenizer;
import java.util.Vector;

/**
 * Клас слухача повідомлень на стороні клієнта.
 * Отримує повідомлення від сервера та оновлює інтерфейс користувача.
 */
public class ClientListener implements Runnable {

    /** Вхідний потік даних */
    DataInputStream dis;

    /** Клієнтський інтерфейс */
    ChatClient client;

    /**
     * Конструктор слухача.
     * @param dis вхідний потік даних
     * @param client клієнтський інтерфейс
     */
    ClientListener(DataInputStream dis, ChatClient client) {
        this.dis = dis;
        this.client = client;
    }

    /**
     * Основний метод потоку: слухає повідомлення від сервера.
     */
    public void run() {
        String s2 = "";
        do {
            try {
                s2 = dis.readUTF();
                if (s2.startsWith(ChatServer.UPDATE_USERS_LIST))
                    updateOnlineUsers(s2);
                else if (s2.equals(ChatServer.LOGOUT_COMMAND))
                    break;
                else
                    client.broadcastArea.append("\n" + s2);
                int lineOffset = client.broadcastArea.getLineStartOffset(client.broadcastArea.getLineCount() - 1);
                client.broadcastArea.setCaretPosition(lineOffset);
            } catch (Exception e) {
                client.broadcastArea.append("\nClientThread run : " + e);
            }
        }
        while (true);
    }

    /**
     * Оновлює список користувачів у клієнтському інтерфейсі.
     * @param usersListMessage повідомлення зі списком користувачів
     */
    public void updateOnlineUsers(String usersListMessage) {
        Vector ulist = new Vector();

        usersListMessage = usersListMessage.replace("[", "");
        usersListMessage = usersListMessage.replace("]", "");
        usersListMessage = usersListMessage.replace(ChatServer.UPDATE_USERS_LIST, "");
        StringTokenizer st = new StringTokenizer(usersListMessage, ",");

        while (st.hasMoreTokens()) {
            String temp = st.nextToken();
            ulist.add(temp);
        }
        client.onlineUsersList.setListData(ulist);
    }
}
