public enum UiText {
  COMPLETION_HINT("↑/↓ choose • Enter • Esc"),
  DICTIONARY_PATH("File (blank: default):"),
  DICTIONARY_CHANGED("Dictionary switched."),
  DICTIONARY(" ADD TRANSLATION"),
  ENGLISH("English :"),
  RUSSIAN("Russian :"),
  DICTIONARY_HINT("Enter: next field / save"),
  SAVED("Translation saved."),
  DICTIONARY_RESIZE("Resize terminal to at least 90 × 22."),
  HERO("Hero adventure"),
  REFLECTION("Annotations / reflection"),
  TRANSLATOR("Dictionary translator"),
  STREAMS("Stream API"),
  FINISHED("\n[Program finished]\n"),
  INPUT_CLOSED("\nInput closed: "),
  RESIZE("Resize terminal to at least 55 × 18. Ctrl+C quits."),
  PROGRAMS(" OOP PROGRAMS"),
  CONSOLE(" CONSOLE"),
  FOCUSED(" • focused"),
  RUNNING(" • running"),
  IDLE(" • idle"),
  SIDEBAR_HINT(" Tab: sidebar"),
  RUN_HINT(" Enter: run • q: quit"),
  INPUT_HINT("Input (Tab): "),
  HELP("Tab: change focus • PgUp/PgDn: scroll • Ctrl+C: quit"),
  UNKNOWN("Unknown program: "),
  RUN_ERROR("\nUnable to run program: "),
  INPUT_ERROR("Unable to open input: ");

  private final String value;

  UiText(String value) {
    this.value = value;
  }

  public String value() {
    return value;
  }

  @Override
  public String toString() {
    return value;
  }
}
