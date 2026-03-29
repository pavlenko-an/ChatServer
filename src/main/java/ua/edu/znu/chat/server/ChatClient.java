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

public class ChatClient implements ActionListener {

    Socket socket;
    DataInputStream inputStream;
    DataOutputStream outputStream;

    JButton sendButton, logoutButton, loginButton, exitButton;
    JFrame chatFrame;
    JTextArea broadcastArea;
    JTextArea messageArea;
    JList onlineUsersList;

//////////////////////////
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
                    logoutSession();
                }
                System.exit(0);
            }
        });
    }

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
                logoutSession();
            }
        }
        if (temp == exitButton) {
            if (socket != null) {
                JOptionPane.showMessageDialog(chatFrame, "u r logged out right now. ", "Exit", JOptionPane.INFORMATION_MESSAGE);
                logoutSession();
            }
            System.exit(0);
        }
    }
///////////////////////////

    public void logoutSession() {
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
//////////////////////////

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

    public ChatClient() {
        initChatWindow();
//	clientChat();
    }

    public static void main(String[] args) {
        new ChatClient();
    }
}
