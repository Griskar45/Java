import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.Socket;
import java.io.IOException;

public class Client {
    public static void main(String[] args) {

        try (Socket socket = new Socket("127.0.0.1", 9090)) {
            System.out.println("Подключение к серверу установлено");

            DataInputStream input = new DataInputStream(socket.getInputStream());
            DataOutputStream output = new DataOutputStream(socket.getOutputStream());
            output.writeInt(args.length);
            for (String arg : args) {
                output.writeUTF(arg);
            }
            output.flush();
            String msg = input.readUTF();
            System.out.println(msg);

        } catch (IOException e) {
            System.out.println("Ошибка подключения: " + e.getMessage());
        }
    }
}
