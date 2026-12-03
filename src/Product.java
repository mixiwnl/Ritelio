/** Merepresentasikan satu produk yang dijual di toko. */
public class Product {
    private String id;
    private String name;
    private String category;
    private double price;
    private int stock;
    private int unitsSold; // akumulasi unit terjual, untuk analitik terlaris

    public Product(String id, String name, String category, double price, int stock) {
        this.id = id;
        this.name = name;
        this.category = category;
        setPrice(price);
        setStock(stock);
        this.unitsSold = 0;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public int getStock() { return stock; }
    public int getUnitsSold() { return unitsSold; }

    public void setName(String name) { this.name = name; }
    public void setCategory(String category) { this.category = category; }

    public void setPrice(double price) {
        if (price < 0) throw new IllegalArgumentException("Harga tidak boleh negatif.");
        this.price = price;
    }

    public void setStock(int stock) {
        if (stock < 0) throw new IllegalArgumentException("Stok tidak boleh negatif.");
        this.stock = stock;
    }

    /** Mengurangi stok setelah penjualan dan mencatat unit terjual. */
    public void reduceStock(int quantity) throws InsufficientStockException {
        if (quantity > stock) {
            throw new InsufficientStockException(name, stock);
        }
        stock -= quantity;
        unitsSold += quantity;
    }

    @Override
    public String toString() {
        return String.format("%-6s | %-24s | %-16s | %12s | %5d",
                id, name, category, FormatUtil.rupiah(price), stock);
    }
}