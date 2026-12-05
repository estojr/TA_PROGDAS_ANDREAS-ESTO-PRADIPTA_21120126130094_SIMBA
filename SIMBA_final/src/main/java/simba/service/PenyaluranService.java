package simba.service;

import simba.model.Bantuan;
import simba.model.Pengajuan;
import simba.model.Penyaluran;
import simba.utils.CsvUtil;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PenyaluranService {
    private static final String HEADER =
            "id,id_pengajuan,tanggal_rencana,tanggal_realisasi,nominal,metode,status,keterangan";

    private final Path lokasiFile = Path.of("data", "penyaluran.csv");
    private final PengajuanService pengajuanService;
    private final BantuanService bantuanService;
    private final RiwayatService riwayatService = RiwayatService.getInstance();

    public PenyaluranService() {
        this.pengajuanService = new PengajuanService();
        this.bantuanService = new BantuanService();
        CsvUtil.ensureFile(lokasiFile, HEADER);
    }

    public List<Penyaluran> getSemua() {
        List<Penyaluran> daftar = new ArrayList<>();
        List<String> baris = CsvUtil.readLines(lokasiFile);

        for (int i = 1; i < baris.size(); i++) {
            if (baris.get(i).isBlank()) continue;
            List<String> kolom = CsvUtil.parse(baris.get(i));
            if (kolom.size() < 8) continue;

            try {
                daftar.add(new Penyaluran(
                        kolom.get(0),
                        kolom.get(1),
                        kolom.get(2),
                        kolom.get(3),
                        Long.parseLong(kolom.get(4).trim()),
                        kolom.get(5),
                        kolom.get(6),
                        kolom.get(7)
                ));
            } catch (NumberFormatException e) {
                throw new IllegalStateException("Format nominal tidak valid pada data penyaluran baris " + (i + 1), e);
            }
        }
        return daftar;
    }

    public List<Pengajuan> getPengajuanDiterima() {
        List<Pengajuan> hasil = new ArrayList<>();
        List<Penyaluran> penyaluranTersimpan = getSemua();

        for (Pengajuan pengajuan : pengajuanService.getSemua()) {
            if (!"Diterima".equalsIgnoreCase(pengajuan.getStatus())) {
                continue;
            }
            boolean sudahAda = penyaluranTersimpan.stream()
                    .anyMatch(p -> p.getIdPengajuan().equals(pengajuan.getId()));
            if (!sudahAda) {
                hasil.add(pengajuan);
            }
        }
        return hasil;
    }

    public long getNominalBantuan(String idPengajuan) {
        Pengajuan pengajuan = pengajuanService.getSemua().stream()
                .filter(p -> p.getId().equals(idPengajuan))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Pengajuan tidak ditemukan."));

        Bantuan bantuan = bantuanService.getSemua().stream()
                .filter(b -> b.getId().equals(pengajuan.getIdBantuan()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Jenis bantuan tidak ditemukan."));

        return bantuan.getNominal();
    }

    public void tambah(Penyaluran penyaluran) {
        if (penyaluran == null || penyaluran.getIdPengajuan() == null || penyaluran.getIdPengajuan().isBlank()) {
            throw new IllegalArgumentException("Pengajuan harus dipilih.");
        }
        if (penyaluran.getTanggalRencana() == null || penyaluran.getTanggalRencana().isBlank()) {
            throw new IllegalArgumentException("Tanggal rencana harus diisi.");
        }

        LocalDate tanggalRencana;
        try {
            tanggalRencana = LocalDate.parse(penyaluran.getTanggalRencana().trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Format tanggal harus YYYY-MM-DD.");
        }

        if (tanggalRencana.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Tanggal rencana tidak boleh sebelum hari ini.");
        }
        if (penyaluran.getNominal() <= 0) {
            throw new IllegalArgumentException("Nominal bantuan harus lebih dari nol.");
        }
        if (!"Tunai".equals(penyaluran.getMetode()) && !"Transfer".equals(penyaluran.getMetode())) {
            throw new IllegalArgumentException("Metode penyaluran tidak valid.");
        }

        Pengajuan pengajuan = pengajuanService.getSemua().stream()
                .filter(p -> p.getId().equals(penyaluran.getIdPengajuan()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Pengajuan tidak ditemukan."));

        if (!"Diterima".equalsIgnoreCase(pengajuan.getStatus())) {
            throw new IllegalArgumentException("Hanya pengajuan berstatus Diterima yang dapat dibuatkan penyaluran.");
        }

        List<Penyaluran> daftar = getSemua();
        boolean sudahAda = daftar.stream()
                .anyMatch(p -> p.getIdPengajuan().equals(penyaluran.getIdPengajuan()));
        if (sudahAda) {
            throw new IllegalArgumentException("Pengajuan tersebut sudah memiliki catatan penyaluran.");
        }

        Penyaluran dataBaru = new Penyaluran(
                UUID.randomUUID().toString(),
                penyaluran.getIdPengajuan(),
                tanggalRencana.toString(),
                "",
                penyaluran.getNominal(),
                penyaluran.getMetode(),
                "Direncanakan",
                penyaluran.getKeterangan() == null ? "" : penyaluran.getKeterangan().trim()
        );

        daftar.add(dataBaru);
        simpanSemua(daftar);

        riwayatService.catat(
                "Tambah Rencana Penyaluran",
                "Membuat rencana penyaluran untuk pengajuan ID: " + dataBaru.getIdPengajuan()
                        + ", Nominal: Rp" + dataBaru.getNominal()
                        + ", Metode: " + dataBaru.getMetode()
                        + ", Tanggal rencana: " + dataBaru.getTanggalRencana()
        );
    }

    public void ubahStatus(String id, String statusBaru) {
        if (!"Disalurkan".equals(statusBaru) && !"Gagal".equals(statusBaru)) {
            throw new IllegalArgumentException("Status penyaluran tidak valid.");
        }

        List<Penyaluran> daftar = getSemua();
        Penyaluran target = null;
        String statusLama = "";

        for (Penyaluran penyaluran : daftar) {
            if (penyaluran.getId().equals(id)) {
                if (!"Direncanakan".equals(penyaluran.getStatus())) {
                    throw new IllegalArgumentException("Status penyaluran ini sudah selesai.");
                }
                target = penyaluran;
                statusLama = penyaluran.getStatus();
                break;
            }
        }

        if (target == null) {
            throw new IllegalArgumentException("Data penyaluran tidak ditemukan.");
        }

        if ("Disalurkan".equals(statusBaru)) {
            target.setTanggalRealisasi(LocalDate.now().toString());
        }
        target.setStatus(statusBaru);

        simpanSemua(daftar);

        riwayatService.catat(
                "Ubah Status Penyaluran",
                "ID Penyaluran: " + id
                        + ", ID Pengajuan: " + target.getIdPengajuan()
                        + ", Status: " + statusLama + " menjadi " + statusBaru
                        + ", Nominal: Rp" + target.getNominal()
                        + ("Disalurkan".equals(statusBaru) ? ", Tanggal realisasi: " + target.getTanggalRealisasi() : "")
        );
    }

    private void simpanSemua(List<Penyaluran> daftar) {
        List<String> baris = new ArrayList<>();
        baris.add(HEADER);

        for (Penyaluran p : daftar) {
            baris.add(String.join(",",
                    CsvUtil.encode(p.getId()),
                    CsvUtil.encode(p.getIdPengajuan()),
                    CsvUtil.encode(p.getTanggalRencana()),
                    CsvUtil.encode(p.getTanggalRealisasi()),
                    CsvUtil.encode(String.valueOf(p.getNominal())),
                    CsvUtil.encode(p.getMetode()),
                    CsvUtil.encode(p.getStatus()),
                    CsvUtil.encode(p.getKeterangan())
            ));
        }

        CsvUtil.writeLines(lokasiFile, baris);
    }
}