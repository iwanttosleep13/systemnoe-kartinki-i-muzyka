import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.io.InputStream;
import java.awt.Desktop;
import java.io.*;
import java.net.URI;
import java.net.URLConnection;

public class Main {
    static class Loader extends Thread {
        String[] pair;
        boolean ready;

        Loader(String line) {
            pair = Download.parse(line);
        }

        public void run() {
            try {
                Download.save(pair[0], Path.of(pair[1]));
                ready = true;
            } catch (IOException | IllegalArgumentException e) {
                System.out.println("ошибка скачивания: " + e.getMessage());
            }
        }
    }

    static void play(Path file) {
        try (InputStream in = Files.newInputStream(file)) {
            // если подключена библиотека jlayer, проигрываем mp3 в программе
            Class<?> type = Class.forName("javazoom.jl.player.Player");
            Object player = type.getConstructor(InputStream.class).newInstance(in);
            type.getMethod("play").invoke(player);
            type.getMethod("close").invoke(player);
            System.out.println("воспроизведение закончено");
        } catch (ClassNotFoundException e) {
            // без библиотеки открываем файл в обычном плеере
            try {
                if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                    Desktop.getDesktop().open(file.toFile());
                    System.out.println("файл открыт в плеере");
                } else {
                    System.out.println("для воспроизведения нужна библиотека jlayer или обычный плеер");
                }
            } catch (IOException ex) {
                System.out.println("не удалось открыть плеер: " + ex.getMessage());
            }
        } catch (Exception e) {
            System.out.println("не удалось воспроизвести: " + e.getMessage());
        }
    }

    public static void main(String[] args) throws InterruptedException {
        String file = args.length == 0 ? "links.txt" : args[0];
        List<String> lines;
        try {
            lines = Files.readAllLines(Path.of(file));
        } catch (IOException e) {
            System.out.println("не удалось открыть список ссылок");
            return;
        }

        // первая строка - картинка, вторая - музыка
        if (lines.size() != 2 || Download.parse(lines.get(0)).length != 2
                || Download.parse(lines.get(1)).length != 2) {
            System.out.println("нужны две строки: ссылка и имя файла");
            return;
        }
        Loader picture = new Loader(lines.get(0));
        Loader music = new Loader(lines.get(1));
        picture.start();
        music.start();
        picture.join();
        music.join();
        System.out.println("скачивание закончено");

        if (music.ready) play(Path.of(music.pair[1]));
    }
}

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
