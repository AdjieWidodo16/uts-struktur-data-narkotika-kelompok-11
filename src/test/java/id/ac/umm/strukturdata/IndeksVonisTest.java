package id.ac.umm.strukturdata;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class IndeksVonisTest {

    private SinglyLinkedList<Putusan> data;
    private IndeksVonis indeks;

    @BeforeEach
    void muat() throws IOException {
        data = new CsvImporter().importCsv(Path.of("data/putusan-50.csv"));
        indeks = new IndeksVonis();
        for (int i = 0; i < data.size(); i++) {
            assertTrue(indeks.add(data.get(i)));
        }
        indeks.validateInvariant();
    }

    @Test
    void memuat50DanMenolakCaseIdDuplikat() {
        assertFalse(indeks.add(data.get(0)));
        assertEquals(50, indeks.size());
    }

    @Test
    void rentangSamaDenganPencarianLinier() {
        int harapan = 0;
        for (int i = 0; i < data.size(); i++) {
            int v = data.get(i).getVonisBulan();
            if (v >= 60 && v <= 84) {
                harapan++;
            }
        }
        SinglyLinkedList<Putusan> hasil = indeks.cariRentangVonis(60, 84);
        assertEquals(harapan, hasil.size());
        for (int i = 1; i < hasil.size(); i++) {
            assertTrue(hasil.get(i - 1).getVonisBulan() <= hasil.get(i).getVonisBulan());
        }
        assertThrows(IllegalArgumentException.class, () -> indeks.cariRentangVonis(0, 10));
    }

    @Test
    void hapusLaluPulihkan() {
        Putusan p = indeks.search("P001");
        assertTrue(indeks.remove("P001"));
        indeks.validateInvariant();
        assertNull(indeks.search("P001"));
        assertFalse(indeks.remove("P001"));
        assertTrue(indeks.add(p));
        indeks.validateInvariant();
        assertEquals(50, indeks.size());
    }
}