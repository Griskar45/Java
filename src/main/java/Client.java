import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.StringReader;
import java.net.Socket;
import java.io.IOException;
import java.util.List;

public class Client {
    public static void main(String[] args) {
        ConsoleView view = new ConsoleView();
        if (args.length == 1 && args[0].equals("--help")) {
            view.showHelp();
            return;
        }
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
            if (success && args.length == 2 && args[0].equals("--show")) {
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
    private static String request(String[] args, ConsoleView view) {

        try (Socket socket = new Socket("127.0.0.1", 9090)) {

            DataInputStream input =
                    new DataInputStream(socket.getInputStream());

            DataOutputStream output =
                    new DataOutputStream(socket.getOutputStream());

            output.writeInt(args.length);

            for (String arg : args) {
                output.writeUTF(arg);
            }

            output.flush();

            boolean success = input.readBoolean();
            String msg = input.readUTF();

            if (success) {
                return msg;
            } else {
                view.showMessage(msg);
                return null;
            }

        } catch (IOException e) {
            view.showMessage("Ошибка подключения: " + e.getMessage());
            return null;
        }
    }
    private static List<CommunicationDevice> readDevices(String fileName, ConsoleView view) {

        String msg = request(
                new String[]{"--show", fileName}, view);

        if (msg == null) {
            return null;
        }

        try {
            DeviceFileReader fileReader = new DeviceFileReader();

            return fileReader.readFromFile(new StringReader(msg));

        } catch (IOException e) {
            view.showMessage("Ошибка чтения данных: " + e.getMessage());
            return null;
        }
    }
}
