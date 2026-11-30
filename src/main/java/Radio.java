public class Radio extends CommunicationDevice {
    private double frequency;
    private String band;
    private int range;
    private int volume;

    public Radio(String manufacturer, String model, double frequency, String band, int range, int volume){
        super(manufacturer, model);
        this.frequency = frequency;
        this.band = band;
        this.range = range;
        this.volume = volume;
    }

    public double getFrequency() {
        return frequency;
    }

    public String getBand() {
        return band;
    }

    public int getRange() {
        return range;
    }

    @Override
    public String sendMessage(Contact contact, String message) {
        if (!isTurnedOn()) {
            return "Радио выключено. Отправка невозможна";
        } else if (!isConnected()) {
            return "Радио не подключено";
        } else if (!hasContact(contact)) {
            return "Контакт не найден";
        } else if (message.isBlank()) {
            return "Сообщение пустое";
        } else {
            return "Радиосообщение отправлено контакту " + contact + " на частоте " + frequency + " МГц";
        }
    }
    public String volumeUp() {
        if (volume < 10) {
            volume++;
            return "Громкость: " + volume;
        } else {
            return "Максимальная громкость";
        }
    }

    public String volumeDown() {
        if (volume > 0) {
            volume--;
            return "Громкость: " + volume;
        } else {
            return "Минимальная громкость";
        }
    }

    public String randomizeVolume() {
        volume = (int) (Math.random() * 11);
        return "Случайная громкость: " + volume;
    }

    public String tuneFrequency(double newFrequency) {
        if (newFrequency > 0) {
            frequency = newFrequency;
            return "Новая частота: " + frequency + " МГц";
        } else {
            return "Некорректная частота";
        }
    }
    public int getVolume() {
        return volume;
    }


}
