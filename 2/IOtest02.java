import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class IOtest02 {
    public static void main(String[] args) throws IOException {

        try {
            String html = Files.readString(Path.of("README.md"), StandardCharsets.UTF_8);
            System.out.println("文件的长度："+html.length());

            System.out.println("文件的前100长度是："+html.substring(0,Math.min(100,html.length())));
        } catch (Exception e) {
            System.out.println(e.getMessage());

        }





    }
}
