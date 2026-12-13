import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.InvalidPathException;
import java.util.ArrayList;
import java.util.List;
import org.jline.reader.Candidate;
import org.jline.reader.LineReader;
import org.jline.reader.LineReaderBuilder;
import org.jline.reader.ParsedLine;
import org.jline.reader.impl.completer.FileNameCompleter;
import org.jline.terminal.impl.DumbTerminal;

public final class PathCompleter {
  public List<String> suggest(String path) {
    try (var terminal = new DumbTerminal(InputStream.nullInputStream(), OutputStream.nullOutputStream())) {
      LineReader reader = LineReaderBuilder.builder().terminal(terminal).build();
      reader.setOpt(LineReader.Option.AUTO_PARAM_SLASH);
      List<Candidate> candidates = new ArrayList<>();
      new FileNameCompleter().complete(reader, new PathLine(path), candidates);

      return candidates.stream()
          .map(Candidate::value)
          .filter(value -> value.startsWith(path))
          .filter(value -> !value.equals(path))
          .filter(value -> value.codePoints().noneMatch(Character::isISOControl))
          .distinct()
          .sorted(String.CASE_INSENSITIVE_ORDER)
          .toList();
    } catch (IOException | InvalidPathException | SecurityException e) {
      return List.of();
    }
  }

  // Treat the entire field as one word, including spaces in file names.
  private record PathLine(String line) implements ParsedLine {
    public String word() {
      return line;
    }

    public int wordCursor() {
      return line.length();
    }

    public int wordIndex() {
      return 0;
    }

    public List<String> words() {
      return List.of(line);
    }

    public int cursor() {
      return line.length();
    }
  }
}
