# ADR-006: Pemilihan Key Tree

Status: Diterima
Tanggal: 2027-01-01

## Konteks
Kebutuhan utama adalah mencari perkara dalam rentang vonis (ADR-005). Vonis tidak
unik: pada dataset, 12 putusan bervonis 72 bulan. Tiga putusan bervonis 0, yang
berarti nilainya tidak ditemukan (ADR-003).

## Keputusan
- Key tree: (vonisBulan, caseId). Vonis dibandingkan dulu, lalu caseId sebagai
  pembeda.
- Indeks kedua: AVL berkey caseId, untuk menolak caseId duplikat (walaupun
  vonisnya berbeda) dan mencari berdasarkan caseId dalam O(log n).
- Kedua indeks dikelola class IndeksVonis dan merujuk objek Putusan yang sama.
- Pencarian rentang dimulai dari 1, sehingga vonis 0 tidak ikut hasil.
- BST memakai key yang sama agar bisa dibandingkan dengan AVL.

## Alasan
- Key menjadi unik sehingga tiap putusan menempati satu node.
- Urutan inorder mengikuti vonis, sehingga pencarian rentang bisa memangkas
  subtree. Biayanya O(log n + k).

## Konsekuensi
- Insert dan delete harus memperbarui dua pohon, dan memori bertambah.
- Mengubah vonis harus lewat hapus lalu tambah kembali.
- validateInvariant juga memeriksa kedua indeks tetap sinkron.

## Alternatif yang dipertimbangkan
- Key vonisBulan saja: vonis kembar akan dianggap duplikat.
- Satu node per vonis berisi daftar (bucket): pohon lebih pendek, tetapi perlu
  mengelola list di tiap node saat menghapus.
- Key caseId saja: unik, tetapi rentang vonis harus menelusuri semua node, O(n).
- Cek duplikat dengan menelusuri pohon vonis: hemat memori, tetapi O(n).