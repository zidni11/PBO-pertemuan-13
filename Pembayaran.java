import java.util.Locale;

public abstract class Pembayaran implements DapatDibayar {
    /** Garis pemisah yang dipakai pada keluaran transaksi. */
    public static final String GARIS_PEMISAH = "-----------------------------------";

    private static final String LOCALE_ID = "id-ID";
    private static final String PESAN_NOMOR_KOSONG = "Nomor transaksi tidak boleh kosong";
    private static final String PESAN_JUMLAH_NEGATIF = "Jumlah tidak boleh negatif";

    private static int jumlahTransaksi = 0;

    protected final String nomor;
    protected final double jumlah;
    private StatusPesanan status = StatusPesanan.BARU;

    public Pembayaran(String nomor, double jumlah) {
        if (nomor == null || nomor.isBlank()) {
            throw new IllegalArgumentException(PESAN_NOMOR_KOSONG);
        }
        if (jumlah < 0) {
            throw new IllegalArgumentException(PESAN_JUMLAH_NEGATIF);
        }
        this.nomor = nomor;
        this.jumlah = jumlah;
        jumlahTransaksi++;
    }

    /**
     * Mengambil jumlah objek transaksi yang telah dibuat.
     *
     * @return jumlah transaksi yang dibuat sejak program berjalan
     */
    public static int getJumlahTransaksi() {
        return jumlahTransaksi;
    }

    public String getNomor() {
        return nomor;
    }

    public double getJumlah() {
        return jumlah;
    }

    /**
     * Mengambil status pesanan saat ini.
     *
     * @return status pesanan
     */
    public StatusPesanan getStatus() {
        return status;
    }

    /**
     * Memajukan status pesanan ke tahap berikutnya.
     *
     * @return status pesanan setelah dimajukan
     */
    public StatusPesanan majukanStatus() {
        status = status.berikutnya();
        return status;
    }

    /**
     * Menghitung total pembayaran dari jumlah transaksi dan biaya tambahan.
     * Biaya bertipe long dilebarkan secara eksplisit ke double agar hasilnya
     * konsisten dengan tipe kembalian double.
     *
     * @return total yang harus dibayar
     */
    @Override
    public double hitungTotalBayar() {
        final long biaya = hitungBiaya();
        return jumlah + (double) biaya;
    }

    public abstract long hitungBiaya();

    protected String detailPembayaran() {
        return "-";
    }

    public final void proses() {
        final long biaya = hitungBiaya();
        final double total = jumlah + (double) biaya;

        System.out.println("Nomor Transaksi : " + nomor);
        System.out.println("Jumlah          : " + formatRupiah(jumlah));
        System.out.println("Biaya           : " + formatRupiah(biaya));
        System.out.println("Total           : " + formatRupiah(total));
        System.out.println("Status          : " + status.getKeterangan());
        System.out.println("Detail          : " + detailPembayaran());
    }

    protected static String formatRupiah(double nilai) {
        return "Rp " + String.format(Locale.forLanguageTag(LOCALE_ID), "%,.0f", nilai);
    }
}
