package simba.model;

public class Penyaluran {

    private String id;
    private String idPengajuan;
    private String tanggalRencana;
    private String tanggalRealisasi;
    private long nominal;
    private String metode;
    private String status;
    private String keterangan;

    public Penyaluran(
            String id,
            String idPengajuan,
            String tanggalRencana,
            String tanggalRealisasi,
            long nominal,
            String metode,
            String status,
            String keterangan
    ) {
        this.id = id;
        this.idPengajuan = idPengajuan;
        this.tanggalRencana = tanggalRencana;
        this.tanggalRealisasi = tanggalRealisasi;
        this.nominal = nominal;
        this.metode = metode;
        this.status = status;
        this.keterangan = keterangan;
    }

    public String getId() {
        return id;
    }

    public String getIdPengajuan() {
        return idPengajuan;
    }

    public String getTanggalRencana() {
        return tanggalRencana;
    }

    public String getTanggalRealisasi() {
        return tanggalRealisasi;
    }

    public long getNominal() {
        return nominal;
    }

    public String getMetode() {
        return metode;
    }

    public String getStatus() {
        return status;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setTanggalRealisasi(String tanggalRealisasi) {
        this.tanggalRealisasi = tanggalRealisasi;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }
}