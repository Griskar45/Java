public class ConsoleView {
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
}
