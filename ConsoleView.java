import java.util.Scanner;


public class ConsoleView {
    private final Scanner scanner = new Scanner(System.in);
    public void showDeviceDetails(CommunicationDevice device) {
        System.out.println("Производитель: " + device.getManufacturer());
        System.out.println("Модель: " + device.getModel());

        if (device instanceof Smartphone) {
            Smartphone phone = (Smartphone) device;
            System.out.println("RAM: " + phone.getRam() + " ГБ");
            System.out.println("Размер экрана: " + phone.getScreenSize() + " дюйма");
            System.out.println("Камера: " + phone.getCameraMegaPixels() + " Мп");
            System.out.println("Заряд батареи: " + phone.getBatteryLevel() + "%");
        } else if (device instanceof Radio) {
            Radio radio = (Radio) device;
            System.out.println("Частота: " + radio.getFrequency() + " МГц");
            System.out.println("Диапазон: " + radio.getBand());
            System.out.println("Дальность: " + radio.getRange());
            System.out.println("Громкость: " + radio.getVolume());
        } else if (device instanceof SatellitePhone) {
            SatellitePhone phone = (SatellitePhone) device;
            System.out.println("Спутник: " + phone.getSatelliteName());
            System.out.println("Уровень сигнала: " + phone.getSignalStrength() + "%");
            System.out.println("Заряд батареи: " + phone.getBatteryLevel() + "%");
            System.out.println("Режим SOS: " + (phone.isEmergencyMode() ? "включен" : "выключен"));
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
}
