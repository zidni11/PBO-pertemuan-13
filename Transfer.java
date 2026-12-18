import java.io.Serializable;

public class Transfer extends Pembayaran implements Invoice, Serializable {
    private static final long serialVersionUID = 1L;

    private static final long BIAYA_ADMIN = 4000L;

    private final String bank;

    public Transfer(String nomor, double jumlah, String bank) {
        super(nomor, jumlah);
        if (bank == null || bank.isBlank()) {
            throw new IllegalArgumentException("Nama bank tidak boleh kosong");
        }
        this.bank = bank;
    }

    public String getBank() {
        return bank;
    }

    @Override
    public long hitungBiaya() {
        return BIAYA_ADMIN;
    }

    @Override
    protected String detailPembayaran() {
        return "Transfer Bank (" + bank + ")";
    }

    /**
     * Mencetak invoice resmi untuk pembayaran transfer bank.
     */
    @Override
    public void cetakInvoice() {
        System.out.println("=== INVOICE TRANSFER BANK ===");
        System.out.println(GARIS_PEMISAH);
        System.out.println("Nomor Transaksi : " + nomor);
        System.out.println("Bank            : " + bank);
        System.out.println("Jumlah          : " + formatRupiah(jumlah));
        System.out.println("Biaya Admin     : " + formatRupiah(hitungBiaya()));
        System.out.println("Total Tagihan   : " + formatRupiah(hitungTotalBayar()));
        System.out.println("Detail          : " + detailPembayaran());
    }
}
