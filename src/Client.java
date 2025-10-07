import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.Socket;
import java.util.Scanner;

public class Client extends JFrame {

    private JButton exit;
    private JButton active;
    private String username;
    private JTextField text;
    private JTextArea window;
    private ObjectOutputStream output;
    private ObjectInputStream input;
    private Socket connection;
    private String host;
    private int port;

    public Client(String host, int port){
        super("Client");

        this.host = host;
        this.port = port;

        exit = new JButton("Exit");
        active = new JButton("Active");
        exit.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        close();
                        dispose();
                    }
                }
        );

        active.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        readList();
                    }
                }
        );

        JPanel p = new JPanel();
        p.add(exit,BorderLayout.EAST);
        p.add(active,BorderLayout.WEST);

        text = new JTextField();
        text.setEditable(false);
        text.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        sendMessage(text.getText());
                        text.setText("");
                    }
                }
        );

        window = new JTextArea();
        window.setEditable(false);
        window.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));

        add(new JScrollPane(window), BorderLayout.CENTER);
        add(text,BorderLayout.SOUTH);
        add(p,BorderLayout.NORTH);

        setSize(600,800);
        setVisible(true);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private void readList(){
        File f = new File("C:\\Users\\Kamal\\IdeaProjects\\Messenger\\src\\list.txt");
        try{
            Scanner sc = new Scanner(f);
            int n = sc.nextInt();
            window.append("Currently connected " + n  + ":\n");
            for(int i=0; i<n; i++)
                window.append(sc.next() + "\n");
            window.append("\n");
            sc.close();
        }catch (Exception e){
                System.out.println("Error in writing file " + e);
        }
    }

    private void sendMessage(String msg){
        try{
            output.writeObject(msg);
            window.append(msg + "\n");
            output.flush();
        }catch (Exception e){
            window.append("Error at sending " + e + "\n\n");
        }
    }

    private void chatting(){
        try{
            String msg = "";
            do{
                try{
                    msg = input.readObject().toString();
                    window.append(msg);
                }catch (ClassNotFoundException e){
                    window.append("Error at chatting msg" + "\n\n");
                }
            }while(! msg.equals("Server - End\n"));
        }catch (Exception e){
            window.append("Error at chatting " + e + "\n\n");
        }
    }

    private void close(){
        try{
            window.append("Closing connection\n");
            input.close();
            output.close();
            connection.close();
            text.setEditable(false);
        }catch (Exception e){
            window.append("Error at close" + e + "\n\n");
        }
    }

    public void start(){
        try{
            window.append("Trying to establish connection\n");
            connection = new Socket(InetAddress.getByName(host),port);
            window.append("Connection established\n\n");

            text.setEditable(true);

            output = new ObjectOutputStream(connection.getOutputStream());
            output.flush();
            input = new ObjectInputStream(connection.getInputStream());

            chatting();
        }catch (Exception e){
            window.append("Error at start " + e + "\n\n");
        }finally{
            close();
        }

    }

}