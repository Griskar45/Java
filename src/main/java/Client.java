import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.StringReader;
import java.net.Socket;
import java.io.IOException;
import java.util.List;

public class Client {
    public static void main(String[] args) {
        ConsoleView view = new ConsoleView();
        try (Socket socket = new Socket("127.0.0.1", 9090)) {
            view.showMessage("Подключение к серверу установлено");

            DataInputStream input = new DataInputStream(socket.getInputStream());
            DataOutputStream output = new DataOutputStream(socket.getOutputStream());
            output.writeInt(args.length);
            for (String arg : args) {
                output.writeUTF(arg);
            }
            output.flush();
            boolean success = input.readBoolean();
            String msg = input.readUTF();
            if (success) {
                DeviceFileReader fileReader = new DeviceFileReader();

                List<CommunicationDevice> devices = fileReader.readFromFile(new StringReader(msg));

                view.showDevices(devices);

            } else {
                view.showMessage(msg);
            }
        } catch (IOException e) {
            view.showMessage("Ошибка подключения: " + e.getMessage());
        }
    }
}
