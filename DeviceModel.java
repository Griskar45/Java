import java.util.ArrayList;
import java.util.List;

public class DeviceModel {
    private final List<CommunicationDevice> devices = new ArrayList<>();

    public void addDevice(CommunicationDevice device){
        devices.add(device);
    }

    public boolean isEmpty(){
        return devices.isEmpty();
    }

    public CommunicationDevice findDeviceById(int id){
        for (CommunicationDevice device: devices){
            if(device.getId() == id){
                return device;
            }
        }
        return null;
    }
    public boolean removeDevice(int id){
        return devices.removeIf(device -> device.getId() == id );
    }
    public List<CommunicationDevice> getDevices() {
        return List.copyOf(devices);
    }
    public void addAllDevices(List<CommunicationDevice> newDevices) {
        devices.addAll(newDevices);
    }
    public void clearDevices() {
        devices.clear();
    }
    public void replaceDevices(List<CommunicationDevice> newDevices){
        clearDevices();
        addAllDevices(newDevices);
    }
}
