/**
 * Пакет ua.edu.znu.chat.server
 * <p>
 * Містить реалізацію клієнт-серверного чат-застосунку:
 * <ul>
 *   <li><b>ChatServer</b> – головний клас серверної частини, приймає клієнтів та керує потоками;</li>
 *   <li><b>ClientHandler</b> – обробляє роботу окремого клієнта у власному потоці;</li>
 *   <li><b>ClientListener</b> – слухає повідомлення від сервера на стороні клієнта;</li>
 *   <li><b>ChatClient</b> – реалізує графічний інтерфейс користувача та взаємодію із сервером.</li>
 * </ul>
 * <p>
 * Архітектура побудована за принципом багатопотокового клієнт-серверного застосунку:
 * сервер приймає клієнтів, кожен клієнт працює у власному потоці, повідомлення розсилаються всім учасникам.
 */
package ua.edu.znu.chat.server;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.InetAddress;
import java.net.Socket;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/**
 * Клас клієнтської частини чат-застосунку.
 * Реалізує графічний інтерфейс користувача та взаємодію із сервером.
 */
public class ChatClient implements ActionListener {

    /**
     * Сокет клієнта
     */
    Socket socket;

    /**
     * Вхідний потік даних
     */
    DataInputStream inputStream;

    /**
     * Вихідний потік даних
     */
    DataOutputStream outputStream;

    /**
     * Кнопки керування
     */
    JButton sendButton, logoutButton, loginButton, exitButton;

    /**
     * Головне вікно чату
     */
    JFrame chatFrame;

    /**
     * Поле для трансляції повідомлень
     */
    JTextArea broadcastArea;

    /**
     * Поле для введення повідомлення
     */
    JTextArea messageArea;

    /**
     * Список онлайн-користувачів
     */
    JList onlineUsersList;

    /**
     * Ініціалізує графічний інтерфейс клієнта.
     * Створює вікно чату, поля для повідомлень та кнопки керування.
     */
    public void initChatWindow() {
        chatFrame = new JFrame();
        broadcastArea = new JTextArea(5, 30);
        broadcastArea.setEditable(false);
        messageArea = new JTextArea(2, 20);
        onlineUsersList = new JList();

        sendButton = new JButton("Send");
        logoutButton = new JButton("Log out");
        loginButton = new JButton("Log in");
        exitButton = new JButton("Exit");

        JPanel center1 = new JPanel();
        center1.setLayout(new BorderLayout());
        center1.add(new JLabel("Broad Cast messages from all online users", JLabel.CENTER), "North");
        center1.add(new JScrollPane(broadcastArea), "Center");

        JPanel south1 = new JPanel();
        south1.setLayout(new FlowLayout());
        south1.add(new JScrollPane(messageArea));
        south1.add(sendButton);

        JPanel south2 = new JPanel();
        south2.setLayout(new FlowLayout());
        south2.add(loginButton);
        south2.add(logoutButton);
        south2.add(exitButton);

        JPanel south = new JPanel();
        south.setLayout(new GridLayout(2, 1));
        south.add(south1);
        south.add(south2);

        JPanel east = new JPanel();
        east.setLayout(new BorderLayout());
        east.add(new JLabel("Online Users", JLabel.CENTER), "East");
        east.add(new JScrollPane(onlineUsersList), "South");

        chatFrame.add(east, "East");

        chatFrame.add(center1, "Center");
        chatFrame.add(south, "South");

        chatFrame.pack();
        chatFrame.setTitle("Login for Chat");
        chatFrame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        chatFrame.setVisible(true);
        sendButton.addActionListener(this);
        logoutButton.addActionListener(this);
        loginButton.addActionListener(this);
        exitButton.addActionListener(this);
        logoutButton.setEnabled(false);
        loginButton.setEnabled(true);
        messageArea.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent fe) {
                messageArea.selectAll();
            }
        });

        chatFrame.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent ev) {
                if (socket != null) {
                    JOptionPane.showMessageDialog(chatFrame, "u r logged out right now. ", "Exit", JOptionPane.INFORMATION_MESSAGE);
                    logout();
                }
                System.exit(0);
            }
        });
    }

    /**
     * Обробляє натискання кнопок у клієнтському інтерфейсі.
     * В залежності від кнопки виконує відповідну дію:
     * <ul>
     *   <li><b>Send</b> – надсилає повідомлення на сервер;</li>
     *   <li><b>Login</b> – відкриває діалогове вікно для введення імені користувача та підключає клієнта до сервера;</li>
     *   <li><b>Logout</b> – виконує вихід із системи, надсилає команду LOGOUT;</li>
     *   <li><b>Exit</b> – завершує роботу програми, попередньо виконує вихід із системи.</li>
     * </ul>
     *
     * @param ev подія натискання кнопки
     */
    public void actionPerformed(ActionEvent ev) {
        JButton temp = (JButton) ev.getSource();
        if (temp == sendButton) {
            if (socket == null) {
                JOptionPane.showMessageDialog(chatFrame, "u r not logged in. plz login first");
                return;
            }
            try {
                outputStream.writeUTF(messageArea.getText());
                messageArea.setText("");
            } catch (Exception excp) {
                broadcastArea.append("\nsend button click :" + excp);
            }
        }
        if (temp == loginButton) {
            String uname = JOptionPane.showInputDialog(chatFrame, "Enter Your lovely nick name: ");
            if (uname != null) {
                connectToServer(uname);
            }
        }
        if (temp == logoutButton) {
            if (socket != null) {
                logout();
            }
        }
        if (temp == exitButton) {
            if (socket != null) {
                JOptionPane.showMessageDialog(chatFrame, "u r logged out right now. ", "Exit", JOptionPane.INFORMATION_MESSAGE);
                logout();
            }
            System.exit(0);
        }
    }

    /**
     * Виконує вихід із системи, надсилає серверу команду LOGOUT_COMMAND.
     * Закриває сокет та оновлює стан кнопок.
     */
    public void logout() {
        if (socket == null) {
            return;
        }
        try {
            outputStream.writeUTF(ChatServer.LOGOUT_COMMAND);
            Thread.sleep(500);
            socket = null;
        } catch (Exception e) {
            broadcastArea.append("\n inside logoutSession Method" + e);
        }

        logoutButton.setEnabled(false);
        loginButton.setEnabled(true);
        chatFrame.setTitle("Login for Chat");
    }

    /**
     * Підключає клієнта до сервера та запускає слухача повідомлень.
     *
     * @param username ім’я користувача
     */
    public void connectToServer(String username) {
        try {
            socket = new Socket(InetAddress.getLocalHost(), ChatServer.SERVER_PORT);
            inputStream = new DataInputStream(socket.getInputStream());
            outputStream = new DataOutputStream(socket.getOutputStream());
            ClientListener ct = new ClientListener(inputStream, this);
            Thread t1 = new Thread(ct);
            t1.start();
            outputStream.writeUTF(username);
            chatFrame.setTitle(username + " Chat Window");
        } catch (Exception e) {
            broadcastArea.append("\nClient Constructor " + e);
        }
        logoutButton.setEnabled(true);
        loginButton.setEnabled(false);
    }

    /**
     * Конструктор, який створює клієнтський інтерфейс.
     */
    public ChatClient() {
        initChatWindow();
    }

    /**
     * Точка входу для запуску клієнтської частини.
     */
    public static void main(String[] args) {
        new ChatClient();

    }
}
