import java.io.*;
import java.net.URL;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.nio.file.*;

public class Main {

    private static final String PATH_TO_MUSIC = "music/";
    private static final String PATH_TO_IMAGES = "images/";
    private static final String MUSIC_FILE = "mus.txt";
    private static final String IMAGE_FILE = "img.txt";

    public static void main(String[] args) {

        try {
            Files.createDirectories(Paths.get(PATH_TO_MUSIC));
            Files.createDirectories(Paths.get(PATH_TO_IMAGES));
        } catch (IOException e) {
            System.err.println("Ошибка при создании каталогов: " + e.getMessage());
            return;
        }

        Thread musicThread = new Thread(() -> downloadFromList(MUSIC_FILE, PATH_TO_MUSIC, "music", ".mp3"));
        Thread imageThread = new Thread(() -> downloadImages(IMAGE_FILE));

        musicThread.start();
        imageThread.start();

        try {
            musicThread.join();
            imageThread.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("Все загрузки завершены.");
    }

    // скачивание музыки
    private static void downloadFromList(String listFile, String folder, String prefix, String extension) {
        try (BufferedReader reader = new BufferedReader(new FileReader(listFile))) {

            String url;
            int count = 0;

            while ((url = reader.readLine()) != null) {
                if (url.trim().isEmpty()) continue;

                String savePath = folder + prefix + count + extension;
                try {
                    downloadUsingNIO(url, savePath);
                    System.out.println("Музыка загружена: " + savePath);
                    count++;
                } catch (IOException e) {
                    System.err.println("Ошибка при скачивании музыки " + url + " : " + e.getMessage());
                }
            }

        } catch (IOException e) {
            System.err.println("Ошибка при чтении файла " + listFile + " : " + e.getMessage());
        }
    }

    // скачивание картинок
    private static void downloadImages(String listFile) {
        try (BufferedReader reader = new BufferedReader(new FileReader(listFile))) {

            String url;
            int count = 0;

            while ((url = reader.readLine()) != null) {
                if (url.trim().isEmpty()) continue;

                String extension = getExtensionFromUrl(url);
                String savePath = PATH_TO_IMAGES + "image" + count + extension;

                try {
                    downloadUsingNIO(url, savePath);
                    System.out.println("Картинка загружена: " + savePath);
                    count++;
                } catch (IOException e) {
                    System.err.println("Ошибка при скачивании картинки " + url + " : " + e.getMessage());
                }
            }

        } catch (IOException e) {
            System.err.println("Ошибка при чтении файла " + listFile + " : " + e.getMessage());
        }
    }

    private static void downloadUsingNIO(String url, String file) throws IOException {
        try (ReadableByteChannel channel = Channels.newChannel(new URL(url).openStream());
             FileOutputStream stream = new FileOutputStream(file)) {
            stream.getChannel().transferFrom(channel, 0, Long.MAX_VALUE);
        }
    }

    // получение расширения картинки
    private static String getExtensionFromUrl(String url) {
        int i = url.lastIndexOf('.');
        if (i == -1) return ".jpg";
        String ext = url.substring(i);
        if (ext.length() > 5) return ".jpg";
        return ext;
    }
}
