import java.util.List;
import java.util.Scanner;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;


public class ConsoleView {
    private final Scanner scanner;
    private final DataInputStream input;
    private final DataOutputStream output;

    public ConsoleView() {
        scanner = new Scanner(System.in);
        input = null;
        output = null;
    }

    public ConsoleView(DataInputStream input, DataOutputStream output) {
        this.input = input;
        this.output = output;
        scanner = null;
    }
    public void showDeviceDetails(CommunicationDevice device) {
        showMessage("Производитель: " + device.getManufacturer());
        showMessage("Модель: " + device.getModel());

        if (device instanceof Smartphone) {
            Smartphone phone = (Smartphone) device;
            showMessage("RAM: " + phone.getRam() + " ГБ");
            showMessage("Размер экрана: " + phone.getScreenSize() + " дюйма");
            showMessage("Камера: " + phone.getCameraMegaPixels() + " Мп");
            showMessage("Заряд батареи: " + phone.getBatteryLevel() + "%\n");

        } else if (device instanceof Radio) {
            Radio radio = (Radio) device;
            showMessage("Частота: " + radio.getFrequency() + " МГц");
            showMessage("Диапазон: " + radio.getBand());
            showMessage("Дальность: " + radio.getRange());
            showMessage("Громкость: " + radio.getVolume() + "\n");
        } else if (device instanceof SatellitePhone) {
            SatellitePhone phone = (SatellitePhone) device;
            showMessage("Спутник: " + phone.getSatelliteName());
            showMessage("Уровень сигнала: " + phone.getSignalStrength() + "%");
            showMessage("Заряд батареи: " + phone.getBatteryLevel() + "%");
            showMessage("Режим SOS: " + (phone.isEmergencyMode() ? "включен\n" : "выключен\n"));
        }
    }
    public int readInt(String text, int min, int max) {
        while (true) {
            String input = readLine(text).trim();

            try {
                int value = Integer.parseInt(input);

                if (value < min || value > max) {
                    showMessage("Введите число от " + min + " до " + max);
                } else {
                    return value;
                }

            } catch (NumberFormatException e) {
                showMessage("Нужно ввести целое число");
            }
        }
    }
    public double readDouble(String text, double min, double max) {
        while (true) {
            String input = readLine(text).trim().replace(',', '.');

            try {
                double value = Double.parseDouble(input);

                if (value < min || value > max) {
                    showMessage("Введите число от " + min + " до " + max);
                } else {
                    return value;
                }

            } catch (NumberFormatException e) {
                showMessage("Нужно ввести число");
            }
        }
    }
    public String readString(String text, int minLength, int maxLength) {
        while (true) {
            System.out.print(text);
            String value = readLine(text).trim();

            if (value.length() < minLength) {
                showMessage("Слишком короткое значение");
            } else if (value.length() > maxLength) {
                showMessage("Максимум символов: " + maxLength);
            } else {
                return value;
            }
        }
    }
    public void showMainMenu(String currentFileName) {
        showMessage("\n=== МЕНЮ ===");
        showMessage("1. Показать устройства");
        showMessage("2. Добавить устройство");
        showMessage("3. Удалить устройство");
        showMessage("4. Изменить устройство");
        showMessage("5. Работа с устройством");
        showMessage("6. Прочитать устройства из файла (" + currentFileName + ")");
        showMessage("7. Изменить имя файла");
        showMessage("0. Выход");
    }
    public void showDeviceTypeMenu(){
        showMessage("1. Смартфон");
        showMessage("2. Радио");
        showMessage("3. Спутниковый телефон");
    }

    public void showDeviceActionMenu(CommunicationDevice device) {
        showMessage("\nУстройство: " + describeDevice(device));
        showDeviceDetails(device);
        showMessage("1. Включить");
        showMessage("2. Выключить");
        showMessage("3. Подключиться к сети");
        showMessage("4. Отключиться от сети");
        showMessage("5. Добавить контакт");
        showMessage("6. Удалить контакт");
        showMessage("7. Показать контакты");
        showMessage("8. Отправить сообщение");

        if (device instanceof Smartphone) {
            showMessage("9. Случайный заряд батареи");
            showMessage("10. Потратить заряд");
            showMessage("11. Зарядить телефон");
        }

        else if (device instanceof Radio) {
            showMessage("9. Увеличить громкость");
            showMessage("10. Уменьшить громкость");
            showMessage("11. Случайная громкость");
            showMessage("12. Изменить частоту");
        }

        else if (device instanceof SatellitePhone) {
            showMessage("9. Случайный уровень сигнала");
            showMessage("10. Случайный заряд батареи");
            showMessage("11. Отправить SOS");
            showMessage("12. Отменить SOS");
        }

        showMessage("0. Назад");
    }
    public void showMessage(String message) {
        if (output == null) {
            System.out.println(message);
        } else {
            sendMenuMessage("TEXT", message);
        }
    }
    private void sendMenuMessage(String type, String message) {
        try {
            output.writeUTF(type);
            output.writeUTF(message);
            output.flush();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
    public String readLine(String text) {
        if (input == null) {
            System.out.print(text);
            return scanner.nextLine();
        }

        sendMenuMessage("INPUT", text);

        try {
            return input.readUTF();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
    private String describeDevice(CommunicationDevice device) {
        return "ID: " + device.getId() +
                ", тип: " + device.getClass().getSimpleName() +
                ", включено: " + device.isTurnedOn() +
                ", подключено: " + device.isConnected();
    }

    public void showContacts(List<Contact> contacts) {
        if (contacts.isEmpty()) {
            showMessage("Список контактов пуст");
        } else {
            for (Contact contact : contacts) {
                showMessage(contact.name());
            }
        }
    }

    public void showDevices(List<CommunicationDevice> devices){
        if(devices.isEmpty()){
            showMessage("Список пуст");
            return;
        }
        for(CommunicationDevice device: devices){
            showMessage(describeDevice(device));
            showDeviceDetails(device);
        }
    }
    public void showFileDevices(List<CommunicationDevice> devices) {
        if (devices.isEmpty()) {
            showMessage("Список пуст");
            return;
        }

        for (int i = 0; i < devices.size(); i++) {
            CommunicationDevice device = devices.get(i);

            showMessage("ID: " + (i + 1) + ", тип: " + device.getClass().getSimpleName());

            showDeviceDetails(device);
        }
    }
    public void showHelp() {
        showMessage("СПРАВКА");
        showMessage("--show <файл> - разовый вывод устройств");
        showMessage("--replace <источник> <назначение> - замена файла");
        showMessage("--watch <файл> <интервал> - циклический вывод");
        showMessage("--csv <файл> <интервал> - запись изменений в CSV");
        showMessage("--menu - интерактивное меню ЛР4");
        showMessage("--help - справка");
        showMessage("");
        showMessage("Интервал указывается в секундах.");
        showMessage("Журнал изменений: changes.csv");
        showMessage("Остановка циклических режимов: Ctrl+C");
    }
}
