import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

// Class utama perpustakaan
class Library {
  private final Map<String, Book> books;
  private final Map<String, User> users;
  private final Queue<Borrowing> borrowingQueue;
  private final Map<String, Map<String, Borrowing>> activeBorrowings; // userId -> (bookId -> Borrowing)

  public Library() {
    this.books = new ConcurrentHashMap<>();
    this.users = new ConcurrentHashMap<>();
    this.borrowingQueue = new ConcurrentLinkedQueue<>();
    this.activeBorrowings = new ConcurrentHashMap<>();
  }

  public void initialize() {
    // Menambahkan buku sampel menggunakan Map.of (immutable map)
    Map<String, Book> sampleBooks = Map.of(
        "B001", new Book("B001", "Java Programming", "John Doe", 2020, Category.TECHNOLOGY, 150000, 5),
        "B002", new Book("B002", "Data Structures", "Jane Smith", 2019, Category.TECHNOLOGY, 120000, 3),
        "B003", new Book("B003", "Algorithms", "Robert Brown", 2018, Category.TECHNOLOGY, 130000, 2),
        "B004", new Book("B004", "History of Java", "Michael Johnson", 2021, Category.HISTORY, 100000, 4),
        "B005", new Book("B005", "The Great Novel", "Sarah Williams", 2022, Category.FICTION, 85000, 10));

    books.putAll(sampleBooks);

    // Menambahkan user sampel menggunakan List.of (immutable list)
    List.of(
        new User("U001", "Budi Santoso", UserType.STUDENT),
        new User("U002", "Ani Wijaya", UserType.STUDENT),
        new User("U003", "Dr. Siti Rahayu", UserType.TEACHER)).forEach(user -> users.put(user.getId(), user));
  }

  public void addBook(Book book) {
    books.put(book.id(), book);
  }

  public void addUser(User user) {
    users.put(user.getId(), user);
  }

  public Optional<Book> getBook(String bookId) {
    return Optional.ofNullable(books.get(bookId));
  }

  public Optional<User> getUser(String userId) {
    return Optional.ofNullable(users.get(userId));
  }

  public void displayAllBooks() {
    System.out.println("\n===== DAFTAR BUKU =====");

    if (books.isEmpty()) {
      System.out.println("Tidak ada buku di perpustakaan.");
    } else {
      books.values().forEach(System.out::println);
    }
  }

  public void searchBooks(Predicate<Book> criteria) {
    System.out.println("\n===== HASIL PENCARIAN =====");

    Set<Book> result = books.values().stream()
        .filter(criteria)
        .collect(Collectors.toSet());

    if (result.isEmpty()) {
      System.out.println("Tidak ada buku yang sesuai kriteria pencarian.");
    } else {
      result.forEach(System.out::println);
    }
  }

  public void borrowBook(User user, String bookId) {
    Optional<Book> bookOpt = getBook(bookId);

    bookOpt.ifPresentOrElse(
        book -> {
          if (book.stock() <= 0) {
            System.out.println("Maaf, stok buku tidak tersedia!");
            return;
          }

          if (user.getBorrowedBooks().contains(bookId)) {
            System.out.println("Anda sudah meminjam buku ini!");
            return;
          }

          if (user.borrowBook(bookId)) {
            // Update stok buku
            books.put(bookId, book.updateStock(book.stock() - 1));

            // Buat record peminjaman
            LocalDate borrowDate = LocalDate.now();
            LocalDate dueDate = borrowDate.plusDays(user.getType().getMaxBorrowDays());
            Borrowing borrowing = new Borrowing(user.getId(), bookId, borrowDate, dueDate);

            // Tambahkan ke queue dan map peminjaman aktif
            borrowingQueue.offer(borrowing);
            activeBorrowings.computeIfAbsent(user.getId(), k -> new ConcurrentHashMap<>())
                .put(bookId, borrowing);

            System.out.println("Buku berhasil dipinjam! Harap dikembalikan sebelum: " + dueDate);
          } else {
            System.out.println("Gagal meminjam buku!");
          }
        },
        () -> System.out.println("Buku dengan ID " + bookId + " tidak ditemukan!"));
  }

  public void returnBook(User user, String bookId) {
    if (!user.getBorrowedBooks().contains(bookId)) {
      System.out.println("Anda tidak meminjam buku ini!");
      return;
    }

    Optional<Book> bookOpt = getBook(bookId);

    bookOpt.ifPresentOrElse(
        book -> {
          if (user.returnBook(bookId)) {
            // Update stok buku
            books.put(bookId, book.updateStock(book.stock() + 1));

            // Hapus dari peminjaman aktif
            Map<String, Borrowing> userBorrowings = activeBorrowings.get(user.getId());
            if (userBorrowings != null) {
              Borrowing borrowing = userBorrowings.remove(bookId);
              if (userBorrowings.isEmpty()) {
                activeBorrowings.remove(user.getId());
              }

              // Cek keterlambatan
              if (borrowing != null && LocalDate.now().isAfter(borrowing.dueDate())) {
                System.out.println("Pengembalian terlambat! Harap bayar denda.");
              }
            }

            System.out.println("Buku berhasil dikembalikan!");
          } else {
            System.out.println("Gagal mengembalikan buku!");
          }
        },
        () -> System.out.println("Buku dengan ID " + bookId + " tidak ditemukan!"));
  }

  public void purchaseBook(User user, String bookId) {
    Optional<Book> bookOpt = getBook(bookId);

    bookOpt.ifPresentOrElse(
        book -> {
          if (book.stock() <= 0) {
            System.out.println("Maaf, stok buku tidak tersedia!");
            return;
          }

          if (user.purchaseBook(bookId)) {
            // Update stok buku
            books.put(bookId, book.updateStock(book.stock() - 1));
            System.out.println("Buku berhasil dibeli dengan harga: Rp" + book.price());
          } else {
            System.out.println("Gagal membeli buku!");
          }
        },
        () -> System.out.println("Buku dengan ID " + bookId + " tidak ditemukan!"));
  }

  public void displayBorrowedBooks(User user) {
    System.out.println("\n===== BUKU YANG DIPINJAM =====");

    Set<String> borrowedIds = user.getBorrowedBooks();

    if (borrowedIds.isEmpty()) {
      System.out.println("Tidak ada buku yang sedang dipinjam.");
    } else {
      borrowedIds.forEach(id -> {
        getBook(id).ifPresent(book -> {
          System.out.println(book);

          Map<String, Borrowing> userBorrowings = activeBorrowings.get(user.getId());
          if (userBorrowings != null) {
            Borrowing borrowing = userBorrowings.get(id);
            if (borrowing != null) {
              System.out.println("  Tanggal Pinjam: " + borrowing.borrowDate());
              System.out.println("  Tenggat Waktu: " + borrowing.dueDate());

              if (LocalDate.now().isAfter(borrowing.dueDate())) {
                System.out.println("  Status: TERLAMBAT");
              } else {
                System.out.println("  Status: Aktif");
              }
            }
          }
        });
      });
    }
  }

  public void displayPurchasedBooks(User user) {
    System.out.println("\n===== BUKU YANG DIBELI =====");

    Set<String> purchasedIds = user.getPurchasedBooks();

    if (purchasedIds.isEmpty()) {
      System.out.println("Tidak ada buku yang telah dibeli.");
    } else {
      purchasedIds.forEach(id -> getBook(id).ifPresent(System.out::println));
    }
  }
}
