import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.FileWriter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.HashMap;

public class Server extends JFrame {

    private JButton exit;
    private JButton active;
    private static JTextArea window;
    public static ArrayList<Connection> connectionList = new ArrayList<Connection>();;
    private ServerSocket listener;

    public Server(){
        super("Server");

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
                        printConnectedList();
                    }
                }
        );

        JPanel p = new JPanel();
        p.add(exit,BorderLayout.EAST);
        p.add(active,BorderLayout.WEST);

        window = new JTextArea();
        window.setEditable(false);
        window.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));
        window.setText("Opening server GUI\n");

        add(p,BorderLayout.NORTH);
        add(new JScrollPane(window), BorderLayout.CENTER);

        setSize(600,300);
        setVisible(true);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    public static void printConnectedList(){
        window.append("Currently connected " + connectionList.size() + ":\n");
        for(Connection x: connectionList){
            window.append(x.getUsername() + "\n");
        }
        window.append("\n");
    }

    public static void writeList(){
        String path = "C:\\Users\\Kamal\\IdeaProjects\\Messenger\\src\\list.txt";
        File f = new File(path);
        try{
            FileWriter fw = new FileWriter(f);
            fw.write(connectionList.size() + "\n");
            for(Connection x : connectionList) fw.write(x.getUsername() + "\n");
            fw.close();
        }catch (Exception e){
            System.out.println("Error in writing file " + e);
        }
    }

    private void waitForConnection(){
        try{

            while(true){
                window.append("Waiting for a connection\n");
                Socket connection = listener.accept();
                window.append("Connection established\n\n");

                try{
                    String name = "";
                    Connection temp = new Connection(connection);
                    temp.getOutput().writeObject("Username: \n");
                    name = temp.getInput().readObject().toString();
                    temp.setUsername(name);

                    window.append("Username added: " + name + "\n\n");
                    connectionList.add(temp);
                    printConnectedList();
                    writeList();

                    new Thread(temp).start();

                }catch (Exception e){
                    window.append("Error in waitForConnectionLoop " + e + "\n\n");
                }
            }
        }catch (Exception e){
            window.append("Error at waitForConnection " + e + "\n\n");
        }
    }

    private void close(){
        try{
            window.append("Closing Server\n");
            listener.close();
        }catch (Exception e){
            window.append("Error at close " + e + "\n\n");
        }
    }

    public void start(){
        try{
            listener = new ServerSocket(420,100);
            window.append("Listener started\n");

            waitForConnection();
            close();
        }catch (Exception e){
            window.append("Error at Start " + e + "\n\n");
        }
    }

}
