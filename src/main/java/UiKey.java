public enum UiKey {
  INTERRUPT("ctrl+c"),
  QUIT("q"),
  TAB("tab"),
  ESCAPE("esc"),
  PAGE_UP("pgup"),
  PAGE_DOWN("pgdown"),
  ENTER("enter"),
  BACKSPACE("backspace"),
  DELETE_BACKWARD("ctrl+h"),
  UP("up"),
  PREVIOUS("k"),
  DOWN("down"),
  NEXT("j"),
  ONE("1"),
  TWO("2"),
  THREE("3"),
  FOUR("4"),
  OTHER("");

  private final String value;

  UiKey(String value) {
    this.value = value;
  }

  public String value() {
    return value;
  }

  @Override
  public String toString() {
    return value;
  }

  public static UiKey from(String value) {
    for (UiKey key : values()) {
      if (key.value.equals(value)) {
        return key;
      }
    }

    return OTHER;
  }
}
