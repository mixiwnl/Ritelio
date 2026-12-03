import java.time.LocalDate;
import java.util.ArrayList;

/** Pusat logika bisnis: produk, transaksi, dan laporan. */
public class StoreManager {
    private static final int LOW_STOCK_LIMIT = 10;

    private ArrayList<Product> products = new ArrayList<>();
    private ArrayList<Transaction> transactions = new ArrayList<>();
    private int trxCounter = 0;

    public StoreManager() {
        loadSampleData();
    }

    /** Data awal agar aplikasi langsung bisa dicoba. */
    private void loadSampleData() {
        products.add(new Product("P001", "Beras Premium 5kg", "Makanan", 68000, 50));
        products.add(new Product("P002", "Minyak Goreng 1L", "Makanan", 18000, 40));
        products.add(new Product("P003", "Mie Instan Goreng", "Makanan", 3500, 200));
        products.add(new Product("P004", "Air Mineral 600ml", "Minuman", 3500, 120));
        products.add(new Product("P005", "Teh Botol 450ml", "Minuman", 5000, 8));
        products.add(new Product("P006", "Kopi Sachet", "Minuman", 2500, 90));
        products.add(new Product("P007", "Sabun Cuci Piring 800ml", "Alat Kebersihan", 16000, 30));
        products.add(new Product("P008", "Pembersih Lantai 1L", "Alat Kebersihan", 15000, 6));
        products.add(new Product("P009", "Lampu LED 12W", "Elektronik", 35000, 25));
        products.add(new Product("P010", "Baterai AA (4 pcs)", "Elektronik", 22000, 9));
    }

    // ---------- Manajemen Produk ----------

    public void addProduct(Product newProduct) {
        for (Product p : products) {
            if (p.getId().equalsIgnoreCase(newProduct.getId())) {
                throw new IllegalArgumentException("Kode produk sudah dipakai.");
            }
        }
        products.add(newProduct);
    }

    public Product findById(String id) throws ProductNotFoundException {
        for (Product p : products) {
            if (p.getId().equalsIgnoreCase(id)) {
                return p;
            }
        }
        throw new ProductNotFoundException(id);
    }

    /** Mencari berdasarkan potongan nama atau kategori (tidak peka huruf besar/kecil). */
    public ArrayList<Product> searchProducts(String keyword) {
        ArrayList<Product> result = new ArrayList<>();
        String key = keyword.toLowerCase();
        for (Product p : products) {
            if (p.getName().toLowerCase().contains(key)
                    || p.getCategory().toLowerCase().contains(key)) {
                result.add(p);
            }
        }
        return result;
    }

    public void printProductHeader() {
        System.out.printf("%-6s | %-24s | %-16s | %12s | %5s%n",
                "ID", "Nama", "Kategori", "Harga", "Stok");
        System.out.println("-------------------------------------------------------------------------");
    }

    public void printAllProducts() {
        printProductHeader();
        for (Product p : products) {
            System.out.println(p);
        }
    }

    // ---------- Transaksi ----------

    public Transaction createTransaction() {
        trxCounter++;
        return new Transaction(String.format("TRX-%03d", trxCounter));
    }

    /** Menyelesaikan transaksi: kurangi stok semua item lalu simpan ke riwayat. */
    public void completeTransaction(Transaction trx, String method, double paid)
            throws InsufficientStockException {
        for (TransactionItem item : trx.getItems()) {
            item.getProduct().reduceStock(item.getQuantity());
        }
        trx.setPaymentMethod(method);
        trx.setAmountPaid(paid);
        transactions.add(trx);
    }

    // ---------- Laporan & Analitik ----------

    public void printDailySummary() {
        LocalDate today = LocalDate.now();
        int count = 0;
        double revenue = 0;
        for (Transaction t : transactions) {
            if (t.getDateTime().toLocalDate().equals(today)) {
                count++;
                revenue += t.getTotal();
            }
        }
        System.out.println("=== Ringkasan Penjualan Harian (" + today + ") ===");
        System.out.println("Jumlah transaksi : " + count);
        System.out.println("Total pendapatan : " + FormatUtil.rupiah(revenue));
    }

    public void printLowStock() {
        System.out.println("=== Produk Stok Menipis (< " + LOW_STOCK_LIMIT + " unit) ===");
        boolean found = false;
        for (Product p : products) {
            if (p.getStock() < LOW_STOCK_LIMIT) {
                System.out.println(p);
                found = true;
            }
        }
        if (!found) {
            System.out.println("Semua stok aman.");
        }
    }

    public void printTopThree() {
        // salin daftar agar urutan asli products tidak berubah
        ArrayList<Product> sorted = new ArrayList<>(products);
        sorted.sort((a, b) -> Integer.compare(b.getUnitsSold(), a.getUnitsSold()));
        System.out.println("=== 3 Produk Terlaris ===");
        int shown = 0;
        for (int i = 0; i < sorted.size() && shown < 3; i++) {
            if (sorted.get(i).getUnitsSold() > 0) {
                shown++;
                System.out.println(shown + ". " + sorted.get(i).getName()
                        + " - " + sorted.get(i).getUnitsSold() + " unit");
            }
        }
        if (shown == 0) {
            System.out.println("Belum ada penjualan.");
        }
    }
}