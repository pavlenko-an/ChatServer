/**
 * Пакет ua.edu.znu.chat.server
 * <p>
 * Містить реалізацію клієнт-серверного чат-застосунку:
 * <ul>
 *   <li><b>ChatServer</b> – головний клас серверної частини,
 *   приймає клієнтів та керує потоками;</li>
 *   <li><b>ClientHandler</b> – обробляє роботу
 *   окремого клієнта у власному потоці;</li>
 *   <li><b>ClientListener</b> – слухає повідомлення від
 *   сервера на стороні клієнта;</li>
 *   <li><b>ChatClient</b> – реалізує графічний інтерфейс
 *   користувача та взаємодію із сервером.</li>
 * </ul>
 * <p>
 * Архітектура побудована за принципом
 * багатопотокового клієнт-серверного застосунку:
 * сервер приймає клієнтів, кожен клієнт
 * працює у власному потоці, повідомлення
 * розсилаються всім учасникам.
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
     * Кількість рядків у полі трансляції повідомлень.
     */
    private static final int BROADCAST_ROWS = 5;

    /**
     * Кількість стовпців у полі трансляції повідомлень.
     */
    private static final int BROADCAST_COLUMNS = 30;

    /**
     * Кількість рядків у полі введення повідомлення.
     */
    private static final int MESSAGE_ROWS = 2;

    /**
     * Кількість стовпців у полі введення повідомлення.
     */
    private static final int MESSAGE_COLUMNS = 20;
    /**
     * Кількість часу.
     */
    private static final int MILE_SECOND_500 = 500;

    /**
     * Кількість рядків у панелі південного блоку.
     */
    private static final int SOUTH_PANEL_ROWS = 2;

    /**
     * Кількість стовпців у панелі південного блоку.
     */
    private static final int SOUTH_PANEL_COLUMNS = 1;

    /**
     * Сокет клієнта.
     */
    private Socket socket;

    /**
     * Вхідний потік даних.
     */
    private DataInputStream inputStream;

    /**
     * Вихідний потік даних.
     */
    private DataOutputStream outputStream;

    /**
     * Кнопка для надсилання повідомлення.
     */
    private JButton sendButton;

    /**
     * Кнопка для виходу з системи.
     */
    private JButton logoutButton;

    /**
     * Кнопка для входу в систему.
     */
    private JButton loginButton;

    /**
     * Кнопка для завершення роботи програми.
     */
    private JButton exitButton;



    /**
     * Головне вікно чату.
     */
    private JFrame chatFrame;


    /**
     * Поле для трансляції повідомлень.
     */
    private JTextArea broadcastArea;

    /**
     * Поле для введення повідомлення.
     */
    private JTextArea messageArea;

    /**
     * Список онлайн-користувачів.
     */
    private JList onlineUsersList;


    /**
     * Конструктор, який створює клієнтський інтерфейс.
     */
    public ChatClient() {
        initChatWindow();
    }
    /**
     * Повертає поле трансляції повідомлень.
     *
     * @return поле трансляції повідомлень
     */
    public JTextArea getBroadcastArea() {
        return broadcastArea;
    }

    /**
     * Встановлює поле трансляції повідомлень.
     *
     * @param newBroadcastArea нове поле трансляції
     */
    public void setBroadcastArea(final JTextArea newBroadcastArea) {
        this.broadcastArea = newBroadcastArea;
    }

    /**
     * Повертає поле введення повідомлення.
     *
     * @return поле введення повідомлення
     */
    public JTextArea getMessageArea() {
        return messageArea;
    }

    /**
     * Встановлює поле введення повідомлення.
     *
     * @param newMessageArea нове поле введення
     */
    public void setMessageArea(final JTextArea newMessageArea) {
        this.messageArea = newMessageArea;
    }



    /**
     * Повертає список онлайн-користувачів.
     *
     * @return список онлайн-користувачів
     */
    public JList getOnlineUsersList() {
        return onlineUsersList;
    }

    /**
     * Встановлює список онлайн-користувачів.
     *
     * @param newOnlineUsersList новий список користувачів
     */
    public void setOnlineUsersList(final JList newOnlineUsersList) {
        this.onlineUsersList = newOnlineUsersList;
    }

    /**
     * Повертає сокет клієнта.
     *
     * @return сокет клієнта
     */
    public Socket getSocket() {
        return this.socket;
    }

    /**
     * Встановлює сокет клієнта.
     *
     * @param newSocket новий сокет
     */
    public void setSocket(final Socket newSocket) {
        this.socket = newSocket;
    }

    /**
     * Повертає вхідний потік даних.
     *
     * @return вхідний потік даних
     */
    public DataInputStream getInputStream() {
        return this.inputStream;
    }

    /**
     * Встановлює вхідний потік даних.
     *
     * @param newInputStream новий вхідний потік
     */
    public void setInputStream(final DataInputStream newInputStream) {
        this.inputStream = newInputStream;
    }

    /**
     * Повертає вихідний потік даних.
     *
     * @return вихідний потік даних
     */
    public DataOutputStream getOutputStream() {
        return outputStream;
    }

    /**
     * Встановлює вихідний потік даних.
     *
     * @param newOutputStream новий вихідний потік
     */
    public void setOutputStream(final DataOutputStream newOutputStream) {
        this.outputStream = newOutputStream;
    }

    /**
     * Повертає головне вікно чату.
     *
     * @return головне вікно чату
     */
    public JFrame getChatFrame() {
        return chatFrame;
    }

    /**
     * Встановлює головне вікно чату.
     *
     * @param newChatFrame нове головне вікно чату
     */
    public void setChatFrame(final JFrame newChatFrame) {
        this.chatFrame = newChatFrame;
    }

    /**
     * Ініціалізує графічний інтерфейс клієнта.
     * Створює вікно чату, поля для повідомлень та кнопки керування.
     */
    public void initChatWindow() {
        chatFrame = new JFrame();
        broadcastArea = new JTextArea(BROADCAST_ROWS, BROADCAST_COLUMNS);
        broadcastArea.setEditable(false);
        messageArea = new JTextArea(MESSAGE_ROWS, MESSAGE_COLUMNS);
        onlineUsersList = new JList();

        sendButton = new JButton("Send");
        logoutButton = new JButton("Log out");
        loginButton = new JButton("Log in");
        exitButton = new JButton("Exit");

        JPanel center1 = new JPanel(new BorderLayout());
        center1.add(new JLabel("Broad Cast messages from all online users",
                JLabel.CENTER), BorderLayout.NORTH);
        center1.add(new JScrollPane(broadcastArea), BorderLayout.CENTER);

        JPanel south1 = new JPanel(new FlowLayout());
        south1.add(new JScrollPane(messageArea));
        south1.add(sendButton);

        JPanel south2 = new JPanel(new FlowLayout());
        south2.add(loginButton);
        south2.add(logoutButton);
        south2.add(exitButton);

        JPanel south = new JPanel(
                new GridLayout(SOUTH_PANEL_ROWS, SOUTH_PANEL_COLUMNS));
        south.add(south1);
        south.add(south2);

        JPanel east = new JPanel(new BorderLayout());
        east.add(new JLabel("Online Users", JLabel.CENTER), BorderLayout.NORTH);
        east.add(new JScrollPane(onlineUsersList), BorderLayout.CENTER);

        chatFrame.add(east, BorderLayout.EAST);
        chatFrame.add(center1, BorderLayout.CENTER);
        chatFrame.add(south, BorderLayout.SOUTH);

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
            public void focusGained(final FocusEvent fe) {
                messageArea.selectAll();
            }
        });

        chatFrame.addWindowListener(new WindowAdapter() {
            public void windowClosing(final WindowEvent ev) {
                if (socket != null) {
                    JOptionPane.showMessageDialog(chatFrame,
                            "You are logged out right now.",
                            "Exit.",
                            JOptionPane.INFORMATION_MESSAGE);
                    logout();
                }
                System.exit(0);
            }
        });
    }

    /**
     * Точка входу для запуску клієнтської частини.
     *
     * @param args аргументи командного рядка
     */
    public static void main(String[] args) {
        new ChatClient();
        new ChatClient();
    }

    /**
     * Обробляє натискання кнопок у клієнтському інтерфейсі.
     * В залежності від кнопки виконує відповідну дію:
     * <ul>
     *   <li><b>Send</b> – надсилає повідомлення на сервер;</li>
     *   <li><b>Login</b> – відкриває діалогове вікно
     *      для введення імені користувача та підключає клієнта до сервера;</li>
     *   <li><b>Logout</b> – виконує вихід із системи,
     *      надсилає команду LOGOUT;</li>
     *   <li><b>Exit</b> – завершує роботу програми,
     *      попередньо виконує вихід із системи.</li>
     * </ul>
     *
     * @param ev подія натискання кнопки
     */
    public void actionPerformed(final ActionEvent ev) {
        JButton temp = (JButton) ev.getSource();
        if (temp == sendButton) {
            if (socket == null) {
                JOptionPane.showMessageDialog(chatFrame,
                        "u r not logged in. plz login first");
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
            String uname = JOptionPane.showInputDialog(chatFrame,
                    "Enter Your lovely nick name: ");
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
                JOptionPane.showMessageDialog(chatFrame,
                        "u r logged out right now. ", "Exit",
                        JOptionPane.INFORMATION_MESSAGE);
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
            Thread.sleep(MILE_SECOND_500);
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
    public void connectToServer(final String username) {
        try {
            socket = new Socket(InetAddress.getLocalHost(),
                    ChatServer.SERVER_PORT);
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

}
