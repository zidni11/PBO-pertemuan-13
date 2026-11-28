import java.util.List;

public class Main {
    public static void main(String[] args) {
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
        System.out.println("Diskon 15%        : "
                + Pembayaran.formatRupiah(produk1.hitungDiskon(15)));
        System.out.println("Harga setelah 15% : "
                + Pembayaran.formatRupiah(produk1.hitungHargaSetelahDiskon(15)));

        System.out.println("-- Diskon polimorfik via Checkout (10%) --");
        checkout.terapkanDiskon(List.of(produk2), 10);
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
            System.out.println("-----------------------------------");
        }
        System.out.println();
    }

    private static void ujiInvoice(Invoice... daftar) {
        System.out.println("=== Invoice (extends CetakBukti) ===");
        for (Invoice invoice : daftar) {
            invoice.cetakInvoice();
            System.out.println("-----------------------------------");
        }
    }
}
