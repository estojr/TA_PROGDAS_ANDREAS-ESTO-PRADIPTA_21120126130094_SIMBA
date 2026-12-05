package simba.model;

public class Pengajuan {

    private String id;
    private String idMasyarakat;
    private String idBantuan;
    private String tanggal;
    private String keterangan;
    private String status;

    public Pengajuan(String id, String idMasyarakat, String idBantuan,
                     String tanggal, String keterangan, String status) {
        this.id = id;
        this.idMasyarakat = idMasyarakat;
        this.idBantuan = idBantuan;
        this.tanggal = tanggal;
        this.keterangan = keterangan;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public String getIdMasyarakat() {
        return idMasyarakat;
    }

    public String getIdBantuan() {
        return idBantuan;
    }

    public String getTanggal() {
        return tanggal;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}