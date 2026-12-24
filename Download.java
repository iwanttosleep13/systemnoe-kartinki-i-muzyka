import java.io.*;
import java.net.URI;
import java.net.URLConnection;
import java.nio.file.*;

class Download {
    static void save(String address, Path file) throws IOException {
        URLConnection connection = URI.create(address).toURL().openConnection();
        connection.setConnectTimeout(15000);
        connection.setReadTimeout(30000);
        Files.createDirectories(file.toAbsolutePath().getParent());
        try (InputStream in = connection.getInputStream()) {
            Files.copy(in, file, StandardCopyOption.REPLACE_EXISTING);
        }
        System.out.println("скачан файл: " + file);
    }

    static String[] parse(String line) {
        return line.trim().split("\\s+", 2);
    }
}
