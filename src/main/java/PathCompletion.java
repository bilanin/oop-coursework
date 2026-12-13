import java.io.File;
import java.util.List;

public final class PathCompletion {
  public record View(List<String> candidates, int selected) {
    public View {
      candidates = List.copyOf(candidates);
    }
  }

  private final PathCompleter completer = new PathCompleter();
  private List<String> candidates = List.of();
  private int selected = -1;

  public void refresh(String path) {
    candidates = completer.suggest(path);
    selected = -1;
  }

  public void dismiss() {
    candidates = List.of();
    selected = -1;
  }

  public boolean handle(UiKey key, StringBuilder field) {
    if (candidates.isEmpty()) {
      return false;
    }

    switch (key) {
      case ESCAPE -> dismiss();
      case DOWN -> selected = (selected + 1) % candidates.size();
      case UP -> selected = selected <= 0 ? candidates.size() - 1 : selected - 1;
      case ENTER -> {
        if (selected < 0) {
          dismiss();
          return false;
        }

        String value = candidates.get(selected);
        field.setLength(0);
        field.append(value);

        if (value.endsWith(File.separator)) {
          refresh(value);
        } else {
          dismiss();
        }
      }
      default -> {
        return false;
      }
    }

    return true;
  }

  public View view() {
    return new View(candidates, selected);
  }
}
