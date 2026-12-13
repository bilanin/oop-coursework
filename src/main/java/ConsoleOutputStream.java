import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.function.Consumer;

public final class ConsoleOutputStream extends OutputStream {
  private final Consumer<String> consumer;

  public ConsoleOutputStream(Consumer<String> consumer) {
    this.consumer = Objects.requireNonNull(consumer);
  }

  @Override
  public void write(int value) {
    write(new byte[] { (byte) value }, 0, 1);
  }

  @Override
  public void write(byte[] bytes, int offset, int length) {
    Objects.checkFromIndexSize(offset, length, bytes.length);

    if (length > 0) {
      consumer.accept(new String(bytes, offset, length, StandardCharsets.UTF_8));
    }
  }
}
