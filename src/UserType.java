enum UserType {
  STUDENT(7, 3), TEACHER(14, 5);

  private final int maxBorrowDays;
  private final int maxBorrowItems;

  UserType(int maxBorrowDays, int maxBorrowItems) {
    this.maxBorrowDays = maxBorrowDays;
    this.maxBorrowItems = maxBorrowItems;
  }

  public int getMaxBorrowDays() {
    return maxBorrowDays;
  }

  public int getMaxBorrowItems() {
    return maxBorrowItems;
  }
}
