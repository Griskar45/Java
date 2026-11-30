import java.util.ArrayList;
import java.util.List;

public abstract class CommunicationDevice {
    private int id;
    private String manufacturer;
    private String model;
    private List<Contact> contacts;
    private boolean connected;
    private static int nextId = 1;
    private boolean turnedOn;
    public CommunicationDevice(String manufacturer, String model){
        this.model = model;
        this.manufacturer = manufacturer;
        id = nextId;
        nextId++;
        this.contacts = new ArrayList<>();
        this.connected = false;
        this.turnedOn = false;
    }
    public int getId(){
        return id;
    }

    public String getManufacturer(){
        return manufacturer;
    }
    public String getModel(){
        return model;
    }
    public boolean isConnected(){
        return connected;
    }
    public boolean isTurnedOn() {
        return turnedOn;
    }

    public void setManufacturer(String manufacturer) {
        this.manufacturer = manufacturer;
    }

    public void setModel(String model) {
        this.model = model;
    }
    public String turnOn() {
        if (turnedOn) {
            return ("Устройство уже включено");
        } else {
            turnedOn = true;
            return ("Устройство включено");
        }
    }
    public String turnOff(){
        if (!isTurnedOn()){
            return ("Устройство уже выключено");
        }
        else {
            turnedOn = false;
            connected = false;
            return ("Устройство выключено");
        }
    }
    public String connect(){
        if(!isTurnedOn()){
            return ("Подключиться нельзя");
        }
        else{
         if (isConnected()){
             return ("Уже подключено");
         }
         else{
             connected = true;
             return ("Устройство подключено");
         }
        }
    }
    public String disconnect(){
        if(!connected){
            return("Уже отключено");
        }
        else{
            connected = false;
            return("Устройство отключено");
        }
    }
    public boolean hasContact(Contact contact){
        return contacts.contains(contact);
    }
    public String addContact(Contact contact){
        if (hasContact(contact)){
            return("Контакт уже существует");
        }
        else {
            contacts.add(contact);
            return("Контакт добавлен");
        }
    }

    public String removeContact(String name){

        boolean removed = contacts.removeIf(c -> c.name().equalsIgnoreCase(name));
        if (removed) {
            return("Контакт " + name + " удален.");
        } else {
            return("Контакт не найден.");
        }
    }
    public List<Contact> getContacts() {
        return List.copyOf(contacts);
    }
    public abstract String sendMessage(Contact contact, String message);

}
