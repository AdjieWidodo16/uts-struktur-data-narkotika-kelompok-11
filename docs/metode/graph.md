# Dokumentasi method Graph (#52)

V = jumlah vertex, E = jumlah edge, d = jumlah tetangga.
Implementasi: [Graph.java](../../src/main/java/id/ac/umm/strukturdata/Graph.java).
Test: [GraphTest.java](../../src/test/java/id/ac/umm/strukturdata/GraphTest.java).

| Method | Input -> output | Langkah | Waktu | Ruang tambahan | Test |
|---|---|---|---|---|---|
| addVertex | Putusan -> boolean | insert ke AVL berkey caseId; duplikat = false | O(log V) | O(log V) rekursi | vertexUrutDanDuplikatDitolak |
| removeVertex | caseId -> boolean | hapus edge di tiap tetangga, lalu hapus vertex | O(d(log V + d)) | O(log V) | removeVertexTanpaEdgeMenggantung |
| addEdge | a, b, bobot -> boolean | tolak self-loop/ganda, sisip urut di dua list | O(log V + d) | O(1) | menolakSelfLoopGandaDanVertexTidakAda |
| removeEdge | a, b -> boolean | hapus dari dua list | O(log V + d) | O(1) | removeEdge |
| search | caseId -> Putusan/null | cari di AVL; langkah = getPerbandingan() | O(log V) | O(1) | searchAdaDanTidakAda |
| tetangga | caseId -> salinan list | salin adjacency list | O(log V + d) | O(d) | tetanggaUrutDanDuaArah |
| daftarEdge | - -> list | inorder vertex, ambil edge dengan asal < tujuan | O(V + E) | O(E) | daftarEdgeSatuKaliDanUrut |
| size | - -> int | ukuran AVL | O(1) | O(1) | vertexUrutDanDuplikatDitolak |
| validateInvariant | - -> void/exception | cek AVL, urutan, dua arah, edge menggantung, total derajat | O(V + E(log V + d)) | O(log V) | invariantMendeteksi* |

Traversal (BFS dan DFS) dikerjakan di #53.