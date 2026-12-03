import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/** Satu transaksi penjualan dengan banyak item. */
public class Transaction {
    private static final double TIER_1_MIN = 100000; // diskon 5%
    private static final double TIER_2_MIN = 500000; // diskon 10%

    private String transactionId;
    private LocalDateTime dateTime;
    private ArrayList<TransactionItem> items;
    private String paymentMethod;
    private double amountPaid;

    public Transaction(String transactionId) {
        this.transactionId = transactionId;
        this.dateTime = LocalDateTime.now();
        this.items = new ArrayList<>();
    }

    public String getTransactionId() { return transactionId; }
    public LocalDateTime getDateTime() { return dateTime; }
    public ArrayList<TransactionItem> getItems() { return items; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public double getAmountPaid() { return amountPaid; }
    public void setAmountPaid(double amountPaid) { this.amountPaid = amountPaid; }

    /** Menambah item ke keranjang. Jika produk sama, jumlahnya digabung. */
    public void addItem(Product product, int quantity) throws InsufficientStockException {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0.");
        }
        for (TransactionItem item : items) {
            if (item.getProduct().getId().equals(product.getId())) {
                if (item.getQuantity() + quantity > product.getStock()) {
                    throw new InsufficientStockException(product.getName(), product.getStock());
                }
                item.addQuantity(quantity);
                return;
            }
        }
        if (quantity > product.getStock()) {
            throw new InsufficientStockException(product.getName(), product.getStock());
        }
        items.add(new TransactionItem(product, quantity));
    }

    public double getSubtotal() {
        double sum = 0;
        for (TransactionItem item : items) {
            sum += item.getSubtotal();
        }
        return sum;
    }

    /** Persentase diskon berdasarkan subtotal (0, 5, atau 10). */
    public int getDiscountPercent() {
        double subtotal = getSubtotal();
        if (subtotal >= TIER_2_MIN) return 10;
        if (subtotal >= TIER_1_MIN) return 5;
        return 0;
    }

    public double getDiscountAmount() {
        return getSubtotal() * getDiscountPercent() / 100.0;
    }

    public double getTotal() {
        return getSubtotal() - getDiscountAmount();
    }

    public double getChange() {
        return amountPaid - getTotal();
    }

    /** Mencetak struk ke layar konsol. */
    public void printReceipt() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        String line = "==========================================";
        System.out.println(line);
        System.out.println("          TOKO RETAIL (TR) BANDUNG");
        System.out.println(line);
        System.out.println("No. Transaksi : " + transactionId);
        System.out.println("Tanggal       : " + dateTime.format(fmt));
        System.out.println("------------------------------------------");
        for (TransactionItem item : items) {
            System.out.println(item.getProduct().getName());
            System.out.printf("   %d x %s = %s%n", item.getQuantity(),
                    FormatUtil.rupiah(item.getProduct().getPrice()),
                    FormatUtil.rupiah(item.getSubtotal()));
        }
        System.out.println("------------------------------------------");
        System.out.println("Subtotal      : " + FormatUtil.rupiah(getSubtotal()));
        System.out.println("Diskon (" + getDiscountPercent() + "%)   : -" + FormatUtil.rupiah(getDiscountAmount()));
        System.out.println("TOTAL         : " + FormatUtil.rupiah(getTotal()));
        System.out.println("Pembayaran    : " + paymentMethod);
        System.out.println("Dibayar       : " + FormatUtil.rupiah(amountPaid));
        System.out.println("Kembalian     : " + FormatUtil.rupiah(getChange()));
        System.out.println(line);
        System.out.println("        Terima kasih atas kunjungan Anda");
        System.out.println(line);
    }
}