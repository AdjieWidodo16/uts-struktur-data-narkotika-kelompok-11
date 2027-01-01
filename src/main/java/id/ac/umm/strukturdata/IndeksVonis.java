package id.ac.umm.strukturdata;

import java.util.Comparator;

/**
 * Dua AVL yang dijaga konsisten:
 * - perCaseId : key caseId, untuk menolak duplikat dan mencari dalam O(log n)
 * - perVonis  : key (vonisBulan, caseId), untuk pencarian rentang vonis
 * Vonis 0 berarti "tidak ditemukan" (ADR-003), jadi rentang minimal dimulai dari 1.
 */
public class IndeksVonis {

    private final AvlTree<Putusan> perCaseId =
            new AvlTree<>(Comparator.comparing(Putusan::getCaseId));
    private final AvlTree<Putusan> perVonis =
            new AvlTree<>(Comparator.comparingInt(Putusan::getVonisBulan)
                    .thenComparing(Putusan::getCaseId));

    /** @return false jika caseId sudah ada, walaupun vonisnya berbeda. */
    public boolean add(Putusan p) {
        if (p == null || p.getCaseId() == null) {
            throw new IllegalArgumentException("putusan dan caseId wajib diisi");
        }
        if (!perCaseId.insert(p)) {
            return false;
        }
        perVonis.insert(p);
        return true;
    }

    /** @return false jika caseId tidak ada. */
    public boolean remove(String caseId) {
        Putusan p = search(caseId);
        if (p == null) {
            return false;
        }
        perCaseId.delete(p);
        perVonis.delete(p);
        return true;
    }

    /** @return putusan dengan caseId tersebut, atau null. */
    public Putusan search(String caseId) {
        if (caseId == null) {
            throw new IllegalArgumentException("caseId wajib diisi");
        }
        // objek pembanding: hanya caseId yang dipakai comparator perCaseId
        return perCaseId.search(new Putusan(caseId, null, null, null, null, null,
                0, null, null, 0, 0, 0, null, null, null, null));
    }

    /** Putusan dengan min <= vonisBulan <= max, urut (vonisBulan, caseId). */
    public SinglyLinkedList<Putusan> cariRentangVonis(int min, int max) {
        if (min < 1 || max < min) {
            throw new IllegalArgumentException("rentang tidak valid: " + min + ".." + max);
        }
        SinglyLinkedList<Putusan> hasil = new SinglyLinkedList<>();
        perVonis.rentang(p -> p.getVonisBulan() < min ? -1
                : p.getVonisBulan() > max ? 1 : 0, hasil::addLast);
        return hasil;
    }

    public int size() { return perCaseId.size(); }

    /** Pohon vonis, untuk laporan tinggi, rotasi, dan perbandingan. */
    AvlTree<Putusan> pohonVonis() { return perVonis; }

    public void validateInvariant() {
        perCaseId.validateInvariant();
        perVonis.validateInvariant();
        if (perCaseId.size() != perVonis.size()) {
            throw new IllegalStateException("size kedua indeks berbeda");
        }
        perCaseId.inorder(p -> {
            if (!perVonis.memuat(p)) {
                throw new IllegalStateException("indeks tidak sinkron: " + p.getCaseId());
            }
        });
    }
}