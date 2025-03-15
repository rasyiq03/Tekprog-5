import java.util.Scanner;
import java.util.List;
import java.util.ArrayList;

public class LibrarySystem {
  public static void main(String[] args) {
    Library library = new Library();
    Scanner scanner = new Scanner(System.in);
    boolean running = true;
    List<String> History = new ArrayList<>();
    // Menambahkan beberapa data awal
    library.initialize();

    while (running) {
      System.out.println("\n===== SISTEM PERPUSTAKAAN =====");
      System.out.println("1. Login");
      System.out.println("2. Registrasi User Baru");
      System.out.println("3. Keluar");
      System.out.print("Pilih menu: ");

      int choice = Integer.parseInt(scanner.nextLine());

      switch (choice) {
        case 1:
          System.out.print("Masukkan ID User: ");
          String userId = scanner.nextLine();

          library.getUser(userId).ifPresentOrElse(
              user -> handleUserMenu(scanner, library, user, History),
              () -> System.out.println("User tidak ditemukan!"));
          break;
        case 2:
          registerNewUser(scanner, library);
          break;
        case 3:
          running = false;
          break;
        default:
          System.out.println("Pilihan tidak valid!");
      }
    }

    scanner.close();
    System.out.println("Program selesai.");
  }

  private static void registerNewUser(Scanner scanner, Library library) {
    System.out.print("Masukkan ID User baru: ");
    String id = scanner.nextLine();

    System.out.print("Masukkan nama: ");
    String name = scanner.nextLine();

    System.out.print("Tipe user (STUDENT/TEACHER): ");
    String typeStr = scanner.nextLine();
    UserType type = UserType.valueOf(typeStr.toUpperCase());

    User newUser = new User(id, name, type);
    library.addUser(newUser);
    System.out.println("User berhasil ditambahkan!");
  }

  private static void handleUserMenu(Scanner scanner, Library library, User user, List<String> History) {
    History.add(user.getName());
    boolean userSession = true;

    while (userSession) {
      System.out.println("\n===== MENU USER: " + user.getName() + " =====");
      System.out.println("1. Lihat Semua Buku");
      System.out.println("2. Cari Buku");
      System.out.println("3. Pinjam Buku");
      System.out.println("4. Kembalikan Buku");
      System.out.println("5. Beli Buku");
      System.out.println("6. Lihat Buku yang Dipinjam");
      System.out.println("7. Lihat Buku yang Dibeli");
      System.out.println("8. Logout");
      System.out.print("Pilih menu: ");

      int choice = Integer.parseInt(scanner.nextLine());

      switch (choice) {
        case 1:
          library.displayAllBooks();
          break;
        case 2:
          searchBooks(scanner, library);
          break;
        case 3:
          borrowBook(scanner, library, user);
          break;
        case 4:
          returnBook(scanner, library, user);
          break;
        case 5:
          purchaseBook(scanner, library, user);
          break;
        case 6:
          library.displayBorrowedBooks(user);
          break;
        case 7:
          library.displayPurchasedBooks(user);
          break;
        case 8:
          userSession = false;
          break;
        default:
          System.out.println("Pilihan tidak valid!");
      }
    }
  }

  private static void searchBooks(Scanner scanner, Library library) {
    System.out.println("\n===== CARI BUKU =====");
    System.out.println("1. Cari berdasarkan judul");
    System.out.println("2. Cari berdasarkan penulis");
    System.out.println("3. Cari berdasarkan kategori");
    System.out.print("Pilih metode pencarian: ");

    int searchMethod = Integer.parseInt(scanner.nextLine());
    System.out.print("Masukkan kata kunci: ");
    String keyword = scanner.nextLine();

    switch (searchMethod) {
      case 1:
        library.searchBooks(book -> book.title().toLowerCase().contains(keyword.toLowerCase()));
        break;
      case 2:
        library.searchBooks(book -> book.author().toLowerCase().contains(keyword.toLowerCase()));
        break;
      case 3:
        library.searchBooks(book -> book.category().name().toLowerCase().contains(keyword.toLowerCase()));
        break;
      default:
        System.out.println("Metode pencarian tidak valid!");
    }
  }

  private static void borrowBook(Scanner scanner, Library library, User user) {
    System.out.print("Masukkan ID buku yang ingin dipinjam: ");
    String bookId = scanner.nextLine();

    library.borrowBook(user, bookId);
  }

  private static void returnBook(Scanner scanner, Library library, User user) {
    System.out.print("Masukkan ID buku yang ingin dikembalikan: ");
    String bookId = scanner.nextLine();

    library.returnBook(user, bookId);
  }

  private static void purchaseBook(Scanner scanner, Library library, User user) {
    System.out.print("Masukkan ID buku yang ingin dibeli: ");
    String bookId = scanner.nextLine();

    library.purchaseBook(user, bookId);
  }
}
