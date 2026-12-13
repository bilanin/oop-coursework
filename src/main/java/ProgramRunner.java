import oop.strategy.Lab1;
import oop.reflection.Lab2;
import oop.translator.Lab3;
import oop.translator.DictionaryStore;
import oop.streams.Lab4;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

public final class ProgramRunner implements AutoCloseable {
  private Process process;
  private Writer input;

  public synchronized void start(
      int number,
      Consumer<String> output,
      Runnable finished) throws IOException {
    close();

    String java = System.getProperty("java.home") + File.separator + "bin" + File.separator + "java";
    Process child = new ProcessBuilder(
        java,
        "-D" + DictionaryStore.PATH_PROPERTY + "=" + DictionaryStore.selectedPath(),
        "-cp",
        System.getProperty("java.class.path"),
        ProgramRunner.class.getName(),
        Integer.toString(number))
        .redirectErrorStream(true).start();

    process = child;
    input = new OutputStreamWriter(child.getOutputStream(), StandardCharsets.UTF_8);

    Thread worker = new Thread(() -> {
      try (Reader reader = new InputStreamReader(child.getInputStream(), StandardCharsets.UTF_8)) {
        char[] buffer = new char[4096];
        int count;

        while ((count = reader.read(buffer)) != -1) {
          output.accept(new String(buffer, 0, count));
        }

        child.waitFor();
      } catch (IOException e) {
        if (child.isAlive()) {
          output.accept(UiText.RUN_ERROR.value() + e.getMessage());
        }
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      } finally {
        finished.run();
      }
    }, "program-console");

    worker.setDaemon(true);
    worker.start();
  }

  public synchronized void submit(String line) throws IOException {
    if (input == null || process == null || !process.isAlive()) {
      throw new IOException("No program input available");
    }

    input.write(line + "\n");
    input.flush();
  }

  @Override
  public synchronized void close() {
    if (process != null) {
      process.destroyForcibly();
      process = null;
    }

    if (input != null) {
      try {
        input.close();
      } catch (IOException ignored) {
      }

      input = null;
    }
  }

  public static void main(String[] args) {
    int number = Integer.parseInt(args[0]);

    switch (number) {
      case 1 -> Lab1.main();
      case 2 -> Lab2.main(new String[0]);
      case 3 -> Lab3.main();
      case 4 -> Lab4.main();
      default -> throw new IllegalArgumentException(UiText.UNKNOWN.value() + number);
    }
  }
}
