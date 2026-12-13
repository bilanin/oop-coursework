import java.util.ArrayList;
import java.util.List;

public final class AppRenderer {
  private final PathCompletionRenderer completionRenderer = new PathCompletionRenderer();

  private static final String[] TITLES = {
      UiText.HERO.value(),
      UiText.REFLECTION.value(),
      UiText.TRANSLATOR.value(),
      UiText.STREAMS.value()
  };

  public String render(
      int width,
      int height,
      int cursor,
      int scroll,
      boolean consoleFocus,
      boolean running,
      String output,
      String input,
      boolean dictionaryVisible,
      boolean dictionaryFocus,
      int dictionaryField,
      String dictionaryPath,
      String english,
      String russian,
      String status,
      boolean dictionaryError,
      boolean cursorVisible,
      PathCompletion.View completion) {
    if (!dictionaryVisible) {
      return renderConsole(width, height, cursor, scroll, consoleFocus, running, output, input, cursorVisible);
    }

    if (width < 90 || height < 22) {
      return UiText.DICTIONARY_RESIZE.value();
    }

    int panelWidth = 30;
    int leftWidth = width - panelWidth - 3;
    String console = renderConsole(
        leftWidth,
        height,
        cursor,
        scroll,
        consoleFocus,
        running,
        output,
        input,
        cursorVisible);

    if (dictionaryFocus) {
      console = console.replace(UiCode.MAUVE.value(), UiCode.BORDER.value());
    }

    String[] lines = console.split("\n", -1);
    String border = dictionaryFocus ? UiCode.MAUVE.value() : UiCode.BORDER.value();
    StringBuilder result = new StringBuilder();
    List<String> content = new ArrayList<>();
    content.add(UiText.DICTIONARY.value());
    content.add(UiText.DICTIONARY_PATH.value());
    content.add(inputTop(panelWidth));
    content.add(inputLine(dictionaryPath, panelWidth, dictionaryFocus && dictionaryField == 0, cursorVisible));
    content.add(inputBottom(panelWidth));
    content.add(UiText.ENGLISH.value());
    content.add(inputTop(panelWidth));
    content.add(inputLine(english, panelWidth, dictionaryFocus && dictionaryField == 1, cursorVisible));
    content.add(inputBottom(panelWidth));
    content.add(UiText.RUSSIAN.value());
    content.add(inputTop(panelWidth));
    content.add(inputLine(russian, panelWidth, dictionaryFocus && dictionaryField == 2, cursorVisible));
    content.add(inputBottom(panelWidth));
    content.add(UiText.DICTIONARY_HINT.value());

    boolean showCompletion = dictionaryFocus && dictionaryField == 0 && !completion.candidates().isEmpty();

    if (showCompletion) {
      List<String> suggestions = completionRenderer.render(completion, panelWidth);

      for (int i = 0; i < suggestions.size(); i++) {
        content.set(5 + i, suggestions.get(i));
      }
    }

    int statusStart = content.size();

    for (int offset = 0; offset < status.length(); offset += panelWidth) {
      content.add(status.substring(offset, Math.min(status.length(), offset + panelWidth)));
    }

    for (int row = 0; row < lines.length; row++) {
      String line = lines[row];
      int visibleLength = line.replaceAll("\\x1B\\[[0-9;]*m", "").length();
      // The final help line belongs to the whole layout rather than either pane.
      if (row == lines.length - 1) {
        result.append(line);
        break;
      }

      result.append(line).append(" ".repeat(Math.max(0, leftWidth - visibleLength))).append(" ")
          .append(UiCode.BASE.value()).append(border);

      if (row == 0 || row == lines.length - 2) {
        result.append(row == 0 ? UiElement.TOP_LEFT : UiElement.BOTTOM_LEFT)
            .append(UiElement.HORIZONTAL.value().repeat(panelWidth))
            .append(row == 0 ? UiElement.TOP_RIGHT : UiElement.BOTTOM_RIGHT);
      } else {
        String text = row - 1 < content.size() ? content.get(row - 1) : "";
        result.append(UiElement.VERTICAL)
            .append(dictionaryRowColor(row - 1, statusStart, dictionaryError, showCompletion, text).value())
            .append(cell(text, panelWidth))
            .append(border).append(UiElement.VERTICAL);
      }

      result.append(UiCode.RESET.value()).append('\n');
    }

    return result.toString();
  }

  private UiCode dictionaryRowColor(
      int row,
      int statusStart,
      boolean dictionaryError,
      boolean showCompletion,
      String text) {
    if (row >= statusStart) {
      return dictionaryError ? UiCode.RED : UiCode.GREEN;
    }

    if (showCompletion && row >= 5 && row < 10 && completionRenderer.selected(text)) {
      return UiCode.MAUVE;
    }

    return UiCode.TEXT;
  }

  private String renderConsole(
      int width,
      int height,
      int cursor,
      int scroll,
      boolean consoleFocus,
      boolean running,
      String output,
      String input,
      boolean cursorVisible) {
    if (width < 55 || height < 22) {
      return UiText.RESIZE.value();
    }

    int sidebar = 28;
    int mainWidth = width - sidebar - 5;
    int rows = height - 6;

    List<String> lines = new ArrayList<>();

    String clean = output.toString()
        .replaceAll("[\\p{Cntrl}&&[^\\n\\t]]", "")
        .replace("\t", "    ");

    for (String line : clean.split("\n", -1)) {
      if (line.isEmpty()) {
        lines.add("");
      } else {
        for (int i = 0; i < line.length(); i += mainWidth) {
          lines.add(line.substring(i, Math.min(line.length(), i + mainWidth)));
        }
      }
    }

    int end = Math.max(0, lines.size() - Math.min(scroll, Math.max(0, lines.size() - rows)));
    int start = Math.max(0, end - rows);
    StringBuilder view = new StringBuilder();

    view.append(UiElement.TOP_LEFT.value()).append(UiElement.HORIZONTAL.value().repeat(sidebar))
        .append(UiElement.TOP_RIGHT.value() + " ")
        .append(UiElement.TOP_LEFT.value()).append(UiElement.HORIZONTAL.value().repeat(mainWidth))
        .append(UiElement.TOP_RIGHT.value() + "\n");
    view.append(UiElement.VERTICAL.value()).append(cell(UiText.PROGRAMS.value(), sidebar))
        .append(UiElement.VERTICAL.value() + " ")
        .append(UiElement.VERTICAL.value())
        .append(cell(UiText.CONSOLE.value() + (consoleFocus ? UiText.FOCUSED.value() : "")
            + (running ? UiText.RUNNING.value() : UiText.IDLE.value()), mainWidth))
        .append(UiElement.VERTICAL.value() + "\n");

    for (int row = 0; row < rows; row++) {
      String left = row < TITLES.length
          ? (cursor == row ? UiElement.SELECTION.value() : "  ") + (row + 1) + " " + TITLES[row]
          : "";
      view.append(UiElement.VERTICAL.value()).append(cell(left, sidebar)).append(UiElement.VERTICAL.value() + " ")
          .append(UiElement.VERTICAL.value()).append(cell(start + row < end ? lines.get(start + row) : "", mainWidth))
          .append(UiElement.VERTICAL.value() + "\n");
    }

    String hint = consoleFocus ? UiText.SIDEBAR_HINT.value() : UiText.RUN_HINT.value();
    String consoleInput = inputLine(input, mainWidth + 2, consoleFocus, cursorVisible);

    view.append(UiElement.VERTICAL).append(cell(hint, sidebar)).append(UiElement.VERTICAL).append(" ")
        .append(UiElement.VERTICAL).append(consoleInput, 1, consoleInput.length() - 1)
        .append(UiElement.VERTICAL).append('\n');
    view.append(UiElement.BOTTOM_LEFT.value()).append(UiElement.HORIZONTAL.value().repeat(sidebar))
        .append(UiElement.BOTTOM_RIGHT.value() + " ")
        .append(UiElement.BOTTOM_LEFT.value()).append(UiElement.HORIZONTAL.value().repeat(mainWidth))
        .append(UiElement.BOTTOM_RIGHT.value() + "\n");
    view.append(UiText.HELP.value());

    String[] rendered = view.toString().split("\n", -1);
    StringBuilder colored = new StringBuilder();

    for (int row = 0; row < rendered.length; row++) {
      String line = rendered[row];

      if (row == rendered.length - 1) {
        colored.append(UiCode.BASE.value()).append(UiCode.MUTED.value()).append(line).append(UiCode.RESET.value());
      } else {
        String left = line.substring(0, sidebar + 2);
        String right = line.substring(sidebar + 3);
        boolean selectedRow = row == cursor + 2;
        String leftBorder = consoleFocus ? UiCode.BORDER.value() : UiCode.MAUVE.value();
        String rightBorder = consoleFocus ? UiCode.MAUVE.value() : UiCode.BORDER.value();

        if (row == 0 || row == rendered.length - 2) {
          colored
              .append(UiCode.BASE.value()).append(leftBorder).append(left)
              .append(" ").append(rightBorder).append(right).append(UiCode.RESET.value())
              .append('\n');
          continue;
        }
        colored.append(UiCode.BASE.value()).append(leftBorder).append(left.charAt(0))
            .append(selectedRow ? UiCode.SELECTED.value() + UiCode.MAUVE.value()
                : row == 1 ? UiCode.MAUVE.value() : UiCode.TEXT.value())
            .append(left, 1, left.length() - 1)
            .append(UiCode.BASE.value()).append(leftBorder).append(left.charAt(left.length() - 1))
            .append(" ").append(rightBorder).append(right.charAt(0))
            .append(row == 1 ? (running ? UiCode.GREEN.value() : UiCode.MAUVE.value())
                : row == rendered.length - 3 ? UiCode.GREEN.value() : UiCode.TEXT.value())
            .append(right, 1, right.length() - 1)
            .append(rightBorder).append(right.charAt(right.length() - 1)).append(UiCode.RESET.value())
            .append('\n');
      }
    }

    return colored.toString();
  }

  private static String inputTop(int width) {
    return UiElement.TOP_LEFT.value()
        + UiElement.HORIZONTAL.value().repeat(width - 2)
        + UiElement.TOP_RIGHT.value();
  }

  private static String inputBottom(int width) {
    return UiElement.BOTTOM_LEFT.value()
        + UiElement.HORIZONTAL.value().repeat(width - 2)
        + UiElement.BOTTOM_RIGHT.value();
  }

  private static String inputLine(String text, int width, boolean focused, boolean cursorVisible) {
    int available = width - 2;
    int keep = available - (focused ? 1 : 0);

    String tail = text.substring(Math.max(0, text.length() - keep));
    String cursor = focused && cursorVisible ? UiElement.CURSOR.value() : "";

    return UiElement.VERTICAL.value() + cell(tail + cursor, available) + UiElement.VERTICAL.value();
  }

  private static String cell(String value, int width) {
    return value.length() > width
        ? value.substring(0, width)
        : value + " ".repeat(width - value.length());
  }

}
