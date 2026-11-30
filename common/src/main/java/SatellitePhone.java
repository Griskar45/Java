 public class SatellitePhone extends CommunicationDevice {

        private String satelliteName;
        private int signalStrength;
        private int batteryLevel;
        private boolean emergencyMode;

        public SatellitePhone(String manufacturer, String model, String satelliteName, int signalStrength, int batteryLevel) {
            super(manufacturer, model);
            this.satelliteName = satelliteName;
            this.signalStrength = signalStrength;
            this.batteryLevel = batteryLevel;
            this.emergencyMode = false;
        }

        public String getSatelliteName() {
            return satelliteName;
        }

        public int getSignalStrength() {
            return signalStrength;
        }

        public int getBatteryLevel() {
            return batteryLevel;
        }

        public boolean isEmergencyMode() {
            return emergencyMode;
        }

        public String randomizeSignalStrength() {
            signalStrength = (int) (Math.random() * 101);
            return "Новый уровень сигнала: " + signalStrength + "%";
        }

        public String randomizeBatteryLevel() {
            batteryLevel = (int) (Math.random() * 101);
            return "Новый уровень заряда: " + batteryLevel + "%";
        }

        public String sendSOS() {
            if (!isTurnedOn()) {
                return "Телефон выключен";
            } else if (batteryLevel <= 0) {
                return "Батарея разряжена";
            } else if (signalStrength <= 0) {
                return "Нет спутникового сигнала";
            } else {
                emergencyMode = true;
                return "SOS отправлен через спутник " + satelliteName;
            }
        }

        public String cancelSOS() {
            if (!emergencyMode) {
                return "Режим SOS не включен";
            } else {
                emergencyMode = false;
                return "Режим SOS отключен";
            }
        }

        @Override
        public String sendMessage(Contact contact, String message) {
            if (!isTurnedOn()) {
                return "Спутниковый телефон выключен";
            } else if (!isConnected()) {
                return "Телефон не подключен";
            } else if (batteryLevel <= 0) {
                return "Батарея разряжена";
            } else if (signalStrength <= 0) {
                return "Нет спутникового сигнала";
            } else if (!hasContact(contact)) {
                return "Контакт не найден";
            } else if (message.isBlank()) {
                return "Сообщение пустое";
            } else {
                return "Спутниковое сообщение отправлено контакту " + contact + " через спутник " + satelliteName;
            }
        }
    }

