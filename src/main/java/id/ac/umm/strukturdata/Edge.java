package id.ac.umm.strukturdata;

/**
 * Edge graph tak berarah antara dua vertex (caseId).
 * Di adjacency list, asal = pemilik list dan tujuan = tetangganya.
 */
public record Edge(String asal, String tujuan, double bobot) {
}