public enum UiElement {
  TOP_LEFT("┌"),
  HORIZONTAL("─"),
  TOP_RIGHT("┐"),
  VERTICAL("│"),
  BOTTOM_LEFT("└"),
  BOTTOM_RIGHT("┘"),
  SELECTION("▸ "),
  CURSOR("█"),
  PROMPT("> ");

  private final String value;

  UiElement(String value) {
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
