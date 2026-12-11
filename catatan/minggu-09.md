# Catatan Minggu 09: Exception Handling

## Yang saya kerjakan

Saya mengimplementasikan tiga exception domain dan dua validasi bisnis pada jadwal peminjaman. `PeminjamanBentrokException` dan `KuotaHabisException` diperbaiki konstruktornya agar pesannya informatif dan tidak lagi berisi TODO. `JadwalPeminjaman.ajukan()` diimplementasikan untuk memeriksa bentrok jadwal terlebih dahulu, lalu memeriksa kuota laptop peminjam, sebelum menambahkan peminjaman ke daftar. `Peminjaman.ubahStatus()` memvalidasi perpindahan status berdasarkan aturan bisnis dan melempar `StatusTidakSahException` untuk perpindahan yang tidak sah. Semua 9 tes Minggu 9 lulus.

## Keputusan desain

**Kuota laptop dihitung dari DISETUJUI dan DIPINJAM, bukan DIAJUKAN.**
Aturan bisnis menyatakan kuota berlaku untuk laptop yang "aktif" (status DISETUJUI atau DIPINJAM). Status DIAJUKAN belum pasti disetujui sehingga tidak dihitung dalam kuota. Status DITOLAK dan DIBATALKAN sudah tidak aktif sehingga juga tidak dihitung.

**DITOLAK dan DIBATALKAN tidak menempati jadwal, DIAJUKAN menempati jadwal.**
Method `bentrok()` yang sudah ada memeriksa seluruh isi `daftar` tanpa memfilter status. Ini sesuai dengan keputusan bahwa peminjaman berstatus DIAJUKAN masih menempati jadwal — sehingga pengajuan baru yang tumpang tindih dengan DIAJUKAN tetap dianggap bentrok. DITOLAK dan DIBATALKAN tidak masuk `daftar` via `ajukan()` karena perpindahan ke status tersebut terjadi setelah peminjaman sudah ada di jadwal, dan penghapusannya dari jadwal bukan urusan Minggu 9.

**Urutan pemeriksaan di `ajukan()`: bentrok dulu, baru kuota.**
Jika pengajuan bentrok secara waktu, tidak perlu memeriksa kuota — pengajuan itu memang tidak bisa diterima. Urutan ini lebih efisien dan pesannya lebih tepat sasaran.

**Konstruktor exception menerima parameter kontekstual.**
`PeminjamanBentrokException(String kodeAset)` dan `KuotaHabisException(String idPeminjam, int kuota)` menerima data konteks langsung di konstruktor, bukan via setter atau pesan bebas. Ini memastikan pesan selalu lengkap dan konsisten tanpa bergantung pada pemanggil untuk merangkai string.

## Kendala

Konstruktor exception lama menggunakan signature no-arg, sehingga seluruh pemakai perlu diperiksa sebelum mengubah signature-nya. Setelah diperiksa dengan `Select-String` di seluruh proyek, ternyata tidak ada pemakai lain di luar file exception itu sendiri dan file tes, sehingga perubahan signature aman dilakukan.

Satu hal yang perlu diperhatikan adalah method `bentrok()` di `JadwalPeminjaman` tidak memfilter status peminjaman yang sudah ada. Karena keputusan desain menyatakan DIAJUKAN tetap menempati jadwal, perilaku ini sudah sesuai dan tidak perlu diubah.

## Penggunaan AI

- Alat yang dipakai: Kiro
- Bagian yang dibantu:

* Membantu memahami instruksi tugas Exception Handling.

* Membantu memeriksa dan mengimplementasikan validasi status peminjaman, bentrok jadwal, serta kuota peminjaman laptop.

* Membantu mengevaluasi hasil pengujian dan menyusun dokumentasi.

- Prompt utama:

"Periksa implementasi Exception Handling pada proyek Aset-Pinjam sesuai ketentuan Minggu 9. Pastikan validasi perubahan status, bentrok jadwal peminjaman, dan kuota peminjaman laptop berjalan sesuai aturan. Periksa juga hasil pengujian dan bantu susun dokumentasi."

- Perubahan atau penolakan saran AI:

Saran AI digunakan sebagai referensi dan disesuaikan dengan struktur kode serta aturan bisnis pada proyek. Keputusan akhir mengenai implementasi dan aturan yang digunakan tetap diperiksa berdasarkan kebutuhan tugas. Tidak ada saran AI yang ditolak secara khusus.