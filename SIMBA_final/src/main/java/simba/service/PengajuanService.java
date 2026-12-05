package simba.service;

import simba.model.Bantuan;
import simba.model.Pengajuan;
import simba.utils.CsvUtil;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PengajuanService {
    private static final String HEADER = "id,id_masyarakat,id_bantuan,tanggal,keterangan,status";
    private final Path lokasiFile = Path.of("data", "pengajuan.csv");

    private final MasyarakatService masyarakatService;
    private final BantuanService bantuanService;
    private final RiwayatService riwayatService = RiwayatService.getInstance();

    public PengajuanService() {
        this.masyarakatService = new MasyarakatService();
        this.bantuanService = new BantuanService();
        CsvUtil.ensureFile(lokasiFile, HEADER);
    }

    public List<Pengajuan> getSemua() {
        List<Pengajuan> daftar = new ArrayList<>();
        List<String> barisData = CsvUtil.readLines(lokasiFile);

        for (int i = 1; i < barisData.size(); i++) {
            String baris = barisData.get(i);
            if (baris.isBlank()) continue;

            List<String> kolom = CsvUtil.parse(baris);
            if (kolom.size() < 6) continue;

            daftar.add(new Pengajuan(
                    kolom.get(0),
                    kolom.get(1),
                    kolom.get(2),
                    kolom.get(3),
                    kolom.get(4),
                    kolom.get(5)
            ));
        }
        return daftar;
    }

    public void tambah(Pengajuan pengajuan) {
        validasi(pengajuan);

        List<Pengajuan> daftar = getSemua();
        for (Pengajuan data : daftar) {
            boolean masyarakatSama = data.getIdMasyarakat().equals(pengajuan.getIdMasyarakat());
            boolean bantuanSama = data.getIdBantuan().equals(pengajuan.getIdBantuan());
            boolean masihAktif = !"Ditolak".equalsIgnoreCase(data.getStatus())
                    && !"Dibatalkan".equalsIgnoreCase(data.getStatus());

            if (masyarakatSama && bantuanSama && masihAktif) {
                throw new IllegalArgumentException(
                        "Masyarakat tersebut sudah memiliki pengajuan aktif untuk jenis bantuan yang sama."
                );
            }
        }

        String idBaru = UUID.randomUUID().toString();
        Pengajuan pengajuanBaru = new Pengajuan(
                idBaru,
                pengajuan.getIdMasyarakat(),
                pengajuan.getIdBantuan(),
                pengajuan.getTanggal().trim(),
                pengajuan.getKeterangan() == null ? "" : pengajuan.getKeterangan().trim(),
                "Menunggu"
        );

        daftar.add(pengajuanBaru);
        simpanSemua(daftar);

        riwayatService.catat(
                "Tambah Pengajuan",
                "Membuat pengajuan baru dengan ID: " + idBaru
                        + ", ID Masyarakat: " + pengajuanBaru.getIdMasyarakat()
                        + ", ID Bantuan: " + pengajuanBaru.getIdBantuan()
                        + ", Status: Menunggu"
        );
    }

    public void ubahStatus(String id, String statusBaru) {
        String[] statusValid = {"Menunggu", "Diproses", "Diterima", "Ditolak", "Dibatalkan"};
        String statusTerpilih = null;

        for (String status : statusValid) {
            if (status.equalsIgnoreCase(statusBaru)) {
                statusTerpilih = status;
                break;
            }
        }

        if (statusTerpilih == null) {
            throw new IllegalArgumentException("Status pengajuan tidak valid.");
        }

        List<Pengajuan> daftar = getSemua();
        Pengajuan target = null;
        String statusLama = "";

        for (Pengajuan pengajuan : daftar) {
            if (pengajuan.getId().equals(id)) {
                target = pengajuan;
                statusLama = pengajuan.getStatus();
                break;
            }
        }

        if (target == null) {
            throw new IllegalArgumentException("Pengajuan tidak ditemukan.");
        }

        target.setStatus(statusTerpilih);
        simpanSemua(daftar);

        riwayatService.catat(
                "Ubah Status Pengajuan",
                "ID Pengajuan: " + id
                        + ", Status sebelumnya: " + statusLama
                        + ", Status baru: " + statusTerpilih
        );
    }

    private void validasi(Pengajuan pengajuan) {
        if (pengajuan == null) {
            throw new IllegalArgumentException("Data pengajuan tidak boleh kosong.");
        }
        if (pengajuan.getIdMasyarakat() == null || pengajuan.getIdMasyarakat().isBlank()) {
            throw new IllegalArgumentException("Masyarakat harus dipilih.");
        }
        if (pengajuan.getIdBantuan() == null || pengajuan.getIdBantuan().isBlank()) {
            throw new IllegalArgumentException("Jenis bantuan harus dipilih.");
        }
        if (pengajuan.getTanggal() == null || pengajuan.getTanggal().isBlank()) {
            throw new IllegalArgumentException("Tanggal harus diisi.");
        }
        try {
            LocalDate.parse(pengajuan.getTanggal().trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Format tanggal harus YYYY-MM-DD.");
        }

        boolean masyarakatAda = masyarakatService.getSemua().stream()
                .anyMatch(m -> m.getId().equals(pengajuan.getIdMasyarakat()));
        if (!masyarakatAda) {
            throw new IllegalArgumentException("Data masyarakat yang dipilih tidak ditemukan.");
        }

        Bantuan bantuanDipilih = bantuanService.getSemua().stream()
                .filter(b -> b.getId().equals(pengajuan.getIdBantuan()))
                .findFirst()
                .orElse(null);

        if (bantuanDipilih == null) {
            throw new IllegalArgumentException("Jenis bantuan yang dipilih tidak ditemukan.");
        }
        if (!bantuanDipilih.isAktif()) {
            throw new IllegalArgumentException("Jenis bantuan tersebut sedang tidak aktif.");
        }
    }

    private void simpanSemua(List<Pengajuan> daftar) {
        List<String> baris = new ArrayList<>();
        baris.add(HEADER);

        for (Pengajuan p : daftar) {
            baris.add(String.join(",",
                    CsvUtil.encode(p.getId()),
                    CsvUtil.encode(p.getIdMasyarakat()),
                    CsvUtil.encode(p.getIdBantuan()),
                    CsvUtil.encode(p.getTanggal()),
                    CsvUtil.encode(p.getKeterangan()),
                    CsvUtil.encode(p.getStatus())
            ));
        }

        CsvUtil.writeLines(lokasiFile, baris);
    }

    public MasyarakatService getMasyarakatService() {
        return masyarakatService;
    }

    public BantuanService getBantuanService() {
        return bantuanService;
    }
}