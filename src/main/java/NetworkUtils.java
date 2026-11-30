import java.io.DataOutputStream;
import java.io.IOException;
import java.io.ByteArrayOutputStream;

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

        ByteArrayOutputStream buffer = new ByteArrayOutputStream();

        DataOutputStream frame = new DataOutputStream(buffer);

        frame.writeInt(data.length);
        frame.write(data);

        byte[] packet = buffer.toByteArray();

        writeBlocks(output, packet);
    }
}