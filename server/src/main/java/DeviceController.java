import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.Objects;
import java.util.Set;
import java.util.LinkedHashSet;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class DeviceController {
    private final ConsoleView view;
    private final DeviceModel model;
    public DeviceController(ConsoleView view, DeviceModel model){
        this.view = view;
        this.model = model;
    }
    public void run(){
        DeviceFileReader fileReader = new DeviceFileReader();
        String currentFileName = "devices.txt"; // Имя файла по умолчанию

        model.addDevice(new Smartphone("Samsung", "S24", 12, 6.2, 50, 100));
        model.addDevice(new Radio("Baofeng", "UV-5R", 145.5, "VHF", 10, 5));
        model.addDevice(new SatellitePhone("Iridium", "Extreme", "Iridium-1", 80, 90));

        int choice;

        do {
            view.showMainMenu(currentFileName);

            choice = view.readInt("Выберите пункт: ", 0, 7);

            switch (choice) {
                case 1: {
                    view.showDevices(model.getDevices());
                    break;
                }

                case 2: {
                    view.showDeviceTypeMenu();
                    int type = view.readInt("Тип устройства: ", 1,3);

                    String manufacturer = view.readString( "Производитель: ", 1, 30);
                    String modelName = view.readString( "Модель: ", 1, 30);

                    if (type == 1) {
                        int ram = view.readInt( "RAM: ", 1,128);


                        double screenSize = view.readDouble( "Размер экрана (1-20): ", 1, 20);
                        double cameraMegaPixels = view.readDouble( "Мегапиксели камеры (1-500): ", 1, 500);
                        int batteryLevel = view.readInt( "Заряд батареи: ", 1,100);

                        model.addDevice(new Smartphone(manufacturer, modelName, ram, screenSize, cameraMegaPixels, batteryLevel));
                        view.showMessage("Смартфон добавлен");
                    }

                    else if (type == 2) {

                        double frequency = view.readDouble( "Частота (0.1-1000 МГц): ", 0.1, 1000);

                        String band = view.readString( "Диапазон: ", 1, 15);

                        int range = view.readInt( "Дальность: ", 0, 1_000_000_000 );

                        int volume = view.readInt( "Громкость: ", 1,100);

                        model.addDevice(new Radio(manufacturer, modelName, frequency, band, range, volume));
                        view.showMessage("Радио добавлено");
                    }

                    else if (type == 3) {

                        String satelliteName = view.readString( "Название спутника: ", 1, 32);


                        int signalStrength = view.readInt("Уровень сигнала(1-100): ",1,100);

                        int batteryLevel = view.readInt("Заряд батареи(1-100): ",1,100);

                        model.addDevice(new SatellitePhone(manufacturer, modelName, satelliteName, signalStrength, batteryLevel));
                        view.showMessage("Спутниковый телефон добавлен");
                    }

                    else {
                        view.showMessage("Нет такого типа");
                    }

                    break;
                }

                case 3: {

                    int deleteId = view.readInt( "Введите ID устройства: ",1, Integer.MAX_VALUE);

                    boolean removed = model.removeDevice(deleteId);

                    if (removed) {
                        view.showMessage("Устройство удалено");
                    } else {
                        view.showMessage("Устройство не найдено");
                    }

                    break;
                }

                case 4: {
                    int editId = view.readInt( "Введите ID устройства: ",1, Integer.MAX_VALUE);


                    CommunicationDevice foundDevice = model.findDeviceById(editId);

                    if (foundDevice == null) {
                        view.showMessage("Устройство не найдено");
                        break;
                    }

                    String manufacturer = view.readString( "Новый производитель: ", 1, 32 );

                    String modelName = view.readString( "Новая модель: ", 1, 32 );

                    foundDevice.setManufacturer(manufacturer);
                    foundDevice.setModel(modelName);

                    view.showMessage("Данные изменены");
                    break;
                }

                case 5: {
                    int id = view.readInt( "Введите ID устройства: ",1, Integer.MAX_VALUE);

                    CommunicationDevice device = model.findDeviceById(id);

                    if (device == null) {
                        view.showMessage("Устройство не найдено");
                        break;
                    }

                    int action;

                    do {

                        view.showDeviceActionMenu(device);

                        action = view.readInt( "Выберите действие: ",0, 12);

                        switch (action) {

                            case 1:
                                view.showMessage(device.turnOn());
                                break;

                            case 2:
                                view.showMessage(device.turnOff());
                                break;

                            case 3:
                                view.showMessage(device.connect());
                                break;

                            case 4:
                                view.showMessage(device.disconnect());
                                break;

                            case 5: {
                                String contact = view.readString( "Введите контакт: ", 1,32);
                                view.showMessage(device.addContact(new Contact(contact)));
                                break;
                            }

                            case 6: {
                                String contact = view.readString( "Введите контакт: ", 1,32);
                                view.showMessage(device.removeContact(contact));
                                break;
                            }

                            case 7:
                                view.showContacts(device.getContacts());
                                break;

                            case 8: {
                                String contact = view.readString( "Контакт: ", 1,32);


                                String message = view.readString( "Сообщение: ", 1,32);

                                view.showMessage(device.sendMessage(new Contact(contact), message));
                                break;
                            }

                            case 9: {
                                if (device instanceof Smartphone) {
                                    Smartphone phone = (Smartphone) device;
                                    view.showMessage(phone.randomizeBatteryLevel());
                                }

                                else if (device instanceof Radio) {
                                    Radio radio = (Radio) device;
                                    view.showMessage(radio.volumeUp());
                                }

                                else if (device instanceof SatellitePhone) {
                                    SatellitePhone phone = (SatellitePhone) device;
                                    view.showMessage(phone.randomizeSignalStrength());
                                }

                                break;
                            }

                            case 10: {
                                if (device instanceof Smartphone) {
                                    Smartphone phone = (Smartphone) device;
                                    view.showMessage(phone.useBattery());
                                }

                                else if (device instanceof Radio) {
                                    Radio radio = (Radio) device;
                                    view.showMessage(radio.volumeDown());
                                }

                                else if (device instanceof SatellitePhone) {
                                    SatellitePhone phone = (SatellitePhone) device;
                                    view.showMessage(phone.randomizeBatteryLevel());
                                }

                                break;
                            }

                            case 11: {
                                if (device instanceof Smartphone) {
                                    Smartphone phone = (Smartphone) device;
                                    view.showMessage(phone.chargeBattery());
                                }

                                else if (device instanceof Radio) {
                                    Radio radio = (Radio) device;
                                    view.showMessage(radio.randomizeVolume());
                                }

                                else if (device instanceof SatellitePhone) {
                                    SatellitePhone phone = (SatellitePhone) device;
                                    view.showMessage(phone.sendSOS());
                                }

                                break;
                            }

                            case 12: {
                                if (device instanceof Radio) {
                                    Radio radio = (Radio) device;


                                    double frequency = view.readDouble("Новая частота: ",1,1000);

                                    view.showMessage(radio.tuneFrequency(frequency));
                                }

                                else if (device instanceof SatellitePhone) {
                                    SatellitePhone phone = (SatellitePhone) device;
                                    view.showMessage(phone.cancelSOS());
                                }

                                break;
                            }

                            case 0:
                                break;

                            default:
                                view.showMessage("Нет такого действия");
                        }

                    } while (action != 0);

                    break;
                }
                case 6 : {
                    view.showMessage("Чтение из файла: " + currentFileName);
                    try(Reader reader = new FileReader(currentFileName)) {


                        List<CommunicationDevice> loadedDevices = fileReader.readFromFile(reader);

                        if (loadedDevices != null) {
                            if (loadedDevices.isEmpty()) {
                                view.showMessage("В файле не найдено устройств.");
                            } else {
                                model.addAllDevices(loadedDevices);
                                view.showMessage("\nСтатистика чтения");
                                view.showMessage("Количество найденных объектов: " + fileReader.getTotalDevices());
                                view.showMessage("Успешно прочитано свойств: " + fileReader.getSuccessfulProps());
                                view.showMessage("Не найдено свойств: " + fileReader.getMissingProps());
                                view.showMessage("Объекты добавлены в общий список.");
                            }
                        }
                    } catch (IOException e){
                        view.showMessage("Ошибка при чтении файла: " + e.getMessage());
                    }
                    break;
                }
                case 7: {
                    currentFileName = view.readString( "Введите новое имя файла (например, data.txt): ", 1, 100);
                    view.showMessage("Имя файла успешно изменено на: " + currentFileName);
                    break;
                }

                case 0:
                    view.showMessage("Выход");
                    break;

                default:
                    view.showMessage("Нет такого пункта");
            }

        } while (choice != 0);
    }
    public void run(String[] args){
        if (args.length == 0){
            run();
        }
        else {
            String command = args[0];
            switch (command) {
                case "--menu": {
                    if (args.length != 1) {
                        view.showMessage("Нужно: --menu");
                        return;
                    }

                    run();
                    break;
                }

                case "--show": {
                    if (args.length != 2) {
                        view.showMessage("Нужно: --show имя_файла");
                        return;
                    }

                    String fileName = args[1];
                    view.showMessage("Чтение файла :" + fileName);
                    List<CommunicationDevice> loadedDevices = readDevices(fileName);
                    if (loadedDevices == null) {
                        return;
                    }
                    view.showDevices(loadedDevices);

                    break;
                }
                case "--watch":{
                    if (args.length != 3) {
                        view.showMessage("Нужно: --watch имя_файла число");
                        return;
                    }
                    String watchFileName = args[1];
                    int interval;
                    try {
                        interval = Integer.parseInt(args[2]);
                    } catch (NumberFormatException e) {
                        view.showMessage("Введите число");
                        return;
                    }
                    if (interval <= 0) {
                        view.showMessage("Интервал должен быть больше нуля");
                        return;
                    }
                    view.showMessage("Имя файла: " + watchFileName + "\nИнтервал: " + interval + " секунд");
                    watchDevices(watchFileName, interval);
                    break;
                }
                case "--replace": {
                    if (args.length != 3) {
                        view.showMessage(
                                "Нужно: --replace исходный_файл целевой_файл");
                        return;
                    }

                    try {
                        Path source = Path.of(args[1]);
                        Path target = Path.of(args[2]);

                        Files.copy(source, target,
                                StandardCopyOption.REPLACE_EXISTING);

                        view.showMessage("Файл успешно заменён");

                    } catch (IOException e) {
                        view.showMessage("Ошибка замены файла: "
                                + e.getMessage());
                    }

                    break;
                }
                case "--csv": {
                    if (args.length != 3) {
                        view.showMessage(
                                "Нужно: --csv имя_файла интервал");
                        return;
                    }

                    String csvFileName = args[1];
                    int csvInterval;

                    try {
                        csvInterval = Integer.parseInt(args[2]);
                    } catch (NumberFormatException e) {
                        view.showMessage("Введите целое число");
                        return;
                    }

                    if (csvInterval <= 0) {
                        view.showMessage(
                                "Интервал должен быть больше нуля");
                        return;
                    }

                    logDevices(csvFileName, csvInterval);
                    break;
                }

                case "--help":

                    view.showHelp();
                    break;

                default:
                    view.showMessage("Неизвестная команда");
                    view.showHelp();
                    break;
            }
        }

    }
    private List<CommunicationDevice> readDevices(String fileName){
        DeviceFileReader fileReader = new DeviceFileReader();
        try (Reader reader = new FileReader(fileName)){
            return fileReader.readFromFile(reader);
        } catch (IOException e){
            view.showMessage("Ошибка при чтении файла: " + e.getMessage());
            return null;
        }
    }
    private void logDevices(String fileName, int interval) {

        Map<String, String> previousSnapshot = null;
        CsvLogger logger = new CsvLogger("changes.csv");
        try {
            logger.initialize();
        } catch (IOException e){
            view.showMessage("Ошибка создания CSV: " + e.getMessage());
            return;
        }

        while (true) {
            view.showMessage("Чтение файла: " + fileName);

            List<CommunicationDevice> loadedDevices =
                    readDevices(fileName);

            if (loadedDevices != null) {

                Map<String, String> currentSnapshot =
                        createSnapshot(loadedDevices);

                if (previousSnapshot == null) {
                    view.showMessage("Первое чтение файла");

                    model.replaceDevices(loadedDevices);
                    view.showFileDevices(model.getDevices());

                } else if (!currentSnapshot.equals(previousSnapshot)) {

                    view.showMessage("Обнаружены изменения!");
                    showChanges(previousSnapshot, currentSnapshot, fileName, logger);
                    model.replaceDevices(loadedDevices);
                    view.showFileDevices(model.getDevices());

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
    private void watchDevices(String fileName, int interval) {

        while (true) {

            view.showMessage("Чтение файла: " + fileName);

            List<CommunicationDevice> loadedDevices =
                    readDevices(fileName);

            if (loadedDevices != null) {
                model.replaceDevices(loadedDevices);
                view.showFileDevices(model.getDevices());
            }

            try {
                Thread.sleep(interval * 1000L);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
    private Map<String, String> createSnapshot(List<CommunicationDevice> devices) {

        Map<String, String> snapshot = new LinkedHashMap<>();

        for (int i = 0; i < devices.size(); i++) {

            CommunicationDevice device = devices.get(i);
            String key = (i + 1) + ".";

            snapshot.put(key + "Type", device.getClass().getSimpleName());
            snapshot.put(key + "Manufacturer", device.getManufacturer());
            snapshot.put(key + "Model", device.getModel());

            if (device instanceof Smartphone phone) {
                snapshot.put(key + "RAM", String.valueOf(phone.getRam()));
                snapshot.put(key + "ScreenSize", String.valueOf(phone.getScreenSize()));
                snapshot.put(key + "CameraMegaPixels", String.valueOf(phone.getCameraMegaPixels()));
                snapshot.put(key + "BatteryLevel", String.valueOf(phone.getBatteryLevel()));

            } else if (device instanceof Radio radio) {
                snapshot.put(key + "Frequency", String.valueOf(radio.getFrequency()));
                snapshot.put(key + "Band", radio.getBand());
                snapshot.put(key + "Range", String.valueOf(radio.getRange()));
                snapshot.put(key + "Volume", String.valueOf(radio.getVolume()));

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
    private void showChanges(Map<String, String> previousSnapshot,
                                     Map<String, String> currentSnapshot, String fileName,
                                        CsvLogger logger){
        Set<String> keys = new LinkedHashSet<>();
        keys.addAll(previousSnapshot.keySet());
        keys.addAll(currentSnapshot.keySet());
        for (String key: keys) {

            String oldValue = previousSnapshot.get(key);
            String newValue = currentSnapshot.get(key);

            if (!Objects.equals(oldValue, newValue)) {
                view.showMessage(key+ ": " + oldValue + " -> " + newValue);
                try {
                    logger.logChange(fileName,key,oldValue,newValue);
                } catch (IOException e){
                    view.showMessage("Ошибка записи в CSV: " + e.getMessage());
                }
            }
        }
    }

}
