package oop.translator;

import java.io.IOException;
import java.util.Scanner;

public class Lab3 {
  public static void main() {
    try (Scanner scanner = new Scanner(System.in, "UTF-8")) {
      System.out.println("Enter text to translate (/quit to exit):");

      while (scanner.hasNextLine()) {
        String text = scanner.nextLine();

        if (text.equals("/quit")) {
          return;
        }

        try {
          System.out.println(DictionaryStore.load().translate(text));
        } catch (InvalidFileFormatException | FileReadException | IOException e) {
          System.err.println(e.getMessage());
        }
      }
    }
  }
}
