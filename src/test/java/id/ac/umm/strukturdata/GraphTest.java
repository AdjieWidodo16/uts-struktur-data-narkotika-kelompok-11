package id.ac.umm.strukturdata;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class GraphTest {

    private Graph graph;

    private static Putusan putusan(String caseId) {
        return new Putusan(caseId, null, null, null, null, "sabu",
                1.0, null, null, 0, 12, 0, null, null, null, null);
    }

    private static String tujuan(SinglyLinkedList<Edge> list) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            sb.append(list.get(i).tujuan()).append(' ');
        }
        return sb.toString().trim();
    }

    // Segitiga A-B-C (ada siklus) dan D terisolasi
    @BeforeEach
    void siapkan() {
        graph = new Graph();
        for (String id : new String[]{"C", "A", "D", "B"}) {
            assertTrue(graph.addVertex(putusan(id)));
        }
        assertTrue(graph.addEdge("A", "C", 0.3));
        assertTrue(graph.addEdge("B", "A", 0.1));
        assertTrue(graph.addEdge("C", "B", 0.2));
        graph.validateInvariant();
    }

    @Test
    void vertexUrutDanDuplikatDitolak() {
        assertFalse(graph.addVertex(putusan("A")));
        assertEquals(4, graph.size());
        SinglyLinkedList<String> v = graph.daftarVertex();
        assertEquals("A", v.get(0));
        assertEquals("D", v.get(3));
    }

    @Test
    void searchAdaDanTidakAda() {
        assertEquals("B", graph.search("B").getCaseId());
        assertNull(graph.search("Z"));
        assertThrows(IllegalArgumentException.class, () -> graph.search(null));
    }

    @Test
    void tetanggaUrutDanDuaArah() {
        assertEquals("B C", tujuan(graph.tetangga("A")));
        assertEquals("A C", tujuan(graph.tetangga("B")));
        assertEquals("", tujuan(graph.tetangga("D")));
        assertTrue(graph.hasEdge("A", "B"));
        assertTrue(graph.hasEdge("B", "A"));
        assertThrows(IllegalArgumentException.class, () -> graph.tetangga("Z"));
    }

    @Test
    void menolakSelfLoopGandaDanVertexTidakAda() {
        assertFalse(graph.addEdge("A", "A", 0.5));
        assertFalse(graph.addEdge("A", "B", 0.5));
        assertFalse(graph.addEdge("B", "A", 0.5));
        assertFalse(graph.addEdge("A", "Z", 0.5));
        assertEquals(3, graph.jumlahEdge());
        graph.validateInvariant();
    }

    @Test
    void menolakBobotTidakValid() {
        assertThrows(IllegalArgumentException.class, () -> graph.addEdge("A", "D", -0.1));
        assertThrows(IllegalArgumentException.class, () -> graph.addEdge("A", "D", Double.NaN));
        assertThrows(IllegalArgumentException.class,
                () -> graph.addEdge("A", "D", Double.POSITIVE_INFINITY));
        assertTrue(graph.addEdge("A", "D", 0.0)); // 0 sah: dua putusan identik
    }

    @Test
    void daftarEdgeSatuKaliDanUrut() {
        SinglyLinkedList<Edge> e = graph.daftarEdge();
        assertEquals(3, e.size());
        assertEquals(new Edge("A", "B", 0.1), e.get(0));
        assertEquals(new Edge("A", "C", 0.3), e.get(1));
        assertEquals(new Edge("B", "C", 0.2), e.get(2));
    }

    @Test
    void salinanTetanggaTidakMengubahGraph() {
        graph.tetangga("A").clear();
        assertEquals("B C", tujuan(graph.tetangga("A")));
        graph.validateInvariant();
    }

    @Test
    void removeEdge() {
        assertTrue(graph.removeEdge("B", "A"));
        assertFalse(graph.hasEdge("A", "B"));
        assertFalse(graph.removeEdge("A", "B"));
        assertFalse(graph.removeEdge("A", "Z"));
        assertEquals(2, graph.jumlahEdge());
        graph.validateInvariant();
    }

    @Test
    void removeVertexTanpaEdgeMenggantung() {
        assertTrue(graph.removeVertex("A"));
        assertFalse(graph.removeVertex("A"));
        assertNull(graph.search("A"));
        assertEquals("C", tujuan(graph.tetangga("B")));
        assertEquals("B", tujuan(graph.tetangga("C")));
        assertEquals(3, graph.size());
        assertEquals(1, graph.jumlahEdge());
        graph.validateInvariant();
    }

    @Test
    void removeVertexTerisolasi() {
        assertTrue(graph.removeVertex("D"));
        assertEquals(3, graph.jumlahEdge());
        graph.validateInvariant();
    }

    @Test
    void invariantMendeteksiEdgeSatuArah() {
        graph.listInternal("A").remove(0); // hapus A->B, B->A dibiarkan
        assertThrows(IllegalStateException.class, graph::validateInvariant);
    }

    @Test
    void invariantMendeteksiEdgeMenggantung() {
        graph.listInternal("D").addLast(new Edge("D", "Z", 0.1));
        assertThrows(IllegalStateException.class, graph::validateInvariant);
    }

    @Test
    void data50HapusLaluPulihkan() throws IOException {
        SinglyLinkedList<Putusan> data =
                new CsvImporter().importCsv(Path.of("data/putusan-50.csv"));
        Graph g = new Graph();
        for (int i = 0; i < data.size(); i++) {
            assertTrue(g.addVertex(data.get(i)));
        }
        // bobot sementara 1.0; rumus bobot dikerjakan di issue #54
        for (int i = 0; i < data.size(); i++) {
            for (int j = i + 1; j < data.size(); j++) {
                if (AturanEdge.bolehTerhubung(data.get(i), data.get(j))) {
                    assertTrue(g.addEdge(data.get(i).getCaseId(),
                            data.get(j).getCaseId(), 1.0));
                }
            }
        }
        g.validateInvariant();
        assertEquals(50, g.size());

        // 239 dicocokkan dengan skrip terpisah di luar kode Java
        assertEquals(239, g.jumlahEdge());

        int edgeAwal = g.jumlahEdge();
        Putusan p = g.search("P001");
        SinglyLinkedList<Edge> lama = g.tetangga("P001");
        assertTrue(g.removeVertex("P001"));
        g.validateInvariant();
        assertEquals(edgeAwal - lama.size(), g.jumlahEdge());

        assertTrue(g.addVertex(p));
        for (int i = 0; i < lama.size(); i++) {
            Edge e = lama.get(i);
            assertTrue(g.addEdge(e.asal(), e.tujuan(), e.bobot()));
        }
        g.validateInvariant();
        assertEquals(edgeAwal, g.jumlahEdge());
        for (String id : new String[]{"P018", "P020", "P042", "P044", "P045", "P050"}) {
            assertTrue(g.tetangga(id).isEmpty(), id + " harus terisolasi");
        }
    }
}