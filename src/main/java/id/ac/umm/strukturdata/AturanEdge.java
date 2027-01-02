package id.ac.umm.strukturdata;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Aturan edge (ADR-005): jenis narkotika beririsan DAN pasal+ayat sama.
 * Putusan dengan vonis atau berat 0 (tidak ditemukan) tidak mendapat edge.
 * Pasal yang dibandingkan adalah pasal+ayat pertama dalam teks pasalTerbukti.
 */
public final class AturanEdge {

    private static final Pattern PASAL_AYAT = Pattern.compile(
            "pasal\\s+(\\d+)\\s+ayat\\s*\\((\\d+)\\)", Pattern.CASE_INSENSITIVE);

    private AturanEdge() {
    }

    /** @return true jika kedua putusan (berbeda) memenuhi aturan edge. */
    public static boolean bolehTerhubung(Putusan a, Putusan b) {
        if (a == null || b == null) {
            throw new IllegalArgumentException("putusan wajib diisi");
        }
        if (a.getCaseId().equals(b.getCaseId()) || !dataLengkap(a) || !dataLengkap(b)) {
            return false;
        }
        String pasal = pasalPokok(a.getPasalTerbukti());
        return pasal != null
                && pasal.equals(pasalPokok(b.getPasalTerbukti()))
                && jenisBeririsan(a.getJenisNarkotika(), b.getJenisNarkotika());
    }

    /** "Pasal 114 ayat (2) jo Pasal 132 ayat (1) ..." menjadi "114(2)"; null jika tidak ada. */
    static String pasalPokok(String teks) {
        if (teks == null) {
            return null;
        }
        Matcher m = PASAL_AYAT.matcher(teks);
        return m.find() ? m.group(1) + "(" + m.group(2) + ")" : null;
    }

    /** Jenis dipisah ';'. Spasi dan huruf besar/kecil diabaikan. */
    static boolean jenisBeririsan(String a, String b) {
        if (a == null || b == null) {
            return false;
        }
        for (String x : a.split(";")) {
            for (String y : b.split(";")) {
                if (!x.isBlank() && x.trim().equalsIgnoreCase(y.trim())) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean dataLengkap(Putusan p) {
        return p.getVonisBulan() > 0 && p.getBeratBarangBuktiGram() > 0;
    }
}