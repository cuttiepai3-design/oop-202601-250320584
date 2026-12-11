package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.laptop;
import static id.ac.upb.asetpinjam.TestSupport.peminjam;
import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static id.ac.upb.asetpinjam.TestSupport.ruang;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.DendaProgresif;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.exception.StatusTidakSahException;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import org.junit.jupiter.api.Test;

/**
 * Tes buatan sendiri untuk Minggu 10.
 * Mencakup: AsetFactory, LayananDenda (Strategy), bisaDipinjam, kuota, status, dan bentrok.
 */
class PolaMinggu10Test {

    // -------------------------------------------------------------------------
    // 1. Factory menolak kapasitas ruang nol
    // -------------------------------------------------------------------------

    /**
     * Ruang dengan kapasitas 0 tidak valid. Factory harus melempar IllegalArgumentException
     * karena konstruktor Ruang mensyaratkan kapasitas > 0.
     */
    @Test
    void factoryMenolakKapasitasRuangNol() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-X", "Ruang X", "0"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // -------------------------------------------------------------------------
    // 2. Factory menolak tingkat risiko alat lab yang tidak valid
    // -------------------------------------------------------------------------

    /**
     * String "EKSTREM" tidak ada di enum TingkatRisiko (hanya RENDAH, SEDANG, TINGGI).
     * Factory harus melempar IllegalArgumentException, bukan NullPointerException.
     */
    @Test
    void factoryMenolakTingkatRisikoTidakValid() {
        assertThatThrownBy(() ->
                AsetFactory.buat(JenisAset.ALAT_LAB, "T-X", "Alat X", "Lab Kimia", "EKSTREM"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // -------------------------------------------------------------------------
    // 3. LayananDenda mendelegasikan ke strategi lambda
    // -------------------------------------------------------------------------

    /**
     * Strategi lambda yang selalu mengembalikan 999 harus dipakai apa adanya oleh LayananDenda,
     * tanpa modifikasi. Ini membuktikan delegasi penuh ke strategi yang disuntikkan.
     */
    @Test
    void layananDendaMendelegasikanKeStrategiLambda() {
        Aset aset = new Ruang("R-1", "Aula", 10);
        LayananDenda layanan = new LayananDenda((a, h) -> 999L);
        assertThat(layanan.hitung(aset, 7)).isEqualTo(999L);
    }

    // -------------------------------------------------------------------------
    // 4. LayananDenda dengan DendaFlat untuk keterlambatan nol hari
    // -------------------------------------------------------------------------

    /**
     * Tidak terlambat berarti denda nol, berlaku untuk semua jenis aset dan semua strategi.
     * DendaFlat mendelegasikan ke aset.hitungDenda(0) yang mengembalikan 0.
     */
    @Test
    void layananDendaFlatNolHariMenghasilkanNol() {
        Aset aset = new Ruang("R-2", "Ruang B", 20);
        LayananDenda layanan = new LayananDenda(new DendaFlat());
        assertThat(layanan.hitung(aset, 0)).isZero();
    }

    // -------------------------------------------------------------------------
    // 5. DendaProgresif menghasilkan nilai sesuai rumus proyek
    // -------------------------------------------------------------------------

    /**
     * Rumus di asumsi.md: hasil = dendaFlat + (dendaFlat * hari / 30).
     * Untuk Ruang 10 hari: dendaFlat = 10 * dendaPerHari, hasil = dendaFlat + dendaFlat*10/30.
     * Tes membaca dendaPerHari dari Varian.aktif() agar tetap benar di semua varian.
     */
    @Test
    void dendaProgresifSesuaiRumusUntuk10Hari() {
        int dendaPerHari = Varian.aktif().dendaPerHari;
        Aset aset = new Ruang("R-3", "Ruang C", 30);
        int hari = 10;
        long dendaFlat = (long) hari * dendaPerHari;        // multiplier ruang = 1
        long ekspektasi = dendaFlat + (dendaFlat * hari / 30);

        LayananDenda layanan = new LayananDenda(new DendaProgresif());
        assertThat(layanan.hitung(aset, hari)).isEqualTo(ekspektasi);
    }

    // -------------------------------------------------------------------------
    // 6. Aset dengan kondisi RUSAK_BERAT tidak bisa dipinjam
    // -------------------------------------------------------------------------

    /**
     * Aturan bisnis nomor 2: kondisi RUSAK_BERAT menghalangi peminjaman meskipun status TERSEDIA.
     * Kondisi RUSAK_RINGAN tidak menghalangi.
     */
    @Test
    void asetRusakBeratTidakBisaDipinjam() {
        Aset aset = new Ruang("R-4", "Ruang D", 15);
        aset.setKondisi(Kondisi.RUSAK_BERAT);
        assertThat(aset.bisaDipinjam()).isFalse();

        aset.setKondisi(Kondisi.RUSAK_RINGAN);
        assertThat(aset.bisaDipinjam()).isTrue();
    }

    // -------------------------------------------------------------------------
    // 7. Peminjaman DIAJUKAN tidak dihitung dalam kuota laptop
    // -------------------------------------------------------------------------

    /**
     * Keputusan Minggu 9: status DIAJUKAN tidak masuk kuota. Hanya DISETUJUI dan DIPINJAM
     * yang dihitung. Jika semua laptop di jadwal masih DIAJUKAN, pengajuan baru harus berhasil
     * meskipun jumlahnya sudah sama dengan kuota.
     */
    @Test
    void diajukanTidakDihitungDalamKuotaLaptop() {
        int kuota = Varian.aktif().kuotaLaptop;
        JadwalPeminjaman jadwal = new JadwalPeminjaman(kuota);
        Peminjam ani = peminjam("P-ANI");

        // Tambah laptop sebanyak kuota dengan status DIAJUKAN (default)
        for (int i = 1; i <= kuota; i++) {
            jadwal.tambah(pinjam("d" + i, ani, laptop("L-D" + i), 8, 9));
        }

        // Pengajuan laptop baru harus lolos karena DIAJUKAN tidak dihitung
        Peminjaman baru = pinjam("dbaru", ani, laptop("L-DBARU"), 10, 11);
        assertThat(jadwal.semuaUrutMulai()).hasSize(kuota); // sebelum ajukan
        jadwal.ajukan(baru);
        assertThat(jadwal.semuaUrutMulai()).hasSize(kuota + 1);
    }

    // -------------------------------------------------------------------------
    // 8. Status peminjaman tidak berubah ketika perpindahan status gagal
    // -------------------------------------------------------------------------

    /**
     * Atomisitas ubahStatus(): jika perpindahan tidak sah, status harus tetap sama
     * seperti sebelum pemanggilan. DIAJUKAN -> DIPINJAM adalah perpindahan yang tidak sah.
     */
    @Test
    void statusTidakBerubahKetikaPerpindahanGagal() {
        Peminjaman p = pinjam("atom", peminjam("P-Z"), ruang("R-Z"), 8, 9);
        assertThat(p.getStatus()).isEqualTo(StatusPeminjaman.DIAJUKAN);

        assertThatThrownBy(() -> p.ubahStatus(StatusPeminjaman.DIPINJAM))
                .isInstanceOf(StatusTidakSahException.class);

        // Status harus tetap DIAJUKAN setelah exception
        assertThat(p.getStatus()).isEqualTo(StatusPeminjaman.DIAJUKAN);
    }

    // -------------------------------------------------------------------------
    // 9. Bentrok tidak terjadi pada aset berbeda
    // -------------------------------------------------------------------------

    /**
     * Aturan bisnis nomor 4: hanya aset yang sama yang bisa bentrok.
     * Ruang R-A dan Laptop L-B dengan waktu identik tidak boleh dianggap bentrok.
     */
    @Test
    void bentrokTidakTerjadiPadaAsetBerbeda() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        Peminjam p1 = peminjam("P-1");
        Peminjam p2 = peminjam("P-2");

        jadwal.tambah(pinjam("x1", p1, ruang("R-A"), 9, 11));

        Peminjaman laptopSamaPeriode = pinjam("x2", p2, laptop("L-B"), 9, 11);
        assertThat(jadwal.bentrok(laptopSamaPeriode)).isFalse();
    }
}
