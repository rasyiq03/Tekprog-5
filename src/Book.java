// Record untuk menyimpan data buku
record Book(String id, String title, String author, int year, Category category, double price, int stock) {
  @Override
  public String toString() {
    return String.format("ID: %s | %s oleh %s (%d) | Kategori: %s | Harga: Rp%.2f | Stok: %d",
        id, title, author, year, category, price, stock);
  }

  public Book updateStock(int newStock) {
    return new Book(id, title, author, year, category, price, newStock);
  }
}
