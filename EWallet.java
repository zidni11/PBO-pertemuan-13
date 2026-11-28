public class EWallet extends Pembayaran implements Struk {
    private String namaAkun;

    public EWallet(String nomor, double jumlah, String namaAkun) {
        super(nomor, jumlah);
        if (namaAkun == null || namaAkun.isBlank()) {
            throw new IllegalArgumentException("Nama akun tidak boleh kosong");
        }
        this.namaAkun = namaAkun;
    }

    public String getNamaAkun() {
        return namaAkun;
    }

    @Override
    public long hitungBiaya() {
        return Math.round(jumlah * 0.015);
    }

    @Override
    protected String detailPembayaran() {
        return "E-Wallet (" + namaAkun + ")";
    }

    /**
     * Mencetak struk ringkas untuk pembayaran e-wallet.
     */
    @Override
    public void cetakStruk() {
        System.out.println("=== STRUK E-WALLET ===");
        System.out.println("Nomor  : " + nomor);
        System.out.println("Akun   : " + namaAkun);
        System.out.println("Jumlah : " + formatRupiah(jumlah));
        System.out.println("Biaya  : " + formatRupiah(hitungBiaya()));
        System.out.println("Total  : " + formatRupiah(hitungTotalBayar()));
    }
}
