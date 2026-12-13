import java.util.ArrayList;
import java.util.List;

public final class PathCompletionRenderer {
  public List<String> render(PathCompletion.View completion, int width) {
    List<String> rows = new ArrayList<>();
    int start = Math.max(0, completion.selected() - 3);
    int end = Math.min(completion.candidates().size(), start + 4);

    for (int i = start; i < end; i++) {
      String value = completion.candidates().get(i);
      String marker = i == completion.selected() ? UiElement.SELECTION.value() : "  ";
      int available = width - marker.length();
      String label = value.length() > available ? "…" + value.substring(value.length() - available + 1) : value;
      rows.add(marker + label);
    }

    rows.add(UiText.COMPLETION_HINT.value());
    return rows;
  }

  public boolean selected(String row) {
    return row.startsWith(UiElement.SELECTION.value());
  }
}
