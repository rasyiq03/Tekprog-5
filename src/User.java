import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class User {
  private final String id;
  private final String name;
  private final UserType type;
  private final Set<String> borrowedBooks;
  private final Set<String> purchasedBooks;

  public User(String id, String name, UserType type) {
    this.id = id;
    this.name = name;
    this.type = type;
    this.borrowedBooks = ConcurrentHashMap.newKeySet(); // Thread-safe set
    this.purchasedBooks = ConcurrentHashMap.newKeySet(); // Thread-safe set
  }

  public String getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public UserType getType() {
    return type;
  }

  public Set<String> getBorrowedBooks() {
    return Collections.unmodifiableSet(borrowedBooks);
  }

  public Set<String> getPurchasedBooks() {
    return Collections.unmodifiableSet(purchasedBooks);
  }

  public boolean borrowBook(String bookId) {
    if (borrowedBooks.size() >= type.getMaxBorrowItems()) {
      System.out.println("Anda sudah meminjam buku maksimal (" + type.getMaxBorrowItems() + " buku)!");
      return false;
    }

    return borrowedBooks.add(bookId);
  }

  public boolean returnBook(String bookId) {
    return borrowedBooks.remove(bookId);
  }

  public boolean purchaseBook(String bookId) {
    return purchasedBooks.add(bookId);
  }

  @Override
  public String toString() {
    return String.format("User{id='%s', name='%s', type=%s}", id, name, type);
  }
}
