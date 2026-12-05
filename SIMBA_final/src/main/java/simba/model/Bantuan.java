package simba.model;

public class Bantuan {

    private final String id;
    private String nama;
    private String deskripsi;
    private String bentuk;
    private long nominal;
    private String periode;
    private int kuota;
    private boolean aktif;

    public Bantuan(String id, String nama, String deskripsi,
                   String bentuk, long nominal, String periode,
                   int kuota, boolean aktif) {

        this.id = id;
        this.nama = nama;
        this.deskripsi = deskripsi;
        this.bentuk = bentuk;
        this.nominal = nominal;
        this.periode = periode;
        this.kuota = kuota;
        this.aktif = aktif;
    }

    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public String getBentuk() {
        return bentuk;
    }

    public long getNominal() {
        return nominal;
    }

    public String getPeriode() {
        return periode;
    }

    public int getKuota() {
        return kuota;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public void setBentuk(String bentuk) {
        this.bentuk = bentuk;
    }

    public void setNominal(long nominal) {
        this.nominal = nominal;
    }

    public void setPeriode(String periode) {
        this.periode = periode;
    }

    public void setKuota(int kuota) {
        this.kuota = kuota;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }
}