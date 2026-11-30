import java.net.ServerSocket;
import java.net.Socket;
import java.io.IOException;

public class Server {
    public static void main(String[] args) {
        try(ServerSocket serverSocket = new ServerSocket(8080);) {

            System.out.println("Сервер запущен");
            try(Socket socket = serverSocket.accept()) {
                System.out.println("Подключение установлено");
            } catch (IOException e){
                System.out.println("Ошибка клиента: " + e.getMessage());
            }
        } catch (IOException e) {
            System.out.println("Ошибка сервера: " + e.getMessage());
        }



    }
}
