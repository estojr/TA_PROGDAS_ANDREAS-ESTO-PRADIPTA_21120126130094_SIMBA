package simba.model;

public class Masyarakat {
    private final String id;
    private String nama;
    private String nik;
    private String alamat;
    private String pekerjaan;
    private long penghasilan;
    private int jumlahTanggungan;

    public Masyarakat(String id, String nama, String nik, String alamat,
                      String pekerjaan, long penghasilan, int jumlahTanggungan) {
        this.id = id;
        this.nama = nama;
        this.nik = nik;
        this.alamat = alamat;
        this.pekerjaan = pekerjaan;
        this.penghasilan = penghasilan;
        this.jumlahTanggungan = jumlahTanggungan;
    }

    public String getId() { return id; }
    public String getNama() { return nama; }
    public String getNik() { return nik; }
    public String getAlamat() { return alamat; }
    public String getPekerjaan() { return pekerjaan; }
    public long getPenghasilan() { return penghasilan; }
    public int getJumlahTanggungan() { return jumlahTanggungan; }

    public void setNama(String nama) { this.nama = nama; }
    public void setNik(String nik) { this.nik = nik; }
    public void setAlamat(String alamat) { this.alamat = alamat; }
    public void setPekerjaan(String pekerjaan) { this.pekerjaan = pekerjaan; }
    public void setPenghasilan(long penghasilan) { this.penghasilan = penghasilan; }
    public void setJumlahTanggungan(int jumlahTanggungan) { this.jumlahTanggungan = jumlahTanggungan; }
}
