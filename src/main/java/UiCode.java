/** Catppuccin Mocha terminal colors. */
public enum UiCode {
  TEXT("\033[38;2;205;214;244m"),
  MUTED("\033[38;2;166;173;200m"),
  BORDER("\033[38;2;88;91;112m"),
  MAUVE("\033[38;2;203;166;247m"),
  RED("\033[38;2;243;139;168m"),
  GREEN("\033[38;2;166;227;161m"),
  BASE("\033[48;2;30;30;46m"),
  SELECTED("\033[48;2;69;71;90m"),
  RESET("\033[0m");

  private final String value;

  UiCode(String value) {
    this.value = value;
  }

  public String value() {
    return value;
  }
}
