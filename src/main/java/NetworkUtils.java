import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.ByteArrayOutputStream;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

public class NetworkUtils {

    private static final int BLOCK_SIZE = 1460;

    public static void writeBlocks(DataOutputStream output, byte[] data) throws IOException {
        for (int offset = 0; offset < data.length; offset += BLOCK_SIZE) {

            int length = Math.min(BLOCK_SIZE, data.length - offset);

            output.write(data, offset, length);
        }

        output.flush();
    }
    public static void writeFrame(DataOutputStream output, byte[] data) throws IOException {

        if (data.length > 16 * 1024 * 1024) {
            throw new IOException("Слишком большой размер сообщения");
        }

        ByteArrayOutputStream buffer = new ByteArrayOutputStream();

        DataOutputStream frame = new DataOutputStream(buffer);

        frame.writeInt(data.length);
        frame.write(data);

        byte[] packet = buffer.toByteArray();

        writeBlocks(output, packet);
    }

    public static byte[] readFrame(DataInputStream input) throws IOException {

        int length = input.readInt();

        if (length < 0 || length > 16 * 1024 * 1024) {
            throw new IOException("Некорректный размер сообщения");
        }

        byte[] data = new byte[length];

        input.readFully(data);

        return data;
    }
    public static void writeStrings(DataOutputStream output, String... values) throws IOException {

        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        DataOutputStream frame = new DataOutputStream(buffer);

        frame.writeInt(values.length);

        for (String value : values) {
            byte[] data = value.getBytes(StandardCharsets.UTF_8);

            frame.writeInt(data.length);
            frame.write(data);
        }

        writeFrame(output, buffer.toByteArray());
    }
    public static String[] readStrings(DataInputStream input) throws IOException {

        byte[] data = readFrame(input);

        DataInputStream frame = new DataInputStream(
                new ByteArrayInputStream(data));

        int count = frame.readInt();

        if (count < 0 || count > 1024) {
            throw new IOException("Некорректное количество строк");
        }

        String[] values = new String[count];

        for (int i = 0; i < count; i++) {

            int length = frame.readInt();

            if (length < 0 || length > frame.available()) {
                throw new IOException("Некорректная длина строки");
            }

            byte[] value = new byte[length];
            frame.readFully(value);

            values[i] = new String(value, StandardCharsets.UTF_8);
        }

        return values;
    }
    public static void writeResponse(DataOutputStream output, boolean success, String message) throws IOException {

        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        DataOutputStream frame = new DataOutputStream(buffer);

        frame.writeBoolean(success);
        frame.write(message.getBytes(StandardCharsets.UTF_8));

        writeFrame(output, buffer.toByteArray());
    }
}