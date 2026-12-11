# Catatan Minggu 10: Design Pattern dan Testing

## Yang saya kerjakan
Saya mengimplementasikan pola Factory melalui kelas `AsetFactory` untuk membuat objek Ruang, Laptop, dan AlatLab berdasarkan jenis serta atributnya. Saya juga mengimplementasikan pola Strategy pada `LayananDenda` dengan menyuntikkan `AturanDenda` melalui konstruktor. Selain itu, saya membuat sembilan tes mandiri untuk memeriksa perilaku Factory, Strategy, aturan peminjaman, dan perhitungan denda.

## Keputusan desain
Pembuatan objek aset dipusatkan pada `AsetFactory` agar proses pembuatan dan validasi atribut tidak tersebar. Untuk perhitungan denda, `LayananDenda` menerima strategi melalui konstruktor sehingga aturan denda dapat diganti tanpa mengubah kelas layanan. Keputusan ini dicatat pada `docs/asumsi.md`.

## Kendala
1. Memastikan jumlah dan urutan atribut sesuai dengan jenis aset.
2. Memastikan nilai tingkat risiko yang tidak dikenal menghasilkan `IllegalArgumentException`.
3. Memastikan tes progresif tidak bergantung pada angka tetap dari satu varian mahasiswa. Solusinya adalah menggunakan `Varian.aktif()` dalam perhitungan ekspektasi tes.

## Penggunaan AI
- Alat yang dipakai: ChatGPT 
- Bagian yang dibantu AI: Implementasi Factory, Strategy, dan pembuatan tes.
- Prompt utama: Membantu implementasi `AsetFactory`, `LayananDenda`, dan minimal delapan tes mandiri.
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Menyesuaikan kode dan tes dengan struktur serta aturan proyek.
- Satu hal yang saya pahami lebih baik sekarang: Perbedaan pola Factory dan Strategy.