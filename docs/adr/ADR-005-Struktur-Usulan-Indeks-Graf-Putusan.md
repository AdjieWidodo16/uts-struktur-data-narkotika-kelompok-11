# ADR-005: Struktur Usulan "Indeks-Graf Putusan"

Status: Diterima
Tanggal: 2027-01-01

## Konteks
Pengguna aplikasi adalah staf pengadilan negeri yang perlu:
- mencari perkara dalam rentang vonis tertentu;
- mencari perkara yang mirip dengan suatu putusan sebagai pembanding.

Struktur UTS (Singly Linked List, ADR-001) mencari dalam O(n) dan tidak bisa
merepresentasikan hubungan antarperkara. Struktur inti harus dibuat sendiri
tanpa koleksi java.util maupun library graph.

## Keputusan
Memakai gabungan tree dan graph yang merujuk objek Putusan yang sama.

- Tree: AVL dengan key (vonisBulan, caseId) untuk pencarian dan rentang vonis.
  Indeks kedua (AVL berkey caseId) dijaga sinkron untuk menolak duplikat.
  Binary Tree umum dan BST dibuat sebagai pembanding.
- Graph: tak berarah, adjacency list. Vertex adalah putusan. Edge ada jika jenis
  narkotika beririsan DAN pasal beserta ayatnya sama.
- Bobot edge: 0,5 x selisih vonis ternormalisasi + 0,5 x selisih log berat
  ternormalisasi (min-max dari 50 data awal). Makin kecil makin mirip.
- Putusan dengan vonis atau berat 0 (tidak ditemukan) tetap menjadi vertex,
  tetapi tanpa edge.
- MST: Kruskal dengan union-find; hasilnya bisa berupa forest.

Rincian key, aturan edge dan bobot, serta algoritma MST dibahas di ADR-006,
ADR-007, dan ADR-008.

## Alasan
- AVL menjaga tinggi O(log n), termasuk saat data masuk dalam keadaan terurut.
- Rentang vonis memakai urutan key, sehingga biayanya O(log n + k).
- Graph menyatakan kemiripan antarperkara yang tidak bisa dinyatakan oleh tree.
- Adjacency list menyimpan hanya edge yang ada.

## Invariant
- caseId unik dan jumlah record sama di semua struktur.
- Urutan key benar dan selisih tinggi anak pada AVL maksimal 1.
- Edge dua arah, tanpa self-loop, edge ganda, atau edge menggantung.
- MST/forest tanpa siklus dengan n-k edge untuk k komponen.

## Alur operasi
- insert: cek caseId -> tree -> vertex -> edge -> MST
- delete: cari -> edge -> vertex -> tree -> MST
- search: caseId atau rentang lewat tree, kemiripan lewat graph

## Konsekuensi
- Memori bertambah karena ada beberapa struktur.
- Setiap perubahan data harus memperbarui semua struktur; ini perlu diuji.
- MST dihitung ulang setelah data berubah.
- Edge hanya berarti kemiripan atribut, bukan hubungan hukum yang terverifikasi.

## Alternatif yang dipertimbangkan
- Tetap memakai linked list: sederhana, tetapi pencarian O(n) dan tanpa relasi.
- BST saja: bisa condong menjadi O(n) pada input terurut.
- Hash table buatan sendiri: cepat untuk caseId, tetapi tidak mendukung rentang.
- Adjacency matrix: cek edge O(1), tetapi selalu memakai ruang O(n^2).