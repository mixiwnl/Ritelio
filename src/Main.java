import java.util.ArrayList;
import java.util.Scanner;

/** Kelas utama: menampilkan menu dan membaca input pengguna. */
public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final StoreManager store = new StoreManager();

    // Garis pemisah supaya tiap sesi mudah dibedakan
    private static final String LINE = "============================================================";
    private static final String THIN = "------------------------------------------------------------";

    public static void main(String[] args) {
        boolean running = true;
        while (running) { // loop menu berulang sampai pengguna keluar
            showMenu();
            int choice = readInt("Pilih menu (0-7): ");
            switch (choice) {
                case 1:
                    printSectionHeader("DAFTAR SEMUA PRODUK");
                    store.printAllProducts();
                    pause();
                    break;
                case 2: searchProduct(); break;
                case 3: addProduct(); break;
                case 4: newTransaction(); break;
                case 5:
                    printSectionHeader("RINGKASAN PENJUALAN HARIAN");
                    store.printDailySummary();
                    pause();
                    break;
                case 6:
                    printSectionHeader("PRODUK STOK MENIPIS");
                    store.printLowStock();
                    pause();
                    break;
                case 7:
                    printSectionHeader("TIGA PRODUK TERLARIS");
                    store.printTopThree();
                    pause();
                    break;
                case 0:
                    running = false;
                    printSectionHeader("TERIMA KASIH");
                    System.out.println("Program selesai.");
                    break;
                default:
                    System.out.println("\n[!] Pilihan tidak valid, masukkan angka 0 sampai 7.");
            }
        }
        scanner.close();
    }

    // ---------- Tampilan ----------

    private static void showMenu() {
        System.out.println(LINE);
        System.out.println("            SISTEM TOKO RETAIL BANDUNG");
        System.out.println(LINE);
        System.out.println("  1. Tampilkan semua produk");
        System.out.println("  2. Cari produk (nama/kategori)");
        System.out.println("  3. Tambah produk baru");
        System.out.println("  4. Transaksi penjualan baru");
        System.out.println("  5. Ringkasan penjualan harian");
        System.out.println("  6. Produk stok menipis");
        System.out.println("  7. Tiga produk terlaris");
        System.out.println("  0. Keluar");
        System.out.println(THIN);
    }

    /** Judul sesi: diberi baris kosong dan garis agar terpisah dari output sebelumnya. */
    private static void printSectionHeader(String title) {
        System.out.println();
        System.out.println(LINE);
        System.out.println("  " + title);
        System.out.println(LINE);
    }

    /** Menahan layar sampai pengguna menekan Enter, lalu memberi jarak sebelum menu. */
    private static void pause() {
        System.out.println(THIN);
        System.out.print("Tekan Enter untuk kembali ke menu...");
        scanner.nextLine();
        System.out.println();
        System.out.println();
    }

    // ---------- Helper input dengan try-catch ----------

    private static int readInt(String prompt) {
        while (true) {
            System.out.print("> " + prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("[!] Input harus berupa angka bulat. Coba lagi.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print("> " + prompt);
            try {
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("[!] Input harus berupa angka. Coba lagi.");
            }
        }
    }

    private static String readText(String prompt) {
        System.out.print("> " + prompt);
        return scanner.nextLine().trim();
    }

    // ---------- Fitur menu ----------

    private static void searchProduct() {
        printSectionHeader("CARI PRODUK");
        String keyword = readText("Masukkan nama atau kategori: ");
        System.out.println(THIN);
        ArrayList<Product> result = store.searchProducts(keyword);
        if (result.isEmpty()) {
            System.out.println("[!] Produk tidak ditemukan.");
        } else {
            System.out.println("Ditemukan " + result.size() + " produk:");
            store.printProductHeader();
            for (Product p : result) {
                System.out.println(p);
            }
        }
        pause();
    }

    private static void addProduct() {
        printSectionHeader("TAMBAH PRODUK BARU");
        try {
            String id = readText("Kode produk   : ");
            String name = readText("Nama produk   : ");
            String category = readText("Kategori      : ");
            double price = readDouble("Harga (Rp)    : ");
            int stock = readInt("Stok awal      : ");
            store.addProduct(new Product(id, name, category, price, stock));
            System.out.println(THIN);
            System.out.println("[OK] Produk " + name + " berhasil ditambahkan.");
        } catch (IllegalArgumentException e) {
            System.out.println(THIN);
            System.out.println("[GAGAL] " + e.getMessage());
        }
        pause();
    }

    private static void newTransaction() {
        Transaction trx = store.createTransaction();
        printSectionHeader("TRANSAKSI BARU (" + trx.getTransactionId() + ")");

        // Langkah 1: isi keranjang
        System.out.println("Langkah 1 dari 3: Pilih produk");
        System.out.println(THIN);
        store.printAllProducts();
        System.out.println(THIN);

        boolean adding = true;
        while (adding) {
            String id = readText("Kode produk (ketik SELESAI jika sudah): ");
            if (id.equalsIgnoreCase("SELESAI")) {
                adding = false;
            } else {
                try {
                    Product product = store.findById(id);
                    int qty = readInt("Jumlah " + product.getName() + ": ");
                    trx.addItem(product, qty);
                    System.out.println("[OK] " + qty + " x " + product.getName() + " masuk keranjang.");
                } catch (ProductNotFoundException | InsufficientStockException
                         | IllegalArgumentException e) {
                    System.out.println("[GAGAL] " + e.getMessage());
                }
                System.out.println();
            }
        }

        if (trx.getItems().isEmpty()) {
            System.out.println("[!] Keranjang kosong, transaksi dibatalkan.");
            pause();
            return;
        }

        // Langkah 2: ringkasan belanja
        System.out.println();
        System.out.println("Langkah 2 dari 3: Ringkasan belanja");
        System.out.println(THIN);
        for (TransactionItem item : trx.getItems()) {
            System.out.printf("  %-24s %3d x %s%n", item.getProduct().getName(),
                    item.getQuantity(), FormatUtil.rupiah(item.getProduct().getPrice()));
        }
        System.out.println(THIN);
        System.out.printf("  %-10s : %s%n", "Subtotal", FormatUtil.rupiah(trx.getSubtotal()));
        System.out.printf("  %-10s : %d%%%n", "Diskon", trx.getDiscountPercent());
        System.out.printf("  %-10s : %s%n", "TOTAL", FormatUtil.rupiah(trx.getTotal()));

        // Langkah 3: pembayaran
        System.out.println();
        System.out.println("Langkah 3 dari 3: Pembayaran");
        System.out.println(THIN);
        int method = 0;
        while (method != 1 && method != 2) {
            method = readInt("Metode pembayaran (1=Tunai, 2=Transfer): ");
        }
        String methodName = "Transfer";
        double paid = trx.getTotal(); // transfer dianggap dibayar pas
        if (method == 1) {
            methodName = "Tunai";
            paid = readDouble("Uang diterima (Rp): ");
            while (paid < trx.getTotal()) {
                System.out.println("[!] Uang kurang. Total: " + FormatUtil.rupiah(trx.getTotal()));
                paid = readDouble("Uang diterima (Rp): ");
            }
        }

        try {
            store.completeTransaction(trx, methodName, paid);
            System.out.println();
            System.out.println("[OK] Transaksi berhasil. Struk:");
            System.out.println();
            trx.printReceipt();
        } catch (InsufficientStockException e) {
            System.out.println("[GAGAL] Transaksi gagal: " + e.getMessage());
        }
        pause();
    }
}