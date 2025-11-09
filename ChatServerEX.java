import java.io.*;
import java.net.*;
import java.sql.*;
import java.util.*;

public class ChatServerEX {
    private static Set<PrintWriter> clientWriters = new HashSet<>();
    private static Connection conn;

    public static void main(String[] args) {
        // Step 1: Connect to MySQL
       try {
    Class.forName("com.mysql.cj.jdbc.Driver");
    conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/chatdb", "root", "");
    System.out.println("✅ Connected to MySQL database chatdb");
} catch (Exception e) {
    System.out.println("❌ Database connection failed: " + e.getMessage());
    return;
}


        // Step 2: Start server
        try (ServerSocket serverSocket = new ServerSocket(1234)) {
            System.out.println("✅ Server started on port 1234...");
            System.out.println("Waiting for clients to connect...");

            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("Client connected: " + socket.getInetAddress());
                new ClientHandler(socket).start();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static synchronized void broadcast(String message) {
        for (PrintWriter writer : clientWriters) {
            writer.println(message);
        }
        System.out.println(message);
    }

    private static synchronized void saveMessage(String username, String message) {
        try {
            String sql = "INSERT INTO messages (username, message) VALUES (?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, message);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("⚠️ Could not save message: " + e.getMessage());
        }
    }

    private static class ClientHandler extends Thread {
        private Socket socket;
        private PrintWriter out;
        private BufferedReader in;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        public void run() {
            try {
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);
                clientWriters.add(out);

                String message;
                while ((message = in.readLine()) != null) {
                    broadcast(message);

                    // Extract username
                    int sep = message.indexOf(":");
                    if (sep > 0) {
                        String username = message.substring(0, sep).trim();
                        String msgText = message.substring(sep + 1).trim();
                        saveMessage(username, msgText);
                    }
                }

            } catch (IOException e) {
                System.out.println("Client disconnected: " + socket.getInetAddress());
            } finally {
                try { socket.close(); } catch (IOException e) {}
                clientWriters.remove(out);
            }
        }
    }
}
