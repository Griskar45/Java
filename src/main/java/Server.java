import java.io.FileReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.io.IOException;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.util.Arrays;
import java.util.List;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.io.UncheckedIOException;

public class Server {
    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(9090)) {
            System.out.println("Сервер запущен");
            while (true) {
                try (Socket socket = serverSocket.accept()) {
                    System.out.println("Подключение установлено");

                    DataInputStream input = new DataInputStream(socket.getInputStream());

                    DataOutputStream output = new DataOutputStream(socket.getOutputStream());

                    int msg = input.readInt();
                    String[] consArgs = new String[msg];

                    for (int i = 0; i < consArgs.length; i++) {
                        consArgs[i] = input.readUTF();
                    }

                    System.out.println(Arrays.toString(consArgs));

                    if (consArgs.length == 1 && consArgs[0].equals("--menu")) {

                        ConsoleView menuView = new ConsoleView(input, output);
                        DeviceModel model = new DeviceModel();

                        DeviceController controller =
                                new DeviceController(menuView, model);

                        controller.run();

                        output.writeUTF("END");

                    } else if (consArgs.length == 2 && consArgs[0].equals("--show")) {

                        String fileName = consArgs[1];
                        String response;
                        boolean success;

                        try (FileReader reader = new FileReader(fileName)) {

                            DeviceFileReader fileReader = new DeviceFileReader();

                            List<CommunicationDevice> devices =
                                    fileReader.readFromFile(reader);

                            response = encodeDevices(devices);
                            success = true;

                            } catch (IOException e) {
                            response = "Ошибка чтения файла: " + e.getMessage();
                            success = false;
                            }

                        output.writeBoolean(success);
                        output.writeUTF(response);

                        } else if (consArgs.length == 3 && consArgs[0].equals("--replace")) {

                        try {
                            Path source = Path.of(consArgs[1]);
                            Path target = Path.of(consArgs[2]);

                            Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);

                            output.writeBoolean(true);
                            output.writeUTF("Файл успешно заменён");

                        } catch (IOException e) {
                            output.writeBoolean(false);
                            output.writeUTF("Ошибка замены файла: " + e.getMessage());
                        }
                    }  else {
                        output.writeBoolean(false);
                        output.writeUTF("Неизвестная или некорректная команда");
                    }

                    output.flush();

                } catch (IOException | UncheckedIOException e) {
                    System.out.println("Ошибка клиента: " + e.getMessage());
                }
            }

        } catch (IOException e) {
            System.out.println("Ошибка сервера: " + e.getMessage());
        }
    }

    private static String encodeDevices(List<CommunicationDevice> devices) {
        StringBuilder result = new StringBuilder();

        for (CommunicationDevice device : devices) {

            result.append("Type: ").append(device.getClass().getSimpleName()).append("\n");

            result.append("Manufacturer: ").append(device.getManufacturer()).append("\n");

            result.append("Model: ").append(device.getModel()).append("\n");

            if (device instanceof Smartphone phone) {

                result.append("RAM: ").append(phone.getRam()).append("\n");

                result.append("ScreenSize: ").append(phone.getScreenSize()).append("\n");

                result.append("Camera: ").append(phone.getCameraMegaPixels()).append("\n");

                result.append("Battery: ").append(phone.getBatteryLevel()).append("\n");

            } else if (device instanceof Radio radio) {

                result.append("Frequency: ").append(radio.getFrequency()).append("\n");

                result.append("Band: ").append(radio.getBand()).append("\n");

                result.append("Range: ").append(radio.getRange()).append("\n");

                result.append("Volume: ").append(radio.getVolume()).append("\n");

            } else if (device instanceof SatellitePhone phone) {

                result.append("SatelliteName: ").append(phone.getSatelliteName()).append("\n");

                result.append("SignalStrength: ").append(phone.getSignalStrength()).append("\n");

                result.append("Battery: ").append(phone.getBatteryLevel()).append("\n");
            }

            result.append("\n");
        }

        return result.toString();
    }
}
