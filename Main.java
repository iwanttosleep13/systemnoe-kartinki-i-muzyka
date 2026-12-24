import java.nio.file.*;
import java.io.InputStream;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

public class Main {
    public static void main(String[] args) throws Exception {
        Path list = Path.of(args.length == 0 ? "links.txt" : args[0]);
        List<String> lines = Files.readAllLines(list);
        if (lines.size() != 2) {
            System.out.println("в файле должно быть две строки");
            return;
        }
        String[] image = Download.parse(lines.get(0));
        String[] music = Download.parse(lines.get(1));
        AtomicBoolean musicReady = new AtomicBoolean(false);
        Thread picture = new Thread(() -> load(image));
        Thread sound = new Thread(() -> musicReady.set(load(music)));

        // запускаем скачивание двух файлов одновременно
        picture.start();
        sound.start();
        picture.join();
        sound.join();

        if (musicReady.get()) {
            play(Path.of(music[1]));
        }
    }

    static boolean load(String[] pair) {
        try {
            Download.save(pair[0], Path.of(pair[1]));
            return true;
        } catch (Exception e) {
            System.out.println("ошибка: " + e.getMessage());
            return false;
        }
    }

    static void play(Path file) {
        // для mp3 нужна библиотека jlayer
        try (InputStream in = Files.newInputStream(file)) {
            Class<?> type = Class.forName("javazoom.jl.player.Player");
            Object player = type.getConstructor(InputStream.class).newInstance(in);
            type.getMethod("play").invoke(player);
        } catch (ClassNotFoundException e) {
            System.out.println("подключи jlayer для воспроизведения mp3");
        } catch (Exception e) {
            System.out.println("ошибка воспроизведения: " + e.getMessage());
        }
    }
}
