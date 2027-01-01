package id.ac.umm.strukturdata;

import java.util.Comparator;
import java.util.function.Consumer;
import java.util.function.ToIntFunction;

/**
 * AVL Tree generik. Urutan dan kesamaan key ditentukan comparator.
 * Invariant: urutan BST, tinggi tiap node benar, selisih tinggi anak maksimal 1,
 * dan jumlah node sama dengan size. Tinggi pohon kosong = 0, satu node = 1.
 */
public class AvlTree<T> {

    private static final class Simpul<T> {
        private T data;
        private Simpul<T> kiri;
        private Simpul<T> kanan;
        private int tinggi = 1;

        private Simpul(T data) {
            this.data = data;
        }
    }

    private final Comparator<? super T> comparator;
    private Simpul<T> root;
    private int size;

    // statistik kumulatif sampai resetStatistik()
    private long perbandingan;
    private int rotasiLL;
    private int rotasiRR;
    private int rotasiLR;
    private int rotasiRL;
    private int rotasiTunggal;

    private boolean berubah; // penanda hasil insert/delete terakhir

    public AvlTree(Comparator<? super T> comparator) {
        if (comparator == null) {
            throw new IllegalArgumentException("comparator wajib diisi");
        }
        this.comparator = comparator;
    }

    // ---------- insert ----------

    /** @return false jika key sudah ada (pohon tidak berubah). O(log n). */
    public boolean insert(T data) {
        wajibIsi(data);
        berubah = false;
        root = insert(root, data);
        if (berubah) {
            size++;
        }
        return berubah;
    }

    private Simpul<T> insert(Simpul<T> node, T data) {
        if (node == null) {
            berubah = true;
            return new Simpul<>(data);
        }
        int c = banding(data, node.data);
        if (c < 0) {
            node.kiri = insert(node.kiri, data);
        } else if (c > 0) {
            node.kanan = insert(node.kanan, data);
        } else {
            return node; // duplikat ditolak
        }
        return seimbangkan(node);
    }

    // ---------- delete ----------

    /** @return false jika key tidak ada. O(log n). */
    public boolean delete(T kunci) {
        wajibIsi(kunci);
        berubah = false;
        root = delete(root, kunci);
        if (berubah) {
            size--;
        }
        return berubah;
    }

    private Simpul<T> delete(Simpul<T> node, T kunci) {
        if (node == null) {
            return null;
        }
        int c = banding(kunci, node.data);
        if (c < 0) {
            node.kiri = delete(node.kiri, kunci);
        } else if (c > 0) {
            node.kanan = delete(node.kanan, kunci);
        } else {
            berubah = true;
            // leaf atau satu anak: anak (bisa null) naik menggantikan
            if (node.kiri == null) {
                return node.kanan;
            }
            if (node.kanan == null) {
                return node.kiri;
            }
            // dua anak: ganti dengan penerus inorder, lalu hapus penerus itu
            Simpul<T> penerus = node.kanan;
            while (penerus.kiri != null) {
                penerus = penerus.kiri;
            }
            node.data = penerus.data;
            node.kanan = delete(node.kanan, penerus.data);
        }
        return seimbangkan(node);
    }

    // ---------- rotasi ----------

    private Simpul<T> seimbangkan(Simpul<T> node) {
        perbaruiTinggi(node);
        int selisih = selisih(node);
        if (selisih > 1) {
            if (selisih(node.kiri) >= 0) {
                rotasiLL++;
            } else {
                rotasiLR++;
                node.kiri = putarKiri(node.kiri);
            }
            return putarKanan(node);
        }
        if (selisih < -1) {
            if (selisih(node.kanan) <= 0) {
                rotasiRR++;
            } else {
                rotasiRL++;
                node.kanan = putarKanan(node.kanan);
            }
            return putarKiri(node);
        }
        return node;
    }

    private Simpul<T> putarKanan(Simpul<T> y) {
        Simpul<T> x = y.kiri;
        y.kiri = x.kanan;
        x.kanan = y;
        perbaruiTinggi(y); // y dulu karena sekarang berada di bawah x
        perbaruiTinggi(x);
        rotasiTunggal++;
        return x;
    }

    private Simpul<T> putarKiri(Simpul<T> x) {
        Simpul<T> y = x.kanan;
        x.kanan = y.kiri;
        y.kiri = x;
        perbaruiTinggi(x);
        perbaruiTinggi(y);
        rotasiTunggal++;
        return y;
    }

    private static int tinggi(Simpul<?> node) {
        return node == null ? 0 : node.tinggi;
    }

    private static int selisih(Simpul<?> node) {
        return tinggi(node.kiri) - tinggi(node.kanan);
    }

    private static void perbaruiTinggi(Simpul<?> node) {
        node.tinggi = 1 + Math.max(tinggi(node.kiri), tinggi(node.kanan));
    }

    // ---------- search dan traversal ----------

    /** @return data tersimpan yang key-nya sama, atau null jika tidak ada. O(log n). */
    public T search(T kunci) {
        wajibIsi(kunci);
        Simpul<T> node = root;
        while (node != null) {
            int c = banding(kunci, node.data);
            if (c == 0) {
                return node.data;
            }
            node = c < 0 ? node.kiri : node.kanan;
        }
        return null;
    }

    /**
     * Mengunjungi data dalam rentang secara urut. posisi(data) bernilai negatif jika
     * data di bawah rentang, positif jika di atas, 0 jika di dalam; harus searah
     * dengan comparator. O(log n + k).
     */
    public void rentang(ToIntFunction<? super T> posisi, Consumer<? super T> aksi) {
        rentang(root, posisi, aksi);
    }

    private void rentang(Simpul<T> node, ToIntFunction<? super T> posisi,
                         Consumer<? super T> aksi) {
        if (node == null) {
            return;
        }
        perbandingan++;
        int p = posisi.applyAsInt(node.data);
        if (p >= 0) {
            rentang(node.kiri, posisi, aksi); // di kiri masih mungkin ada yang masuk
        }
        if (p == 0) {
            aksi.accept(node.data);
        }
        if (p <= 0) {
            rentang(node.kanan, posisi, aksi);
        }
    }

    public void inorder(Consumer<? super T> aksi) {
        telusuri(root, aksi, false);
    }

    public void preorder(Consumer<? super T> aksi) {
        telusuri(root, aksi, true);
    }

    private void telusuri(Simpul<T> node, Consumer<? super T> aksi, boolean pre) {
        if (node == null) {
            return;
        }
        if (pre) {
            aksi.accept(node.data);
        }
        telusuri(node.kiri, aksi, pre);
        if (!pre) {
            aksi.accept(node.data);
        }
        telusuri(node.kanan, aksi, pre);
    }

    // ---------- informasi dan invariant ----------

    public int size() { return size; }
    public boolean isEmpty() { return size == 0; }
    public int tinggi() { return tinggi(root); }
    public long getPerbandingan() { return perbandingan; }
    public int getRotasiLL() { return rotasiLL; }
    public int getRotasiRR() { return rotasiRR; }
    public int getRotasiLR() { return rotasiLR; }
    public int getRotasiRL() { return rotasiRL; }
    /** Jumlah rotasi tunggal; LR dan RL masing-masing dihitung dua. */
    public int getRotasiTunggal() { return rotasiTunggal; }

    public void resetStatistik() {
        perbandingan = 0;
        rotasiLL = rotasiRR = rotasiLR = rotasiRL = rotasiTunggal = 0;
    }

    /** @throws IllegalStateException jika ada invariant yang dilanggar. O(n). */
    public void validateInvariant() {
        int jumlah = periksa(root, null, null);
        if (jumlah != size) {
            throw new IllegalStateException("jumlah node " + jumlah + " != size " + size);
        }
    }

    private int periksa(Simpul<T> node, T batasBawah, T batasAtas) {
        if (node == null) {
            return 0;
        }
        if ((batasBawah != null && comparator.compare(node.data, batasBawah) <= 0)
                || (batasAtas != null && comparator.compare(node.data, batasAtas) >= 0)) {
            throw new IllegalStateException("urutan BST dilanggar pada " + node.data);
        }
        int jumlah = 1 + periksa(node.kiri, batasBawah, node.data)
                + periksa(node.kanan, node.data, batasAtas);
        if (node.tinggi != 1 + Math.max(tinggi(node.kiri), tinggi(node.kanan))) {
            throw new IllegalStateException("tinggi salah pada " + node.data);
        }
        if (Math.abs(selisih(node)) > 1) {
            throw new IllegalStateException("tidak seimbang pada " + node.data);
        }
        return jumlah;
    }

    /** Cek keberadaan objek yang sama persis tanpa mengubah statistik. */
    boolean memuat(T data) {
        Simpul<T> node = root;
        while (node != null) {
            int c = comparator.compare(data, node.data);
            if (c == 0) {
                return node.data == data;
            }
            node = c < 0 ? node.kiri : node.kanan;
        }
        return false;
    }

    private int banding(T a, T b) {
        perbandingan++;
        return comparator.compare(a, b);
    }

    private static void wajibIsi(Object data) {
        if (data == null) {
            throw new IllegalArgumentException("data tidak boleh null");
        }
    }
}