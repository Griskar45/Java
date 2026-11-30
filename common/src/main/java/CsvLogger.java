import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.io.File;

public class CsvLogger {
    private final String fileName;


    public CsvLogger(String fileName){
        this.fileName = fileName;
    }
    public void appendLine(String line) throws IOException{
        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(fileName, StandardCharsets.UTF_8,true))){

            writer.write(line);
            writer.newLine();

        }
    }
    private String escape(String value) {
        if (value == null) {
            return "";
        }

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
    public void logChange(String sourceFile, String property,
                          String oldValue, String newValue) throws IOException{
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String time = LocalDateTime.now().format(formatter);

        String line = escape(time) + "," + escape(sourceFile) + ","
                + escape(property) + "," + escape(oldValue) + ","
                + escape(newValue);
        appendLine(line);
    }
    public void initialize() throws IOException{
        File file = new File(fileName);
        if(!file.exists() || file.length() == 0){
            appendLine("Timestamp,SourceFile,Property,OldValue,NewValue");
        }
    }


}
