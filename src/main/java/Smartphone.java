public class Smartphone extends CommunicationDevice {
    private int ram;
    private double screenSize;
    private double cameraMegaPixels;
    private int batteryLevel;
    public Smartphone(String manufacturer, String model, int ram, double screenSize, double cameraMegaPixels, int batteryLevel){
        super(manufacturer, model);
        this.ram = ram;
        this.screenSize = screenSize;
        this.cameraMegaPixels = cameraMegaPixels;
        this.batteryLevel = batteryLevel;
    }

    @Override
    public String sendMessage(Contact contact, String message) {
        if(!isTurnedOn()){
            return "Отправка невозможна, устройство выключено";
        }
        else if (!isConnected()){
            return "Отправка невозможна, нет подключения";
        }
        else if(!hasContact(contact)){
            return "Контакт не найден";
        }
        else if (message.isBlank()){
            return "Сообщение пустое";
        }
        else {
            return "Сообщение отправлено контакту " + contact;
        }
    }
    public int getRam() {
        return ram;
    }
    public double getScreenSize() {
        return screenSize;
    }
    public double getCameraMegaPixels() {
        return cameraMegaPixels;
    }
    public String randomizeBatteryLevel() {
        batteryLevel = (int) (Math.random() * 101);
        return "Новый уровень заряда: " + batteryLevel + "%";
    }

    public String useBattery() {
        if (batteryLevel > 0) {
            batteryLevel--;
            return "Заряд: " + batteryLevel + "%";
        } else {
            return "Батарея разряжена";
        }
    }
    public String chargeBattery() {
        if (batteryLevel >= 100) {
            return "Батарея уже полностью заряжена";
        } else {
            batteryLevel += 10;

            if (batteryLevel > 100) {
                batteryLevel = 100;
            }

            return "Заряд: " + batteryLevel + "%";
        }
    }
    public int getBatteryLevel() {
        return batteryLevel;
    }

}
