package id.ac.umm.strukturdata;

import java.util.Comparator;

/**
 * Graph tak berarah berbobot dengan adjacency list buatan sendiri.
 * Vertex adalah putusan (key caseId), disimpan dalam AvlTree.
 * Tiap vertex punya SinglyLinkedList edge yang urut caseId tetangga.
 *
 * Invariant: tiap edge tercatat dua arah dengan bobot sama, tanpa self-loop,
 * edge ganda, atau edge menggantung.
 *
 * Aturan kapan dua putusan layak dihubungkan ada di AturanEdge.
 * V = jumlah vertex, E = jumlah edge, d = jumlah tetangga sebuah vertex.
 */
public class Graph {

    private static final class Vertex {
        private final String caseId;
        private final Putusan putusan;
        private final SinglyLinkedList<Edge> tetangga = new SinglyLinkedList<>();

        private Vertex(String caseId, Putusan putusan) {
            this.caseId = caseId;
            this.putusan = putusan;
        }
    }

    private final AvlTree<Vertex> vertices =
            new AvlTree<>(Comparator.comparing((Vertex v) -> v.caseId));
    private int jumlahEdge;

    // ---------- vertex ----------

    /** @return false jika caseId sudah ada. O(log V). */
    public boolean addVertex(Putusan p) {
        if (p == null || p.getCaseId() == null) {
            throw new IllegalArgumentException("putusan dan caseId wajib diisi");
        }
        return vertices.insert(new Vertex(p.getCaseId(), p));
    }

    /**
     * Menghapus vertex beserta semua edge yang menempel.
     * @return false jika caseId tidak ada. O(d * (log V + d)).
     */
    public boolean removeVertex(String caseId) {
        Vertex v = cari(caseId);
        if (v == null) {
            return false;
        }
        // hapus dulu catatan edge di sisi tetangga, supaya tidak menggantung
        for (Node<Edge> n = v.tetangga.getHead(); n != null; n = n.next) {
            hapusDariList(cari(n.data.tujuan()), caseId);
            jumlahEdge--;
        }
        vertices.delete(v);
        return true;
    }

    /** @return putusan pada vertex tersebut, atau null jika tidak ada. O(log V). */
    public Putusan search(String caseId) {
        Vertex v = cari(caseId);
        return v == null ? null : v.putusan;
    }

    // ---------- edge ----------

    /**
     * @return false jika self-loop, salah satu vertex tidak ada, atau edge sudah ada.
     * @throws IllegalArgumentException jika caseId null atau bobot tidak valid.
     * O(log V + d).
     */
    public boolean addEdge(String a, String b, double bobot) {
        if (!bobotValid(bobot)) {
            throw new IllegalArgumentException("bobot tidak valid: " + bobot);
        }
        Vertex va = cari(a);
        Vertex vb = cari(b);
        if (va == null || vb == null || a.equals(b) || cariEdge(va, b) != null) {
            return false;
        }
        sisipUrut(va, new Edge(a, b, bobot));
        sisipUrut(vb, new Edge(b, a, bobot));
        jumlahEdge++;
        return true;
    }

    /** @return false jika edge tidak ada. O(log V + d). */
    public boolean removeEdge(String a, String b) {
        Vertex va = cari(a);
        Vertex vb = cari(b);
        if (va == null || vb == null || !hapusDariList(va, b)) {
            return false;
        }
        hapusDariList(vb, a);
        jumlahEdge--;
        return true;
    }

    /** O(log V + d). */
    public boolean hasEdge(String a, String b) {
        Vertex va = cari(a);
        if (b == null) {
            throw new IllegalArgumentException("caseId wajib diisi");
        }
        return va != null && cariEdge(va, b) != null;
    }

    // ---------- pembacaan (dipakai BFS, DFS, Kruskal) ----------

    /** Semua caseId, urut naik. O(V). */
    public SinglyLinkedList<String> daftarVertex() {
        SinglyLinkedList<String> hasil = new SinglyLinkedList<>();
        vertices.inorder(v -> hasil.addLast(v.caseId));
        return hasil;
    }

    /**
     * Salinan daftar tetangga, urut caseId tujuan. O(log V + d).
     * @throws IllegalArgumentException jika vertex tidak ada.
     */
    public SinglyLinkedList<Edge> tetangga(String caseId) {
        Vertex v = cari(caseId);
        if (v == null) {
            throw new IllegalArgumentException("vertex tidak ada: " + caseId);
        }
        SinglyLinkedList<Edge> salinan = new SinglyLinkedList<>();
        for (Node<Edge> n = v.tetangga.getHead(); n != null; n = n.next) {
            salinan.addLast(n.data);
        }
        return salinan;
    }

    /** Tiap edge satu kali (asal &lt; tujuan), urut (asal, tujuan). O(V + E). */
    public SinglyLinkedList<Edge> daftarEdge() {
        SinglyLinkedList<Edge> hasil = new SinglyLinkedList<>();
        vertices.inorder(v -> {
            for (Node<Edge> n = v.tetangga.getHead(); n != null; n = n.next) {
                if (v.caseId.compareTo(n.data.tujuan()) < 0) {
                    hasil.addLast(n.data);
                }
            }
        });
        return hasil;
    }

    // ---------- informasi dan invariant ----------

    /** Jumlah vertex. */
    public int size() { return vertices.size(); }

    public int jumlahEdge() { return jumlahEdge; }

    /** Perbandingan key pada indeks vertex sejak reset terakhir. */
    public long getPerbandingan() { return vertices.getPerbandingan(); }

    public void resetStatistik() { vertices.resetStatistik(); }

    /**
     * @throws IllegalStateException jika ada invariant yang dilanggar.
     * O(E * (log V + d) + V).
     */
    public void validateInvariant() {
        vertices.validateInvariant();
        int[] totalDerajat = {0}; // array supaya bisa diubah dari dalam lambda
        vertices.inorder(v -> {
            v.tetangga.validateInvariant();
            String sebelumnya = null;
            for (Node<Edge> n = v.tetangga.getHead(); n != null; n = n.next) {
                Edge e = n.data;
                if (!e.asal().equals(v.caseId)) {
                    gagal("asal edge salah pada " + v.caseId);
                }
                if (e.tujuan().equals(v.caseId)) {
                    gagal("self-loop pada " + v.caseId);
                }
                if (sebelumnya != null && sebelumnya.compareTo(e.tujuan()) >= 0) {
                    gagal("tetangga tidak urut atau ganda pada " + v.caseId);
                }
                if (!bobotValid(e.bobot())) {
                    gagal("bobot tidak valid pada " + v.caseId);
                }
                Vertex lawan = cari(e.tujuan());
                if (lawan == null) {
                    gagal("edge menggantung: " + v.caseId + " - " + e.tujuan());
                }
                Edge balik = cariEdge(lawan, v.caseId);
                if (balik == null || Double.compare(balik.bobot(), e.bobot()) != 0) {
                    gagal("edge tidak dua arah: " + v.caseId + " - " + e.tujuan());
                }
                sebelumnya = e.tujuan();
                totalDerajat[0]++;
            }
        });
        if (totalDerajat[0] != 2 * jumlahEdge) {
            gagal("total derajat " + totalDerajat[0] + " != 2 x " + jumlahEdge);
        }
    }

    /** List asli (bukan salinan), hanya untuk test yang sengaja merusak invariant. */
    SinglyLinkedList<Edge> listInternal(String caseId) {
        return cari(caseId).tetangga;
    }

    // ---------- bantuan ----------

    private Vertex cari(String caseId) {
        if (caseId == null) {
            throw new IllegalArgumentException("caseId wajib diisi");
        }
        // objek pembanding: comparator hanya memakai caseId
        return vertices.search(new Vertex(caseId, null));
    }

    private static Edge cariEdge(Vertex v, String tujuan) {
        for (Node<Edge> n = v.tetangga.getHead(); n != null; n = n.next) {
            if (n.data.tujuan().equals(tujuan)) {
                return n.data;
            }
        }
        return null;
    }

    private static void sisipUrut(Vertex v, Edge e) {
        int posisi = 0;
        Node<Edge> n = v.tetangga.getHead();
        while (n != null && n.data.tujuan().compareTo(e.tujuan()) < 0) {
            n = n.next;
            posisi++;
        }
        v.tetangga.insert(posisi, e);
    }

    private static boolean hapusDariList(Vertex v, String tujuan) {
        int posisi = 0;
        for (Node<Edge> n = v.tetangga.getHead(); n != null; n = n.next) {
            if (n.data.tujuan().equals(tujuan)) {
                v.tetangga.remove(posisi);
                return true;
            }
            posisi++;
        }
        return false;
    }

    private static boolean bobotValid(double bobot) {
        return Double.isFinite(bobot) && bobot >= 0;
    }

    private static void gagal(String pesan) {
        throw new IllegalStateException(pesan);
    }
}