package akademikpbo;

public class MataKuliah {
    private int id;
    private String kode;
    private String nama;
    private int sks;
    private int semester;
    private Double nilaiAngka;
    private String targetHuruf;

    public MataKuliah(int id, String kode, String nama, int sks, int semester, Double nilaiAngka, String targetHuruf) {
        this.id = id;
        this.kode = kode;
        this.nama = nama;
        setSks(sks);
        this.semester = Math.max(1, semester);
        setNilaiAngka(nilaiAngka);
        this.targetHuruf = (targetHuruf == null || targetHuruf.isBlank()) ? "A" : targetHuruf.trim();
    }

    public int getId() { return id; }
    public String getKode() { return kode; }
    public String getNama() { return nama; }
    public int getSks() { return sks; }
    public int getSemester() { return semester; }
    public Double getNilaiAngka() { return nilaiAngka; }
    public String getTargetHuruf() { return targetHuruf; }

    public void setSks(int sks) {
        if (sks < 1 || sks > 6) {
            throw new IllegalArgumentException("SKS harus antara 1 sampai 6");
        }
        this.sks = sks;
    }

    public void setNilaiAngka(Double nilaiAngka) {
        if (nilaiAngka != null && (nilaiAngka < 0.0 || nilaiAngka > 4.0)) {
            throw new IllegalArgumentException("Nilai angka harus antara 0.00 sampai 4.00");
        }
        this.nilaiAngka = nilaiAngka;
    }
}