import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import javax.swing.*;

public class Servidor extends Thread {

    private static ArrayList<BufferedWriter> clientes = new ArrayList<>();
    private static ServerSocket server;

    private Socket con;
    private BufferedReader bfr;
    private BufferedWriter bfw;
    private String nome;

    // Construtor
    public Servidor(Socket con) {
        this.con = con;
        try {
            InputStream in = con.getInputStream();
            InputStreamReader inr = new InputStreamReader(in);
            bfr = new BufferedReader(inr);

            OutputStream ou = con.getOutputStream();
            OutputStreamWriter ouw = new OutputStreamWriter(ou);
            bfw = new BufferedWriter(ouw);

            clientes.add(bfw);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Thread
    @Override
    public void run() {
        try {
            String msg;

            // Primeira mensagem é o nome
            nome = bfr.readLine();

            while ((msg = bfr.readLine()) != null && !msg.equalsIgnoreCase("Sair")) {
                sendToAll(msg);
                System.out.println(nome + " -> " + msg);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Envia mensagem para todos
    public void sendToAll(String msg) throws IOException {
        for (BufferedWriter bw : clientes) {
            bw.write(nome + " -> " + msg + "\r\n");
            bw.flush();
        }
    }

    // Main
    public static void main(String[] args) {
        try {
            JTextField txtPorta = new JTextField("12345");
            JOptionPane.showMessageDialog(null,
                    new Object[]{"Porta do Servidor:", txtPorta});

            server = new ServerSocket(Integer.parseInt(txtPorta.getText()));
            JOptionPane.showMessageDialog(null,
                    "Servidor ativo na porta " + txtPorta.getText());

            while (true) {
                System.out.println("Aguardando conexão...");
                Socket con = server.accept();
                System.out.println("Cliente conectado!");
                new Servidor(con).start();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
