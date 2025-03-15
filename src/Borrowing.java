import java.time.LocalDate;

record Borrowing(String userId, String bookId, LocalDate borrowDate, LocalDate dueDate) {
  @Override
  public String toString() {
    return String.format("Peminjaman{userId='%s', bookId='%s', borrowDate=%s, dueDate=%s}",
        userId, bookId, borrowDate, dueDate);
  }
}