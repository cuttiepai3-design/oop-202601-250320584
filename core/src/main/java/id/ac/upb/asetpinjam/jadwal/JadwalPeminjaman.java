package id.ac.upb.asetpinjam.jadwal;

import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Jadwal peminjaman di memori.
 *
 * <p>Minggu 7: bentrok, semuaUrutMulai, perAset, hapus. Minggu 9: ajukan.
 */
public class JadwalPeminjaman {

    private final List<Peminjaman> daftar = new ArrayList<>();
    private final int kuotaLaptop;

    public JadwalPeminjaman(int kuotaLaptop) {
        this.kuotaLaptop = kuotaLaptop;
    }

    protected int kuotaLaptop() {
        return kuotaLaptop;
    }

    protected List<Peminjaman> daftarMutable() {
        return daftar;
    }

    /** Menambah peminjaman tanpa pemeriksaan. */
    public void tambah(Peminjaman p) {
        daftar.add(p);
    }

    /** Memeriksa bentrok pada aset yang sama. */
    public boolean bentrok(Peminjaman baru) {
        for (Peminjaman lama : daftar) {

            boolean asetSama = lama.getAset().getKode()
                    .equals(baru.getAset().getKode());

            boolean waktuBentrok =
                    lama.getMulai().isBefore(baru.getSelesai())
                    && baru.getMulai().isBefore(lama.getSelesai());

            if (asetSama && waktuBentrok) {
                return true;
            }
        }

        return false;
    }

    /** Mengurutkan peminjaman berdasarkan waktu mulai. */
    public List<Peminjaman> semuaUrutMulai() {
        List<Peminjaman> hasil = new ArrayList<>(daftar);

        hasil.sort(Comparator.comparing(Peminjaman::getMulai));

        return hasil;
    }

    /** Mengelompokkan peminjaman berdasarkan kode aset. */
    public Map<String, List<Peminjaman>> perAset() {
        Map<String, List<Peminjaman>> hasil = new LinkedHashMap<>();

        for (Peminjaman p : daftar) {
            String kode = p.getAset().getKode();

            hasil.computeIfAbsent(kode, k -> new ArrayList<>()).add(p);
        }

        return hasil;
    }

    /** Menghapus peminjaman berdasarkan ID. */
    public boolean hapus(String id) {
        return daftar.removeIf(p -> p.getId().equals(id));
    }

    /**
     * Memeriksa bentrok dan kuota laptop sebelum menambahkan peminjaman ke jadwal.
     *
     * <p>Urutan pemeriksaan:
     * <ol>
     *   <li>Jika ada peminjaman lain pada aset yang sama dengan waktu yang tumpang tindih,
     *       lempar {@link PeminjamanBentrokException}.</li>
     *   <li>Jika aset adalah laptop dan peminjam sudah mencapai kuota (jumlah laptop dengan
     *       status DISETUJUI atau DIPINJAM milik peminjam yang sama ≥ kuotaLaptop),
     *       lempar {@link KuotaHabisException}.</li>
     * </ol>
     * Jadwal tidak bertambah jika terjadi exception.
     */
    public void ajukan(Peminjaman baru) {
        if (bentrok(baru)) {
            throw new PeminjamanBentrokException(baru.getAset().getKode());
        }

        if (baru.getAset().getJenis() == JenisAset.LAPTOP) {
            String idPeminjam = baru.getPeminjam().id();
            long laptopAktif = daftar.stream()
                    .filter(p -> p.getAset().getJenis() == JenisAset.LAPTOP)
                    .filter(p -> p.getPeminjam().id().equals(idPeminjam))
                    .filter(p -> p.getStatus() == StatusPeminjaman.DISETUJUI
                              || p.getStatus() == StatusPeminjaman.DIPINJAM)
                    .count();
            if (laptopAktif >= kuotaLaptop) {
                throw new KuotaHabisException(idPeminjam, kuotaLaptop);
            }
        }

        daftar.add(baru);
    }
}