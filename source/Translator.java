import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class Translator {
    private record Entry(String phrase, String translation) {}

    private final List<Entry> entries;

    private Translator(List<Entry> entries) {
        this.entries = entries;
    }

    public static Translator load(Path path) throws FileReadException, InvalidFileFormatException {
        List<Entry> entries = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                int separator = line.indexOf('|');
                if (separator < 0 || separator != line.lastIndexOf('|')) {
                    throw new InvalidFileFormatException(path + ", строка " + lineNumber
                            + ": ожидается ровно один разделитель |.");
                }

                String phrase = line.substring(0, separator).strip();
                String translation = line.substring(separator + 1).strip();
                if (phrase.isEmpty() || translation.isBlank()) {
                    throw new InvalidFileFormatException(path + ", строка " + lineNumber
                            + ": выражение и перевод должны быть непустыми.");
                }
                entries.add(new Entry(phrase, translation));
            }
        } catch (IOException exception) {
            throw new FileReadException("Не удалось прочитать словарь " + path
                    + ": " + exception.getMessage(), exception);
        }

        entries.sort(Comparator.comparingInt((Entry entry) -> entry.phrase().length()).reversed());
        return new Translator(entries);
    }

    private static boolean isSpace(char character) {
        return Character.isWhitespace(character) || Character.isSpaceChar(character)
                || character == '\u0085';
    }

    private static int matchEnd(String text, int start, String phrase) {
        if (!text.regionMatches(true, start, phrase, 0, phrase.length())) {
            return -1;
        }

        int end = start + phrase.length();
        if (end < text.length() && Character.isLetter(text.codePointAt(end))) {
            return -1;
        }
        return end;
    }

    public String translate(String text) {
        StringBuilder result = new StringBuilder();
        int position = 0;
        while (position < text.length()) {
            int end = position;
            if (!isSpace(text.charAt(position))
                    && (position == 0 || !Character.isLetter(text.codePointBefore(position)))) {
                for (Entry entry : entries) {
                    int match = matchEnd(text, position, entry.phrase());
                    if (match >= 0) {
                        result.append(entry.translation());
                        end = match;
                        break;
                    }
                }
            }
            if (end == position) {
                int character = text.codePointAt(position);
                result.appendCodePoint(character);
                end += Character.charCount(character);
            }
            position = end;
        }
        return result.toString();
    }
}
