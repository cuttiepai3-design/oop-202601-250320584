# Asumsi dan Keputusan Desain

Isi bagian ini sendiri. Satu entri per keputusan. Dinilai dari kejelasan alasan dan konsistensi dengan kode dan tes Anda,
bukan dari jawaban "benar".

Format tiap entri:

```
## A-NN: judul singkat
- Pertanyaan: ...
- Keputusan: ...
- Alasan: ...
- Dampak ke kode: ... (kelas/metode)
- Tes yang membuktikan: ... (nama tes di folder mahasiswa/)
```

## Aturan ambigu dari docs/aturan-bisnis.md

Salin setiap pertanyaan ambigu (nomor 1 sampai 7) ke sini dan jawab. Contoh:

## A-01: batas waktu bentrok
- Pertanyaan: 09:00-11:00 dan 11:00-13:00 pada aset yang sama bentrok atau tidak?
- Keputusan: (isi)
- Alasan: (isi)
- Dampak ke kode: (isi)
- Tes yang membuktikan: (isi)

## Asumsi lain

Tambahkan di sini keputusan lain yang Anda ambil: rumus denda progresif, perubahan skema database, format error API, dan seterusnya.


## Rumus denda progresif

- Pertanyaan: Bagaimana menentukan denda yang semakin besar jika keterlambatan bertambah?
- Keputusan: Menggunakan rumus denda flat ditambah kenaikan sebesar denda flat dikali jumlah hari keterlambatan dibagi 30.
- Alasan: Agar denda progresif lebih besar daripada denda flat dan meningkat seiring bertambahnya hari keterlambatan.
- Dampak ke kode: Kelas DendaProgresif, metode hitung().
- Tes yang membuktikan: Minggu05AbstraksiTest.


### Minggu 7: Batas Waktu Bentrok

Peminjaman yang selesai tepat pada waktu mulai peminjaman berikutnya dianggap tidak bentrok. Alasannya, kedua peminjaman tidak memiliki waktu yang saling tumpang tindih.
