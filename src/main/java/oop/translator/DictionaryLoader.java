package oop.translator;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class DictionaryLoader {
  public static Translator load(Path path) throws InvalidFileFormatException, FileReadException {
    try {
      return load(Files.newInputStream(path), path.toString());
    } catch (IOException | SecurityException e) {
      throw new FileReadException("Cant read dictionary: " + path, e);
    }
  }

  public static Translator load(java.io.InputStream input, String sourceName)
      throws InvalidFileFormatException, FileReadException {
    return load(input, sourceName, new Translator());
  }

  public static Translator load(java.io.InputStream input, String sourceName, Translator translator)
      throws InvalidFileFormatException, FileReadException {
    if (input == null) {
      throw new FileReadException(
          "Dictionary resource not found: " + sourceName,
          new IOException("Missing resource"));
    }
    try (BufferedReader reader = new BufferedReader(
        new java.io.InputStreamReader(input, StandardCharsets.UTF_8))) {
      String line;
      int lineNumber = 0;

      while ((line = reader.readLine()) != null) {
        lineNumber++;
        int separator = line.indexOf('|');

        if (separator < 0 || separator != line.lastIndexOf('|')) {
          throw invalidLine(sourceName, lineNumber, "wrong format");
        }

        String source = line.substring(0, separator).strip();
        String translation = line.substring(separator + 1).strip();

        if (source.isEmpty() || translation.isEmpty()) {
          throw invalidLine(sourceName, lineNumber, "not enough data");
        }

        if (!translator.add(source, translation)) {
          throw invalidLine(sourceName, lineNumber, "duplicated key: " + source);
        }
      }
    } catch (IOException | SecurityException e) {
      throw new FileReadException("Cant read dictionary: " + sourceName, e);
    }

    return translator;
  }

  private static InvalidFileFormatException invalidLine(String path, int line, String reason) {
    return new InvalidFileFormatException(path + ": line " + line + ": " + reason);
  }
}
