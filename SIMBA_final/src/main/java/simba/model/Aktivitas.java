package simba.model;

public class Aktivitas {

    private String id;
    private String waktu;
    private String pengguna;
    private String aksi;
    private String detail;

    public Aktivitas(
            String id,
            String waktu,
            String pengguna,
            String aksi,
            String detail
    ) {
        this.id = id;
        this.waktu = waktu;
        this.pengguna = pengguna;
        this.aksi = aksi;
        this.detail = detail;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getWaktu() {
        return waktu;
    }

    public String getPengguna() {
        return pengguna;
    }

    public String getAksi() {
        return aksi;
    }

    public String getDetail() {
        return detail;
    }
}
