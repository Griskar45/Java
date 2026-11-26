public class Main {

    public static void main(String[] args) {

        ConsoleView  view = new ConsoleView();
        DeviceController controller = new DeviceController(view);
        controller.run();
    }
}
