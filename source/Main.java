import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        if (args.length > 1) {
            System.err.println("Укажите один путь к словарю: java -cp out Main [словарь.txt]");
            System.exit(1);
        }

        try {
            Path path = Path.of(args.length == 0 ? "dictionary.txt" : args[0]);
            Translator translator = Translator.load(path);
            try (Scanner input = new Scanner(System.in, StandardCharsets.UTF_8)) {
                System.out.println("Введите текст для перевода:");
                if (input.hasNextLine()) {
                    System.out.println(translator.translate(input.nextLine()));
                }
            }
        } catch (Exception exception) {
            System.err.println("Ошибка: " + exception);
            System.exit(1);
        }
    }
}
