/** Satu baris item dalam transaksi: produk dan jumlahnya. */
public class TransactionItem {
    private Product product;
    private int quantity;

    public TransactionItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public void addQuantity(int extra) { this.quantity += extra; }

    public double getSubtotal() {
        return product.getPrice() * quantity;
    }
}