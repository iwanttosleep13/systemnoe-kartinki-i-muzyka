import java.io.*;
import java.net.URI;
import java.net.URLConnection;
import java.nio.file.*;

class Download {
    static void save(String address, Path file) throws IOException {
        Path parent = file.toAbsolutePath().getParent();
        Files.createDirectories(parent);
        URLConnection connection = URI.create(address).toURL().openConnection();
        connection.setConnectTimeout(15000);
        connection.setReadTimeout(30000);
        // сначала пишем во временный файл, чтобы не оставить битую копию
        Path temp = Files.createTempFile(parent, "download-", ".part");
        try {
            try (InputStream in = connection.getInputStream()) {
                Files.copy(in, temp, StandardCopyOption.REPLACE_EXISTING);
            }
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            System.out.println("скачивание завершено: " + file);
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    static String[] parse(String line) {
        String[] pair = line.trim().split("\s+", 2);
        if (pair.length != 2) throw new IllegalArgumentException("нужны ссылка и путь");
        return pair;
    }
}
