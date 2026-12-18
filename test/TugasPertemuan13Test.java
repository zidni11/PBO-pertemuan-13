import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class TugasPertemuan13Test {

    @TempDir
    Path direktoriSementara;

    @Test
    void hitungTotalBayarBerbedaPerMetode() {
        Pembayaran transfer = new Transfer("TRX-T1", 150_000, "BCA");
        Pembayaran ewallet = new EWallet("TRX-T2", 75_000, "GoPay");
        Pembayaran codBerbayar = new COD("TRX-T3", 90_000, "Jl. Merdeka No. 10");
        Pembayaran codGratisOngkir = new COD("TRX-T4", 150_000, "Jl. Merdeka No. 10");

        assertEquals(154_000.0, transfer.hitungTotalBayar(), 0.001);
        assertEquals(76_125.0, ewallet.hitungTotalBayar(), 0.001);
        assertEquals(100_000.0, codBerbayar.hitungTotalBayar(), 0.001);
        assertEquals(150_000.0, codGratisOngkir.hitungTotalBayar(), 0.001);
    }

    @Test
    void validasiTransaksiMelemparSaatMelebihiBatas() {
        Pembayaran transaksi = new Transfer(
                "TRX-T5", Pembayaran.BATAS_MAKSIMAL_TRANSAKSI + 1, "BCA");

        TransaksiTidakValidException exception = assertThrows(
                TransaksiTidakValidException.class, transaksi::validasiTransaksi);

        assertTrue(exception.getMessage().contains("batas maksimal"));
    }

    @Test
    void majukanStatusMelemparSaatSudahSelesai() throws Exception {
        Pembayaran transaksi = new Transfer("TRX-T6", 50_000, "BCA");

        transaksi.majukanStatus();
        transaksi.majukanStatus();
        transaksi.majukanStatus();
        assertEquals(StatusPesanan.SELESAI, transaksi.getStatus());

        TransaksiTidakValidException exception = assertThrows(
                TransaksiTidakValidException.class, transaksi::majukanStatus);

        assertTrue(exception.getMessage().contains("SELESAI"));
    }

    @Test
    void simpanDanMuatRiwayatTransaksi() throws Exception {
        Path berkas = direktoriSementara.resolve("riwayat.ser");
        RiwayatTransaksi riwayat = new RiwayatTransaksi(berkas);
        List<Pembayaran> transaksi = List.of(
                new Transfer("TRX-T7", 150_000, "BCA"),
                new EWallet("TRX-T8", 75_000, "GoPay"),
                new COD("TRX-T9", 90_000, "Jl. Merdeka No. 10"));

        riwayat.simpan(transaksi);
        List<Pembayaran> hasil = riwayat.muat();

        assertEquals(3, hasil.size());
        assertInstanceOf(Transfer.class, hasil.get(0));
        assertInstanceOf(EWallet.class, hasil.get(1));
        assertInstanceOf(COD.class, hasil.get(2));
        assertEquals("TRX-T7", hasil.get(0).getNomor());
        assertEquals(154_000.0, hasil.get(0).hitungTotalBayar(), 0.001);
        assertEquals(StatusPesanan.BARU, hasil.get(0).getStatus());
    }

    @Test
    void muatMengembalikanListKosongSaatBerkasBelumAda() throws Exception {
        Path berkas = direktoriSementara.resolve("belum-ada.ser");
        RiwayatTransaksi riwayat = new RiwayatTransaksi(berkas);

        List<Pembayaran> hasil = riwayat.muat();

        assertTrue(hasil.isEmpty());
    }
}
