import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.*;

import static java.lang.Integer.parseInt;

public class Client {
    private static String host;
    private static int port;

    private static void loadConfig() throws IOException{
        Properties properties = new Properties();
        try (Reader reader = new FileReader("application.properties")){
            properties.load(reader);
            host = properties.getProperty("server.host");
            port = parseInt(properties.getProperty("server.port"));
        }
    }
    public static void main(String[] args) {

        ConsoleView view = new ConsoleView();
        if (args.length == 1 && args[0].equals("--help")) {
            view.showHelp();
            return;
        }

        try {
            loadConfig();
        } catch (IOException | NumberFormatException e) {
            view.showMessage("Ошибка загрузки конфигурации: " + e.getMessage());
            return;
        }
        if (args.length == 0 ||
                (args.length == 1 && args[0].equals("--menu"))) {
            menu(view);
            return;
        }
        if (args.length == 2 && args[0].equals("--show")) {

            List<CommunicationDevice> devices =
                    readDevices(args[1], view);

            if (devices != null) {
                view.showDevices(devices);
            }

        } else if (args.length == 3 && (args[0].equals("--watch") || args[0].equals("--csv"))) {

            int interval;

            try {
                interval = parseInt(args[2]);
            } catch (NumberFormatException e) {
                view.showMessage("Введите целое число");
                return;
            }

            if (interval <= 0) {
                view.showMessage("Интервал должен быть больше нуля");
                return;
            }

            if (args[0].equals("--watch")) {
                watchDevices(args[1], interval, view);
            } else {
                logDevices(args[1], interval, view);
            }

        } else {

            String msg = request(args, view);

            if (msg != null) {
                view.showMessage(msg);
            }
        }
    }
    private static String request(String[] args, ConsoleView view) {

        try (Socket socket = new Socket(host, port)) {

            DataInputStream input = new DataInputStream(socket.getInputStream());

            DataOutputStream output = new DataOutputStream(socket.getOutputStream());

            NetworkUtils.writeStrings(output, args);

            byte[] data = NetworkUtils.readFrame(input);

            DataInputStream frame = new DataInputStream(
                    new ByteArrayInputStream(data));

            boolean success = frame.readBoolean();

            String msg = new String(
                    frame.readAllBytes(), StandardCharsets.UTF_8);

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
            }
            try {
                Thread.sleep(interval * 1000L);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }

        }
    }
    private static Map<String, String> createSnapshot(List<CommunicationDevice> devices) {

        Map<String, String> snapshot = new LinkedHashMap<>();

        for (int i = 0; i < devices.size(); i++) {

            CommunicationDevice device = devices.get(i);
            String key = (i + 1) + ".";

            snapshot.put(key + "Type",
                    device.getClass().getSimpleName());

            snapshot.put(key + "Manufacturer",
                    device.getManufacturer());

            snapshot.put(key + "Model",
                    device.getModel());

            if (device instanceof Smartphone phone) {

                snapshot.put(key + "RAM",
                        String.valueOf(phone.getRam()));

                snapshot.put(key + "ScreenSize",
                        String.valueOf(phone.getScreenSize()));

                snapshot.put(key + "CameraMegaPixels",
                        String.valueOf(phone.getCameraMegaPixels()));

                snapshot.put(key + "BatteryLevel",
                        String.valueOf(phone.getBatteryLevel()));

            } else if (device instanceof Radio radio) {

                snapshot.put(key + "Frequency",
                        String.valueOf(radio.getFrequency()));

                snapshot.put(key + "Band", radio.getBand());

                snapshot.put(key + "Range",
                        String.valueOf(radio.getRange()));

                snapshot.put(key + "Volume",
                        String.valueOf(radio.getVolume()));

            } else if (device instanceof SatellitePhone phone) {

                snapshot.put(key + "SatelliteName",
                        phone.getSatelliteName());

                snapshot.put(key + "SignalStrength",
                        String.valueOf(phone.getSignalStrength()));

                snapshot.put(key + "BatteryLevel",
                        String.valueOf(phone.getBatteryLevel()));
            }
        }

        return snapshot;
    }
    private static void showChanges(Map<String, String> previousSnapshot, Map<String, String> currentSnapshot,
            String fileName, CsvLogger logger, ConsoleView view) {

        Set<String> keys = new LinkedHashSet<>();

        keys.addAll(previousSnapshot.keySet());
        keys.addAll(currentSnapshot.keySet());

        for (String key : keys) {

            String oldValue = previousSnapshot.get(key);
            String newValue = currentSnapshot.get(key);

            if (!Objects.equals(oldValue, newValue)) {

                view.showMessage(
                        key + ": " + oldValue + " -> " + newValue);

                try {
                    logger.logChange(
                            fileName, key, oldValue, newValue);

                } catch (IOException e) {
                    view.showMessage(
                            "Ошибка записи в CSV: " + e.getMessage());
                }
            }
        }
    }
    private static void logDevices(String fileName, int interval, ConsoleView view) {

        Map<String, String> previousSnapshot = null;

        CsvLogger logger = new CsvLogger("changes.csv");

        try {
            logger.initialize();
        } catch (IOException e) {
            view.showMessage("Ошибка создания CSV: " + e.getMessage());
            return;
        }

        while (true) {

            List<CommunicationDevice> devices =
                    readDevices(fileName, view);

            if (devices != null) {

                Map<String, String> currentSnapshot =
                        createSnapshot(devices);

                if (previousSnapshot == null) {

                    view.showMessage("Первое чтение файла");
                    view.showFileDevices(devices);

                } else if (!currentSnapshot.equals(previousSnapshot)) {

                    view.showMessage("Обнаружены изменения!");

                    showChanges(
                            previousSnapshot,
                            currentSnapshot,
                            fileName,
                            logger,
                            view);

                    view.showFileDevices(devices);

                } else {
                    view.showMessage("Изменений нет");
                }

                previousSnapshot = currentSnapshot;
            }

            try {
                Thread.sleep(interval * 1000L);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
    private static void menu(ConsoleView view) {

        try (Socket socket = new Socket(host, port)) {

            DataInputStream input = new DataInputStream(socket.getInputStream());

            DataOutputStream output = new DataOutputStream(socket.getOutputStream());

            NetworkUtils.writeStrings(output, "--menu");

            while (true) {

                String[] message = NetworkUtils.readStrings(input);

                String type = message[0];

                switch (type) {

                    case "TEXT":
                        view.showMessage(message[1]);
                        break;

                    case "INPUT":
                        String someMsg = view.readLine(message[1]);
                        NetworkUtils.writeStrings(output, someMsg);
                        break;

                    case "END":
                        return;
                }
            }


        } catch (IOException e) {
            view.showMessage("Ошибка подключения: " + e.getMessage());
        }
    }
}
