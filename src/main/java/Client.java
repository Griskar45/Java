import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.StringReader;
import java.net.Socket;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.Set;
import java.util.LinkedHashSet;
import java.util.Objects;

public class Client {
    public static void main(String[] args) {

        ConsoleView view = new ConsoleView();

        if (args.length == 1 && args[0].equals("--help")) {
            view.showHelp();
            return;
        }

        if (args.length == 2 && args[0].equals("--show")) {

            List<CommunicationDevice> devices =
                    readDevices(args[1], view);

            if (devices != null) {
                view.showDevices(devices);
            }

        } else if (args.length == 3 && args[0].equals("--watch")) {

            int interval;

            try {
                interval = Integer.parseInt(args[2]);
            } catch (NumberFormatException e) {
                view.showMessage("Введите целое число");
                return;
            }

            if (interval <= 0) {
                view.showMessage("Интервал должен быть больше нуля");
                return;
            }

            watchDevices(args[1], interval, view);

        } else {

            String msg = request(args, view);

            if (msg != null) {
                view.showMessage(msg);
            }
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
    private static List<CommunicationDevice> readDevices (String fileName, ConsoleView view) {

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
    private static void watchDevices(String fileName, int interval, ConsoleView view) {
        while (true){
            List<CommunicationDevice> devices = readDevices(fileName,view);
            if(devices != null){
                view.showFileDevices(devices);
                try {
                    Thread.sleep(interval * 1000L);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }

        }
    }
}
