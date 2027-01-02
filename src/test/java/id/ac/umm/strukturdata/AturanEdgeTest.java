package id.ac.umm.strukturdata;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AturanEdgeTest {

    private static final String PASAL = "Pasal 114 ayat (1) UU 35/2009";

    private static Putusan p(String id, String jenis, String pasal, int vonis, double berat) {
        return new Putusan(id, null, null, null, null, jenis, berat,
                null, pasal, 0, vonis, 0, null, null, null, null);
    }

    @Test
    void terhubungJikaJenisBeririsanDanPasalSama() {
        Putusan a = p("A", "sabu;ekstasi", PASAL, 60, 1);
        Putusan b = p("B", "ganja; Ekstasi", PASAL + " (dakwaan primair)", 72, 2);
        assertTrue(AturanEdge.bolehTerhubung(a, b));
        assertTrue(AturanEdge.bolehTerhubung(b, a));
    }

    @Test
    void bagianJoDiabaikan() {
        Putusan a = p("A", "sabu", PASAL + " jo Pasal 132 ayat (1)", 60, 1);
        Putusan b = p("B", "sabu", PASAL, 60, 1);
        assertTrue(AturanEdge.bolehTerhubung(a, b));
    }

    @Test
    void ditolakJikaJenisPasalAtauAyatBeda() {
        Putusan a = p("A", "sabu", PASAL, 60, 1);
        assertFalse(AturanEdge.bolehTerhubung(a, p("B", "ganja", PASAL, 60, 1)));
        assertFalse(AturanEdge.bolehTerhubung(a,
                p("B", "sabu", "Pasal 114 ayat (2) UU 35/2009", 60, 1)));
        assertFalse(AturanEdge.bolehTerhubung(a,
                p("B", "sabu", "Pasal 112 ayat (1) UU 35/2009", 60, 1)));
    }

    @Test
    void ditolakJikaDataKosongAtauDiriSendiri() {
        Putusan a = p("A", "sabu", PASAL, 60, 1);
        assertFalse(AturanEdge.bolehTerhubung(a, a));
        assertFalse(AturanEdge.bolehTerhubung(a, p("B", "sabu", PASAL, 0, 1)));
        assertFalse(AturanEdge.bolehTerhubung(a, p("B", "sabu", PASAL, 60, 0)));
        assertFalse(AturanEdge.bolehTerhubung(a, p("B", null, PASAL, 60, 1)));
        assertFalse(AturanEdge.bolehTerhubung(a, p("B", "sabu", null, 60, 1)));
    }

    @Test
    void pasalPokokDiambilYangPertama() {
        assertEquals("114(2)", AturanEdge.pasalPokok(
                "Pasal 114 ayat (2) Jo Pasal 132 ayat (1) UU 35/2009"));
        assertEquals("112(2)", AturanEdge.pasalPokok(
                "Pasal 112 ayat (2) UU 35/2009; Pasal 111 ayat (1) UU 35/2009"));
        assertEquals("609(1)", AturanEdge.pasalPokok("Pasal 609 ayat (1) huruf a UU 1/2023"));
        assertNull(AturanEdge.pasalPokok("tidak tercantum"));
    }
}