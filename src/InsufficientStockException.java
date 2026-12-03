/** Exception khusus: jumlah yang diminta melebihi stok tersedia. */
public class InsufficientStockException extends Exception {
    public InsufficientStockException(String productName, int available) {
        super("Stok " + productName + " tidak cukup. Stok tersedia: " + available);
    }
}