/** Exception khusus: produk dengan kode tertentu tidak ada. */
public class ProductNotFoundException extends Exception {
    public ProductNotFoundException(String productId) {
        super("Produk dengan kode '" + productId + "' tidak ditemukan.");
    }
}