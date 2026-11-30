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
        System.out.println("Производитель: " + device.getManufacturer());
        System.out.println("Модель: " + device.getModel());

        if (device instanceof Smartphone) {
            Smartphone phone = (Smartphone) device;
            System.out.println("RAM: " + phone.getRam() + " ГБ");
            System.out.println("Размер экрана: " + phone.getScreenSize() + " дюйма");
            System.out.println("Камера: " + phone.getCameraMegaPixels() + " Мп");
            System.out.println("Заряд батареи: " + phone.getBatteryLevel() + "%\n");

        } else if (device instanceof Radio) {
            Radio radio = (Radio) device;
            System.out.println("Частота: " + radio.getFrequency() + " МГц");
            System.out.println("Диапазон: " + radio.getBand());
            System.out.println("Дальность: " + radio.getRange());
            System.out.println("Громкость: " + radio.getVolume() + "\n");
        } else if (device instanceof SatellitePhone) {
            SatellitePhone phone = (SatellitePhone) device;
            System.out.println("Спутник: " + phone.getSatelliteName());
            System.out.println("Уровень сигнала: " + phone.getSignalStrength() + "%");
            System.out.println("Заряд батареи: " + phone.getBatteryLevel() + "%");
            System.out.println("Режим SOS: " + (phone.isEmergencyMode() ? "включен\n" : "выключен\n"));
        }
    }
    public int readInt(String text, int min, int max) {
        while (true) {
            System.out.print(text);
            String input = scanner.nextLine().trim();

            try {
                int value = Integer.parseInt(input);

                if (value < min || value > max) {
                    System.out.println("Введите число от " + min + " до " + max);
                } else {
                    return value;
                }

            } catch (NumberFormatException e) {
                System.out.println("Нужно ввести целое число");
            }
        }
    }
    public double readDouble(String text, double min, double max) {
        while (true) {
            System.out.print(text);
            String input = scanner.nextLine().trim().replace(',', '.');

            try {
                double value = Double.parseDouble(input);

                if (value < min || value > max) {
                    System.out.println("Введите число от " + min + " до " + max);
                } else {
                    return value;
                }

            } catch (NumberFormatException e) {
                System.out.println("Нужно ввести число");
            }
        }
    }
    public String readString(String text, int minLength, int maxLength) {
        while (true) {
            System.out.print(text);
            String value = scanner.nextLine().trim();

            if (value.length() < minLength) {
                System.out.println("Слишком короткое значение");
            } else if (value.length() > maxLength) {
                System.out.println("Максимум символов: " + maxLength);
            } else {
                return value;
            }
        }
    }
    public void showMainMenu(String currentFileName) {
        System.out.println("\n=== МЕНЮ ===");
        System.out.println("1. Показать устройства");
        System.out.println("2. Добавить устройство");
        System.out.println("3. Удалить устройство");
        System.out.println("4. Изменить устройство");
        System.out.println("5. Работа с устройством");
        System.out.println("6. Прочитать устройства из файла (" + currentFileName + ")");
        System.out.println("7. Изменить имя файла");
        System.out.println("0. Выход");
    }
    public void showDeviceTypeMenu(){
        System.out.println("1. Смартфон");
        System.out.println("2. Радио");
        System.out.println("3. Спутниковый телефон");
    }

    public void showDeviceActionMenu(CommunicationDevice device) {
        System.out.println("\nУстройство: " + describeDevice(device));
        showDeviceDetails(device);
        System.out.println("1. Включить");
        System.out.println("2. Выключить");
        System.out.println("3. Подключиться к сети");
        System.out.println("4. Отключиться от сети");
        System.out.println("5. Добавить контакт");
        System.out.println("6. Удалить контакт");
        System.out.println("7. Показать контакты");
        System.out.println("8. Отправить сообщение");

        if (device instanceof Smartphone) {
            System.out.println("9. Случайный заряд батареи");
            System.out.println("10. Потратить заряд");
            System.out.println("11. Зарядить телефон");
        }

        else if (device instanceof Radio) {
            System.out.println("9. Увеличить громкость");
            System.out.println("10. Уменьшить громкость");
            System.out.println("11. Случайная громкость");
            System.out.println("12. Изменить частоту");
        }

        else if (device instanceof SatellitePhone) {
            System.out.println("9. Случайный уровень сигнала");
            System.out.println("10. Случайный заряд батареи");
            System.out.println("11. Отправить SOS");
            System.out.println("12. Отменить SOS");
        }

        System.out.println("0. Назад");
    }
    public void showMessage(String message){
        System.out.println(message);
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
