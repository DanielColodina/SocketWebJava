import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.Socket;
import javax.swing.*;

public class Cliente extends JFrame implements ActionListener, KeyListener {

    private static final long serialVersionUID = 1L;

    private JTextArea texto;
    private JTextField txtMsg;
    private JButton btnSend;
    private JButton btnSair;

    private Socket socket;
    private BufferedWriter bfw;
    private BufferedReader bfr;

    private JTextField txtIP;
    private JTextField txtPorta;
    private JTextField txtNome;

    // Construtor
    public Cliente() throws IOException {

        txtIP = new JTextField("127.0.0.1");
        txtPorta = new JTextField("12345");
        txtNome = new JTextField("Cliente");

        Object[] dados = {
                "IP:", txtIP,
                "Porta:", txtPorta,
                "Nome:", txtNome
        };
        JOptionPane.showMessageDialog(null, dados);

        texto = new JTextArea(10, 20);
        texto.setEditable(false);

        txtMsg = new JTextField(20);
        btnSend = new JButton("Enviar");
        btnSair = new JButton("Sair");

        btnSend.addActionListener(this);
        btnSair.addActionListener(this);
        txtMsg.addKeyListener(this);

        JPanel pnl = new JPanel();
        pnl.add(new JScrollPane(texto));
        pnl.add(txtMsg);
        pnl.add(btnSair);
        pnl.add(btnSend);

        setTitle(txtNome.getText());
        setContentPane(pnl);
        setSize(300, 300);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }

    // Conectar
    public void conectar() throws IOException {
        socket = new Socket(txtIP.getText(), Integer.parseInt(txtPorta.getText()));

        OutputStream ou = socket.getOutputStream();
        OutputStreamWriter ouw = new OutputStreamWriter(ou);
        bfw = new BufferedWriter(ouw);

        InputStream in = socket.getInputStream();
        InputStreamReader inr = new InputStreamReader(in);
        bfr = new BufferedReader(inr);

        // Envia o nome
        bfw.write(txtNome.getText() + "\r\n");
        bfw.flush();
    }

    // Enviar mensagem
    public void enviarMensagem(String msg) throws IOException {
        if (msg.equalsIgnoreCase("Sair")) {
            bfw.write("Sair\r\n");
            texto.append("Você saiu do chat.\r\n");
        } else {
            bfw.write(msg + "\r\n");
            texto.append("Você -> " + msg + "\r\n");
        }
        bfw.flush();
        txtMsg.setText("");
    }

    // Escutar mensagens (Thread separada)
    public void escutar() {
        new Thread(() -> {
            try {
                String msg;
                while ((msg = bfr.readLine()) != null) {
                    texto.append(msg + "\r\n");
                }
            } catch (IOException e) {
                texto.append("Conexão encerrada.\r\n");
            }
        }).start();
    }

    // ActionListener
    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            if (e.getSource() == btnSend) {
                enviarMensagem(txtMsg.getText());
            } else if (e.getSource() == btnSair) {
                enviarMensagem("Sair");
                socket.close();
                dispose();
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }N
    }

    // KeyListener (ENTER)
    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_ENTER) {
            try {
                enviarMensagem(txtMsg.getText());
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {}
    @Override
    public void keyTyped(KeyEvent e) {}

    // Main
    public static void main(String[] args) throws IOException {
        Cliente c = new Cliente();
        c.conectar();
        c.escutar();
    }
}
