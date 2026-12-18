import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Main {
    private static final int PERSEN_DISKON_UTAMA = 15;
    private static final int PERSEN_DISKON_POLIMORFIK = 10;
    private static final int JUMLAH_TRANSAKSI_DIHARAPKAN = 3;

    public static void main(String[] args)
            throws IOException, ClassNotFoundException, TransaksiTidakValidException {
        Checkout checkout = new Checkout();

        Transfer transfer = new Transfer("TRX001", 150000, "BCA");
        EWallet ewallet = new EWallet("TRX002", 75000, "GoPay");
        COD cod = new COD("TRX003", 90000, "Jl. Merdeka No. 10");
        Produk produk1 = new Produk("PRD01", "Mechanical Keyboard", 450000);
        Produk produk2 = new Produk("PRD02", "Wireless Mouse", 150000);

        ujiDapatDibayar(transfer, ewallet, cod);
        ujiDapatDiskon(checkout, produk1, produk2);
        ujiCetakBukti(checkout, transfer, ewallet, cod);
        ujiStruk(ewallet, cod);
        ujiInvoice(transfer);
        ujiJumlahTransaksi(JUMLAH_TRANSAKSI_DIHARAPKAN);
        ujiStatusPesanan(transfer);
        ujiWrapper(transfer, ewallet);
        ujiCustomException(transfer);
        ujiRiwayatTransaksi();
    }

    private static void ujiDapatDibayar(DapatDibayar... daftar) {
        System.out.println("=== DapatDibayar ===");
        for (DapatDibayar item : daftar) {
            System.out.println(item.getClass().getSimpleName() + " : "
                    + Pembayaran.formatRupiah(item.hitungTotalBayar()));
        }
        System.out.println();
    }

    private static void ujiDapatDiskon(Checkout checkout, Produk produk1, Produk produk2) {
        System.out.println("=== DapatDiskon ===");
        System.out.println(produk1);
        System.out.println("Diskon " + PERSEN_DISKON_UTAMA + "%        : "
                + Pembayaran.formatRupiah(produk1.hitungDiskon(PERSEN_DISKON_UTAMA)));
        System.out.println("Harga setelah " + PERSEN_DISKON_UTAMA + "% : "
                + Pembayaran.formatRupiah(produk1.hitungHargaSetelahDiskon(PERSEN_DISKON_UTAMA)));

        System.out.println("-- Diskon polimorfik via Checkout (" + PERSEN_DISKON_POLIMORFIK + "%) --");
        checkout.terapkanDiskon(List.of(produk2), PERSEN_DISKON_POLIMORFIK);
        System.out.println();
    }

    private static void ujiCetakBukti(Checkout checkout, CetakBukti... daftar) {
        System.out.println("=== CetakBukti (polimorfik) ===");
        checkout.cetakDaftarBukti(List.of(daftar));
        System.out.println();
    }

    private static void ujiStruk(Struk... daftar) {
        System.out.println("=== Struk (extends CetakBukti) ===");
        for (Struk struk : daftar) {
            struk.cetakStruk();
            System.out.println(Pembayaran.GARIS_PEMISAH);
        }
        System.out.println();
    }

    private static void ujiInvoice(Invoice... daftar) {
        System.out.println("=== Invoice (extends CetakBukti) ===");
        for (Invoice invoice : daftar) {
            invoice.cetakInvoice();
            System.out.println(Pembayaran.GARIS_PEMISAH);
        }
        System.out.println();
    }

    private static void ujiJumlahTransaksi(int jumlahDiharapkan) {
        System.out.println("=== jumlahTransaksi (static) ===");
        Integer jumlah = Pembayaran.getJumlahTransaksi(); // autoboxing int -> Integer
        System.out.println("Jumlah transaksi dibuat : " + jumlah);
        System.out.println("Sesuai perkiraan        : " + jumlah.equals(jumlahDiharapkan));
        System.out.println();
    }

    private static void ujiStatusPesanan(Pembayaran pembayaran)
            throws TransaksiTidakValidException {
        System.out.println("=== StatusPesanan ===");
        StatusPesanan status = pembayaran.getStatus();
        System.out.println("Awal : " + status + " - " + status.getKeterangan());
        while (status != StatusPesanan.SELESAI) {
            status = pembayaran.majukanStatus();
            System.out.println("Next : " + status + " - " + status.getKeterangan());
        }
        System.out.println();
    }

    private static void ujiWrapper(Transfer transfer, EWallet ewallet) {
        System.out.println("=== Wrapper Class & Autoboxing ===");
        Double totalTransfer = transfer.hitungTotalBayar(); // autoboxing double -> Double
        Double totalEWallet = ewallet.hitungTotalBayar();   // autoboxing double -> Double
        double selisih = totalTransfer - totalEWallet;      // unboxing Double -> double

        System.out.println("Total transfer (Double) : " + Pembayaran.formatRupiah(totalTransfer));
        System.out.println("Total e-wallet (Double) : " + Pembayaran.formatRupiah(totalEWallet));
        System.out.println("Selisih (unboxing)      : " + Pembayaran.formatRupiah(selisih));
        System.out.println("Total sama? (.equals()) : " + totalTransfer.equals(totalEWallet));

        Integer kecilA = 100;
        Integer kecilB = 100;
        Integer besarA = 200;
        Integer besarB = 200;

        System.out.println("100 == 100 (dalam cache)   : " + (kecilA == kecilB));
        System.out.println("200 == 200 (di luar cache) : " + (besarA == besarB));
        System.out.println("200.equals(200)            : " + besarA.equals(besarB));
        System.out.println();
    }

    private static void ujiCustomException(Pembayaran transaksi)
            throws TransaksiTidakValidException {
        System.out.println("=== Custom Exception ===");
        try {
            new Transfer("TRX-BATAS", Pembayaran.BATAS_MAKSIMAL_TRANSAKSI + 1, "BCA")
                    .validasiTransaksi();
            System.out.println("Tidak ada exception nominal (tidak diharapkan)");
        } catch (TransaksiTidakValidException e) {
            System.out.println("Nominal melebihi batas : " + e.getMessage());
        }

        while (transaksi.getStatus() != StatusPesanan.SELESAI) {
            transaksi.majukanStatus();
        }
        try {
            transaksi.majukanStatus();
            System.out.println("Status berhasil dimajukan (tidak diharapkan)");
        } catch (TransaksiTidakValidException e) {
            System.out.println("Status sudah selesai   : " + e.getMessage());
        }
        System.out.println();
    }

    private static void ujiRiwayatTransaksi() throws IOException, ClassNotFoundException {
        System.out.println("=== Riwayat Transaksi (Serializable) ===");
        Path berkas = Files.createTempFile("riwayat-transaksi-", ".ser");
        Path berkasTidakAda = berkas.resolveSibling("riwayat-tidak-ada.ser");
        try {
            RiwayatTransaksi riwayat = new RiwayatTransaksi(berkas);
            List<Pembayaran> transaksi = List.of(
                    new Transfer("TRX-R1", 150_000, "BCA"),
                    new EWallet("TRX-R2", 75_000, "GoPay"),
                    new COD("TRX-R3", 90_000, "Jl. Merdeka No. 10"));

            riwayat.simpan(transaksi);
            List<Pembayaran> hasil = riwayat.muat();
            System.out.println("Disimpan              : " + transaksi.size() + " transaksi");
            System.out.println("Dimuat kembali        : " + hasil.size() + " transaksi");
            System.out.println("Transaksi pertama     : "
                    + hasil.get(0).getClass().getSimpleName() + " - "
                    + Pembayaran.formatRupiah(hasil.get(0).hitungTotalBayar()));

            Files.deleteIfExists(berkasTidakAda);
            List<Pembayaran> hasilKosong = new RiwayatTransaksi(berkasTidakAda).muat();
            System.out.println("Berkas belum tersedia : " + hasilKosong.size()
                    + " transaksi (list kosong)");
        } finally {
            Files.deleteIfExists(berkas);
        }
        System.out.println();
    }
}
