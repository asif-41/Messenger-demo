import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class Connection implements Runnable {

    //This is server end

    private String username;
    private Socket connection;
    private ObjectInputStream input;
    private ObjectOutputStream output;
    private Connection forward;

    private int breaker;
    private String msg, msgTo;

    private String asker;

    public Connection() {}

    public Connection(Socket bleh){
        try{
            breaker = 0;
            connection = bleh;
            output = new ObjectOutputStream(bleh.getOutputStream());
            output.flush();
            input = new ObjectInputStream(bleh.getInputStream());
        }catch (Exception e){
            System.out.println("Error at building connection " + e);
        }
    }

    public void sendBack(){
        try{
            output.writeObject(msg);
            output.flush();
            msg = "";
        }catch (Exception e){

        }
    }

    private boolean check(String user){

        boolean paisi = false;
        forward = null;

        user.replaceAll("\n","");

        for(Connection x : Server.connectionList){
            if(x.getUsername().equals(user)){
                paisi = true;
                forward = x;
                break;
            }
        }
        return paisi;
    }

    public void sendMessage(){

         if(check(msgTo) == false){
             msg = "Invalid connection to user\n\n";
             sendBack();
             return ;
         }
        try{
            forward.getOutput().writeObject(username + " - " + msg + "\n");
            forward.getOutput().flush();
            msg = "";
        }catch (Exception e){
        }
    }

    public String getAsker() {
        return asker;
    }

    public void setAsker(String asker) {
        this.asker = asker;
    }

    public String getMsgTo() {
        return msgTo;
    }

    private void ask(String bleh) throws Exception{

        String temp2 = msg.replaceAll("\n","");

        msg = username + " wants to connect with you\n";
        msg += "Type Yes/No to grant connection\n\n";

        forward.setMsg(msg);
        forward.setAsker(username);
        forward.sendBack();

            msg = "";
            while(true){
                System.out.println(msg);
                if(msg.equals("Yes") || msg.equals("No")) break;
            }

            if(msg.equals("Yes")){

                msg = temp2 + " accepted your connection\n";
                msg += "you are now connected with " + temp2;
                sendBack();

                String tt = forward.getMsgTo();
                forward.setMsgTo(username);
                if(check(tt)) {
                    forward.setMsg(temp2 + " ditched you and made a connection with " + username + "\n\n");
                    forward.sendBack();
                    forward.setMsgTo("");
                }
                if(check(msgTo)) {
                    forward.setMsg(username + " ditched you and made a connection with " + temp2 + "\n\n");
                    forward.sendBack();
                    forward.setMsgTo("");
                }
                if(check(msgTo)) forward.setMsgTo("");
                msgTo = temp2;

                msg = "Connection established\n";
                msg += "You are now connected with " + username;
                sendMessage();
            }else{
                msg = temp2 + " didn't accept the connection\n\n";
                sendBack();

                msg = "Connection didn't establish\n\n";
                forward.setMsg(msg);
                forward.sendBack();
            }
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public void receiveMessage() throws Exception{
        try {
            String cmd = "";
            String temp = input.readObject().toString();

            if(!asker.equals("")){
                check(asker);
                forward.setMsg(temp);
                asker = "";
                return ;
            }

            int k = temp.indexOf(' ');
            if(k==-1) k = temp.length();

            msg = "";
            cmd = temp.substring(0,k);
            if(k+1 < temp.length()) msg = temp.substring(k+1,temp.length());


            if(cmd.equals("Connect") || cmd.equals("Change")){

                if(check(msg)) ask(msg);
                else{
                    msg = "\nInvalid username - " + msg + " not found\n\n";
                    msg += "You are currently connected to ";

                    if(msgTo.equals("")) msg += "no user\n\n";
                    else msg += msgTo + "\n\n";

                    sendBack();
                }
            }
            else if(cmd.equals("Current")){

                msg = "\nYou are currently connected to ";

                if(msgTo.equals("")) msg += "no user\n\n";
                else msg += msgTo + "\n\n";

                sendBack();
            }else if(cmd.equals("Disconnect")){

                msg = "\nClosing your connection with - " + msgTo + "\n\n";
                sendBack();

                if(!msgTo.equals("")){
                    msg = "\nClosing your connection with - " + username + "\n\n";
                    sendMessage();
                    forward.setMsgTo("");
                }
                msgTo = "";
            }else if(cmd.equals("Close")){
                msg = "Server - End\n";
                sendBack();

                if(!msgTo.equals("")){
                    msg = "\nClosing your connection with - " + username + "\n\n";
                    sendMessage();
                    forward.setMsgTo("");
                }
                breaker = 1;
            }else{
                msg = cmd + " " + msg;
                sendMessage();
            }

        }catch (ClassNotFoundException e){
            System.out.println("Error at receiving in connection " + e);
        }

    }

    public void setMsgTo(String msgTo) {
        this.msgTo = msgTo;
    }

    public void close(){
        try{
            input.close();
            output.close();
            connection.close();
            Server.connectionList.remove(this);
            Server.printConnectedList();
            Server.writeList();
        }catch (Exception e){
            System.out.println("Error at closing connection " + e);
        }
    }

    public void initialMessage(){

        msg = "";

        msg = "Follow this format to chat\n";
        msg += "Connect username -> to connect\n";
        msg += "Change username -> to connect to a different user\n";
        msg += "Current -> to see current connection\n";
        msg += "Yes\\No -> to accept a connection\n";
        msg += "Disconnect -> to end current connection\n";
        msg += "Close -> to close connection to the server\n";
        msg += "Click on the button to see active users\n\n";

        sendBack();
    }

    @Override
    public void run() {

        initialMessage();
        msgTo = "";
        asker = "";

        while(true) {
            try {
                receiveMessage();
            }catch (Exception e){
            }
            if(breaker == 1) break;
        }
        close();
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getUsername() {
        return username;
    }

    public Socket getConnection() {
        return connection;
    }

    public ObjectInputStream getInput() {
        return input;
    }

    public ObjectOutputStream getOutput() {
        return output;
    }
}
