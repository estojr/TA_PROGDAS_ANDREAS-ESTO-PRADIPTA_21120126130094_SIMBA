package simba.model;

public class HasilSeleksi {

    private String idPengajuan;
    private String namaMasyarakat;
    private String namaBantuan;
    private long penghasilan;
    private int jumlahTanggungan;
    private int skor;
    private String rekomendasi;
    private String keterangan;
    private String tanggalSeleksi;

    public HasilSeleksi(
            String idPengajuan,
            String namaMasyarakat,
            String namaBantuan,
            long penghasilan,
            int jumlahTanggungan,
            int skor,
            String rekomendasi,
            String keterangan,
            String tanggalSeleksi
    ) {
        this.idPengajuan = idPengajuan;
        this.namaMasyarakat = namaMasyarakat;
        this.namaBantuan = namaBantuan;
        this.penghasilan = penghasilan;
        this.jumlahTanggungan = jumlahTanggungan;
        this.skor = skor;
        this.rekomendasi = rekomendasi;
        this.keterangan = keterangan;
        this.tanggalSeleksi = tanggalSeleksi;
    }

    public String getIdPengajuan() {
        return idPengajuan;
    }

    public String getNamaMasyarakat() {
        return namaMasyarakat;
    }

    public String getNamaBantuan() {
        return namaBantuan;
    }

    public long getPenghasilan() {
        return penghasilan;
    }

    public int getJumlahTanggungan() {
        return jumlahTanggungan;
    }

    public int getSkor() {
        return skor;
    }

    public String getRekomendasi() {
        return rekomendasi;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public String getTanggalSeleksi() {
        return tanggalSeleksi;
    }
}