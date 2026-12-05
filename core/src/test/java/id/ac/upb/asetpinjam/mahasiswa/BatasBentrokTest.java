
package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static org.assertj.core.api.Assertions.assertThat;

import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Ruang;
import org.junit.jupiter.api.Test;

class BatasBentrokTest {

    @Test
    void selesaiSamaDenganMulai() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(2);
        Peminjam peminjam = new Peminjam("P1", "Andi");
        Ruang ruang = new Ruang("R-1", "Ruang A", 30);

        jadwal.tambah(pinjam("1", peminjam, ruang, 9, 11));

        var baru = pinjam("2", peminjam, ruang, 11, 13);

        assertThat(jadwal.bentrok(baru)).isFalse();
    }
}
