/** Utilitas pemformatan angka ke Rupiah. */
public class FormatUtil {
    public static String rupiah(double amount) {
        // %,.0f menghasilkan pemisah ribuan, lalu diganti titik gaya Indonesia
        return "Rp" + String.format("%,.0f", amount).replace(',', '.');
    }
}