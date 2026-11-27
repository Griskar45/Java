public class Main {

    public static void main(String[] args) {

        ConsoleView  view = new ConsoleView();
        DeviceModel model = new DeviceModel();

        DeviceController controller = new DeviceController(view, model);
        controller.run(args);
    }
}
