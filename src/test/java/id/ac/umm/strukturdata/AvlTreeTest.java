package id.ac.umm.strukturdata;

import org.junit.jupiter.api.Test;

import java.util.Comparator;

import static org.junit.jupiter.api.Assertions.*;

class AvlTreeTest {

    private static AvlTree<Integer> pohon(int... data) {
        AvlTree<Integer> t = new AvlTree<>(Comparator.<Integer>naturalOrder());
        for (int x : data) {
            t.insert(x);
            t.validateInvariant();
        }
        return t;
    }

    private static String preorder(AvlTree<Integer> t) {
        StringBuilder sb = new StringBuilder();
        t.preorder(x -> sb.append(x).append(' '));
        return sb.toString().trim();
    }

    @Test
    void rotasiLL() {
        AvlTree<Integer> t = pohon(30, 20, 10);
        assertEquals("20 10 30", preorder(t));
        assertEquals(1, t.getRotasiLL());
        assertEquals(1, t.getRotasiTunggal());
    }

    @Test
    void rotasiRR() {
        AvlTree<Integer> t = pohon(10, 20, 30);
        assertEquals("20 10 30", preorder(t));
        assertEquals(1, t.getRotasiRR());
    }

    @Test
    void rotasiLR() {
        AvlTree<Integer> t = pohon(30, 10, 20);
        assertEquals("20 10 30", preorder(t));
        assertEquals(1, t.getRotasiLR());
        assertEquals(2, t.getRotasiTunggal());
    }

    @Test
    void rotasiRL() {
        AvlTree<Integer> t = pohon(10, 30, 20);
        assertEquals("20 10 30", preorder(t));
        assertEquals(1, t.getRotasiRL());
    }

    @Test
    void deleteMemicuRotasi() {
        AvlTree<Integer> t = pohon(20, 10, 30, 40);
        assertTrue(t.delete(10));
        t.validateInvariant();
        assertEquals("30 20 40", preorder(t));
        assertEquals(1, t.getRotasiRR());
    }

    @Test
    void deleteDuaAnakPadaRoot() {
        AvlTree<Integer> t = pohon(20, 10, 30, 25, 40);
        assertTrue(t.delete(20));
        t.validateInvariant();
        assertEquals("25 10 30 40", preorder(t));
    }

    @Test
    void duplikatDanKeyTidakAda() {
        AvlTree<Integer> t = pohon(1, 2, 3);
        assertFalse(t.insert(2));
        assertFalse(t.delete(9));
        assertNull(t.search(9));
        assertEquals(3, t.size());
        assertThrows(IllegalArgumentException.class, () -> t.insert(null));
    }

    @Test
    void inputTerurutTetapSeimbang() {
        AvlTree<Integer> t = pohon();
        for (int i = 1; i <= 50; i++) {
            t.insert(i);
            t.validateInvariant();
        }
        assertEquals(6, t.tinggi());
        for (int i = 1; i <= 50; i += 2) {
            assertTrue(t.delete(i));
            t.validateInvariant();
        }
        assertEquals(25, t.size());
    }
}