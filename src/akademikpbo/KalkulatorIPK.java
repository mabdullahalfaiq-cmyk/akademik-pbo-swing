package akademikpbo;

import java.util.List;

public class KalkulatorIPK {

    public static class RingkasanIPK {
        public final double ipk;
        public final int totalSks;
        public final int jumlahMataKuliahTernilai;

        public RingkasanIPK(double ipk, int totalSks, int jumlahMataKuliahTernilai) {
            this.ipk = ipk;
            this.totalSks = totalSks;
            this.jumlahMataKuliahTernilai = jumlahMataKuliahTernilai;
        }
    }

    public RingkasanIPK hitungIPK(List<MataKuliah> daftarMK) {
        double totalBobot = 0.0;
        int totalSks = 0;
        int jumlahTernilai = 0;

        for (MataKuliah mk : daftarMK) {
            if (mk.getNilaiAngka() != null) {
                totalBobot += mk.getNilaiAngka() * mk.getSks();
                totalSks += mk.getSks();
                jumlahTernilai++;
            }
        }

        double ipk = (totalSks == 0) ? 0.0 : (totalBobot / totalSks);
        return new RingkasanIPK(ipk, totalSks, jumlahTernilai);
    }

    public double hitungRataRataDibutuhkan(double ipkSaatIni, int sksSaatIni,
                                           double targetIPK, int sksSemesterIni) {
        if (sksSemesterIni <= 0) {
            throw new IllegalArgumentException("SKS semester ini harus lebih dari 0");
        }
        double totalSksAkhir = sksSaatIni + sksSemesterIni;
        double bobotDibutuhkan = (targetIPK * totalSksAkhir) - (ipkSaatIni * sksSaatIni);
        return bobotDibutuhkan / sksSemesterIni;
    }

    public String konversiHuruf(double nilai) {
        if (nilai >= 3.75) return "A";
        if (nilai >= 3.50) return "A-";
        if (nilai >= 3.25) return "B+";
        if (nilai >= 3.00) return "B";
        if (nilai >= 2.75) return "B-";
        if (nilai >= 2.50) return "C+";
        if (nilai >= 2.00) return "C";
        if (nilai >= 1.00) return "D";
        return "E";
    }
}