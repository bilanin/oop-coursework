package oop.translator;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.regex.Pattern;

public final class DictionaryStore {
  public static final String PATH_PROPERTY = "oop.dictionary";

  private static final Path USER_DICTIONARY = Path.of("dictionary.user.txt");
  private static final Pattern ENGLISH = Pattern.compile("[A-Za-z]+(?:[ '\\-][A-Za-z]+)*");
  private static final Pattern RUSSIAN = Pattern.compile("[А-Яа-яЁё]+(?:[ '\\-][А-Яа-яЁё]+)*");

  private DictionaryStore() {
  }

  public static String selectedPath() {
    return System.getProperty(PATH_PROPERTY, "");
  }

  public static void select(String filename) throws InvalidFileFormatException, FileReadException {
    String selected = filename.strip();

    if (selected.isEmpty()) {
      System.clearProperty(PATH_PROPERTY);
      return;
    }

    if (selected.equals("~") || selected.startsWith("~/")) {
      selected = System.getProperty("user.home") + selected.substring(1);
    }

    Path path = Path.of(selected).toAbsolutePath().normalize();
    DictionaryLoader.load(path);
    System.setProperty(PATH_PROPERTY, path.toString());
  }

  public static Translator load() throws InvalidFileFormatException, FileReadException, IOException {
    if (!selectedPath().isEmpty()) {
      return DictionaryLoader.load(Path.of(selectedPath()));
    }

    Translator translator = DictionaryLoader.load(
        DictionaryStore.class.getResourceAsStream("/dictionary.txt"), "dictionary.txt");

    if (Files.exists(USER_DICTIONARY)) {
      DictionaryLoader.load(Files.newInputStream(USER_DICTIONARY), USER_DICTIONARY.toString(), translator);
    }

    return translator;
  }

  public static void save(String english, String russian)
      throws IOException, InvalidFileFormatException, FileReadException {
    english = english.strip().replaceAll(" +", " ");
    russian = russian.strip().replaceAll(" +", " ");

    if (!ENGLISH.matcher(english).matches()) {
      throw new IllegalArgumentException("English: use A–Z letters, spaces, hyphens or apostrophes.");
    }

    if (!RUSSIAN.matcher(russian).matches()) {
      throw new IllegalArgumentException("Russian: use А–Я/Ё letters, spaces, hyphens or apostrophes.");
    }

    Translator translator = load();

    if (!translator.add(english, russian)) {
      throw new IllegalArgumentException("This English phrase already exists.");
    }

    Path destination = selectedPath().isEmpty() ? USER_DICTIONARY : Path.of(selectedPath());
    String prefix = "";

    if (Files.exists(destination) && Files.size(destination) > 0) {
      String existing = Files.readString(destination, StandardCharsets.UTF_8);

      if (!existing.endsWith("\n") && !existing.endsWith("\r")) {
        prefix = System.lineSeparator();
      }
    }

    Files.writeString(destination, prefix + english + " | " + russian + System.lineSeparator(),
        StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
  }
}
