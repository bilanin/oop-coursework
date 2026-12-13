import com.williamcallahan.tui4j.compat.bubbletea.*;
import java.io.*;
import oop.translator.DictionaryStore;

public final class App implements Model {

  private final PathCompletion pathCompletion = new PathCompletion();
  private final AppRenderer renderer = new AppRenderer();
  private final ProgramRunner runner = new ProgramRunner();
  private final StringBuilder output = new StringBuilder();
  private final StringBuilder input = new StringBuilder();
  private Program terminal;
  private int cursor, width = 100, height = 28, scroll;
  private boolean consoleFocus, running;
  private long generation;
  private int activeProgram;
  private boolean dictionaryFocus;
  private int dictionaryField;
  private final StringBuilder dictionaryPath = new StringBuilder(DictionaryStore.selectedPath());
  private final StringBuilder english = new StringBuilder();
  private final StringBuilder russian = new StringBuilder();
  private String dictionaryStatus = "";
  private boolean dictionaryError, cursorVisible = true;

  private record Blink() implements Message {
  }

  private record Output(long generation, String text) implements Message {
  }

  private record Finished(long generation) implements Message {
  }

  public Command init() {
    return blink();
  }

  public UpdateResult<App> update(Message message) {
    switch (message) {
      case Blink blink -> {
        cursorVisible = !cursorVisible;
        return UpdateResult.from(this, blink());
      }
      case WindowSizeMessage size -> {
        width = size.width();
        height = size.height();
      }
      case Output chunk when chunk.generation() == generation -> {
        output.append(chunk.text());

        if (output.length() > 100_000) {
          output.delete(0, output.length() - 80_000);
        }
      }
      case Finished finished when finished.generation() == generation -> {
        running = false;
        output.append(UiText.FINISHED.value());
      }
      case KeyPressMessage key -> {
        return handleKey(key);
      }
      default -> {
      }
    }

    return UpdateResult.from(this);
  }

  private Command blink() {
    return Command.tick(java.time.Duration.ofMillis(500), time -> new Blink());
  }

  private UpdateResult<App> handleKey(KeyPressMessage key) {
    cursorVisible = true;
    UiKey pressed = UiKey.from(key.key());

    if (dictionaryFocus
        && dictionaryField == 0
        && pressed == UiKey.ESCAPE
        && pathCompletion.handle(pressed, dictionaryPath)) {
      return UpdateResult.from(this);
    }

    if (pressed == UiKey.TAB || pressed == UiKey.ESCAPE) {
      pathCompletion.dismiss();
    }

    switch (pressed) {
      case INTERRUPT -> {
        return UpdateResult.from(this, QuitMessage::new);
      }
      case QUIT -> {
        if (!consoleFocus && !dictionaryFocus) {
          return UpdateResult.from(this, QuitMessage::new);
        }

        if (dictionaryFocus) {
          handleDictionaryKey(pressed, key);
        } else {
          handleConsoleKey(pressed, key);
        }
      }
      case TAB, ESCAPE -> {
        if (dictionaryVisible()) {
          if (dictionaryFocus) {
            dictionaryFocus = false;
            consoleFocus = false;
          } else if (consoleFocus) {
            consoleFocus = false;
            dictionaryFocus = true;
          } else {
            consoleFocus = true;
          }
        } else {
          consoleFocus = !consoleFocus;
        }
      }
      case PAGE_UP -> scroll += Math.max(1, height - 6);
      case PAGE_DOWN -> scroll = Math.max(0, scroll - Math.max(1, height - 6));
      default -> {
        if (dictionaryFocus) {
          handleDictionaryKey(pressed, key);
        } else if (consoleFocus) {
          handleConsoleKey(pressed, key);
        } else {
          handleSidebarKey(pressed);
        }
      }
    }

    return UpdateResult.from(this);
  }

  private void handleSidebarKey(UiKey pressed) {
    switch (pressed) {
      case UP, PREVIOUS -> cursor = (cursor + 3) % 4;
      case DOWN, NEXT -> cursor = (cursor + 1) % 4;
      case ONE, TWO, THREE, FOUR -> cursor = Integer.parseInt(pressed.value()) - 1;
      case ENTER -> startProgram(cursor + 1);
      default -> {
      }
    }
  }

  private void handleConsoleKey(UiKey pressed, KeyPressMessage key) {
    switch (pressed) {
      case ENTER -> {
        if (running) {
          try {
            runner.submit(input.toString());
            output.append(UiElement.PROMPT.value()).append(input).append('\n');
            input.setLength(0);
            scroll = 0;
          } catch (IOException e) {
            output.append(UiText.INPUT_CLOSED.value()).append(e.getMessage());
          }
        }
      }
      case BACKSPACE, DELETE_BACKWARD -> {
        if (!input.isEmpty()) {
          input.deleteCharAt(input.length() - 1);
        }
      }
      default -> {
        if (key.runes() != null && !key.alt()
            && !key.key().startsWith("ctrl+")) {
          input.append(key.runes());
        }
      }
    }
  }

  private boolean dictionaryVisible() {
    return cursor == 2 || activeProgram == 3;
  }

  private void handleDictionaryKey(UiKey pressed, KeyPressMessage key) {
    if (dictionaryField == 0 && pathCompletion.handle(pressed, dictionaryPath)) {
      return;
    }

    String previousPath = dictionaryPath.toString();
    StringBuilder field = switch (dictionaryField) {
      case 0 -> dictionaryPath;
      case 1 -> english;
      default -> russian;
    };

    switch (pressed) {
      case ENTER -> {
        switch (dictionaryField) {
          case 0 -> {
            try {
              DictionaryStore.select(dictionaryPath.toString());
              dictionaryPath.setLength(0);
              dictionaryPath.append(DictionaryStore.selectedPath());

              if (running && activeProgram == 3) {
                startProgram(3);
                consoleFocus = false;
                dictionaryFocus = true;
              }

              dictionaryStatus = UiText.DICTIONARY_CHANGED.value();
              dictionaryError = false;
              dictionaryField = 1;
            } catch (Exception e) {
              dictionaryStatus = e.getMessage();
              dictionaryError = true;
            }
          }
          case 1 -> dictionaryField = 2;
          default -> {
            try {
              DictionaryStore.save(english.toString(), russian.toString());
              english.setLength(0);
              russian.setLength(0);
              dictionaryField = 1;
              dictionaryStatus = UiText.SAVED.value();
              dictionaryError = false;
            } catch (Exception e) {
              dictionaryStatus = e.getMessage();
              dictionaryError = true;
            }
          }
        }
      }
      case UP -> dictionaryField = (dictionaryField + 2) % 3;
      case DOWN -> dictionaryField = (dictionaryField + 1) % 3;
      case BACKSPACE, DELETE_BACKWARD -> {
        if (!field.isEmpty()) {
          field.deleteCharAt(field.length() - 1);
        }
      }
      default -> {
        if (key.runes() != null && !key.alt() && !key.key().startsWith("ctrl+")) {
          field.append(key.runes());
        }
      }
    }

    if (!dictionaryPath.toString().equals(previousPath)) {
      pathCompletion.refresh(dictionaryPath.toString());
    }

    if (dictionaryField != 0) {
      pathCompletion.dismiss();
    }
  }

  public String view() {
    return renderer.render(
        width,
        height,
        cursor,
        scroll,
        consoleFocus,
        running,
        output.toString(),
        input.toString(),
        dictionaryVisible(),
        dictionaryFocus,
        dictionaryField,
        dictionaryPath.toString(),
        english.toString(),
        russian.toString(),
        dictionaryStatus,
        dictionaryError,
        cursorVisible,
        pathCompletion.view());
  }

  private void startProgram(int number) {
    output.setLength(0);
    input.setLength(0);
    scroll = 0;
    long current = ++generation;
    running = false;

    try {
      runner.start(
          number,
          text -> terminal.send(new Output(current, text)),
          () -> terminal.send(new Finished(current)));
      activeProgram = number;
      dictionaryFocus = false;
      running = true;
      consoleFocus = true;
    } catch (IOException e) {
      output.append(UiText.INPUT_ERROR.value()).append(e.getMessage());
    }
  }

  public static void main(String[] args) {
    App app = new App();
    app.terminal = new Program(app).withAltScreen();
    app.terminal.run();
  }
}
