import java.awt.Desktop;
import java.nio.file.*;
import java.util.Scanner;

public class Main {
    static class Loader extends Thread {
        String[] pair;
        boolean ready = false;
        Loader(String line) { pair = Download.parse(line); }
        public void run() {
            try {
                Download.save(pair[0], Path.of(pair[1]));
                ready = true;
            } catch (Exception e) {
                System.out.println("ошибка: " + e.getMessage());
            }
        }
    }

    public static void main(String[] args) throws Exception {
        String file = "links.txt";
        if (args.length > 0) file = args[0];
        Scanner sc = new Scanner(Path.of(file));
        // первая строка - картинка, вторая - музыка
        Loader picture = new Loader(sc.nextLine());
        Loader music = new Loader(sc.nextLine());
        sc.close();
        picture.start();
        music.start();
        picture.join();
        music.join();

        // открываем музыку обычным плеером компьютера
        if (music.ready && Desktop.isDesktopSupported()) {
            Desktop.getDesktop().open(Path.of(music.pair[1]).toFile());
        } else if (music.ready) {
            System.out.println("музыка сохранена, открой файл в плеере");
        }
    }
}
