/**
 * Kontrak untuk objek yang dapat menerima diskon.
 */
public interface DapatDiskon {
    /**
     * Menghitung nominal potongan diskon.
     *
     * @param persenDiskon persen diskon antara 0 sampai 100
     * @return nominal potongan harga
     * @throws IllegalArgumentException jika persenDiskon di luar rentang 0 sampai 100
     */
    double hitungDiskon(double persenDiskon);

    /**
     * Menghitung harga akhir setelah diskon.
     *
     * @param persenDiskon persen diskon antara 0 sampai 100
     * @return harga setelah dipotong diskon
     * @throws IllegalArgumentException jika persenDiskon di luar rentang 0 sampai 100
     */
    double hitungHargaSetelahDiskon(double persenDiskon);

    /**
     * Memvalidasi nilai persen diskon.
     *
     * @param persenDiskon persen diskon yang akan divalidasi
     * @throws IllegalArgumentException jika persenDiskon di luar rentang 0 sampai 100
     */
    static void validasiPersenDiskon(double persenDiskon) {
        if (Double.isNaN(persenDiskon) || persenDiskon < 0 || persenDiskon > 100) {
            throw new IllegalArgumentException("Persen diskon harus di antara 0 dan 100");
        }
    }
}
