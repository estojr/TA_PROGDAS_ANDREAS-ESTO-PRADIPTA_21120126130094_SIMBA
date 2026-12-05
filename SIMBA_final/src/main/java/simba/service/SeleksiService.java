package simba.service;

import simba.model.Bantuan;
import simba.model.HasilSeleksi;
import simba.model.Masyarakat;
import simba.model.Pengajuan;
import simba.utils.CsvUtil;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SeleksiService {
    private static final String HEADER =
            "id_pengajuan,nama_masyarakat,nama_bantuan,"
                    + "penghasilan,jumlah_tanggungan,skor,"
                    + "rekomendasi,keterangan,tanggal_seleksi";

    private final Path lokasiFile = Path.of("data", "seleksi.csv");
    private final PengajuanService pengajuanService;
    private final MasyarakatService masyarakatService;
    private final BantuanService bantuanService;
    private final RiwayatService riwayatService = RiwayatService.getInstance();

    public SeleksiService() {
        this.pengajuanService = new PengajuanService();
        this.masyarakatService = new MasyarakatService();
        this.bantuanService = new BantuanService();
        CsvUtil.ensureFile(lokasiFile, HEADER);
    }

    public List<Pengajuan> getKandidat() {
        List<Pengajuan> kandidat = new ArrayList<>();
        for (Pengajuan pengajuan : pengajuanService.getSemua()) {
            if ("Diproses".equalsIgnoreCase(pengajuan.getStatus())) {
                kandidat.add(pengajuan);
            }
        }
        return kandidat;
    }

    private int skorPenghasilan(long penghasilan) {
        if (penghasilan <= 2_500_000) return 60;
        if (penghasilan <= 4_000_000) return 40;
        return 20;
    }

    private int skorTanggungan(int jumlahTanggungan) {
        if (jumlahTanggungan >= 4) return 40;
        if (jumlahTanggungan >= 2) return 30;
        if (jumlahTanggungan == 1) return 20;
        return 10;
    }

    public List<HasilSeleksi> jalankanSeleksi() {
        List<Pengajuan> kandidat = getKandidat();
        if (kandidat.isEmpty()) {
            throw new IllegalArgumentException("Belum ada pengajuan berstatus Diproses.");
        }

        List<Masyarakat> daftarMasyarakat = masyarakatService.getSemua();
        List<Bantuan> daftarBantuan = bantuanService.getSemua();
        String tanggalSekarang = LocalDate.now().toString();
        List<HasilSeleksi> hasilBaru = new ArrayList<>();

        for (Pengajuan pengajuan : kandidat) {
            Masyarakat masyarakat = daftarMasyarakat.stream()
                    .filter(m -> m.getId().equals(pengajuan.getIdMasyarakat()))
                    .findFirst()
                    .orElse(null);

            Bantuan bantuan = daftarBantuan.stream()
                    .filter(b -> b.getId().equals(pengajuan.getIdBantuan()))
                    .findFirst()
                    .orElse(null);

            if (masyarakat == null || bantuan == null) {
                continue;
            }

            int skorPendapatan = skorPenghasilan(masyarakat.getPenghasilan());
            int skorTanggungan = skorTanggungan(masyarakat.getJumlahTanggungan());
            int totalSkor = skorPendapatan + skorTanggungan;

            String rekomendasi = totalSkor >= 70
                    ? "Direkomendasikan untuk Ditinjau"
                    : "Perlu Ditinjau Lebih Lanjut";

            String keterangan = "Skor penghasilan: " + skorPendapatan + "; Skor tanggungan: " + skorTanggungan;

            hasilBaru.add(new HasilSeleksi(
                    pengajuan.getId(),
                    masyarakat.getNama(),
                    bantuan.getNama(),
                    masyarakat.getPenghasilan(),
                    masyarakat.getJumlahTanggungan(),
                    totalSkor,
                    rekomendasi,
                    keterangan,
                    tanggalSekarang
            ));
        }

        if (hasilBaru.isEmpty()) {
            throw new IllegalArgumentException("Data masyarakat atau bantuan untuk kandidat tidak ditemukan.");
        }

        // Gabungkan dengan riwayat seleksi lama agar hasil pengajuan sebelumnya tidak hilang.
        Map<String, HasilSeleksi> tergabung = new LinkedHashMap<>();
        for (HasilSeleksi lama : getSemuaHasil()) {
            tergabung.put(lama.getIdPengajuan(), lama);
        }
        for (HasilSeleksi baru : hasilBaru) {
            tergabung.put(baru.getIdPengajuan(), baru);
        }

        simpanHasil(new ArrayList<>(tergabung.values()));

        int direkomendasikan = 0;
        int perluDitinjau = 0;
        for (HasilSeleksi data : hasilBaru) {
            if ("Direkomendasikan untuk Ditinjau".equalsIgnoreCase(data.getRekomendasi())) {
                direkomendasikan++;
            } else {
                perluDitinjau++;
            }
        }

        riwayatService.catat(
                "Jalankan Seleksi",
                "Seleksi tanggal " + tanggalSekarang
                        + ". Total kandidat: " + hasilBaru.size()
                        + ", Direkomendasikan untuk ditinjau: " + direkomendasikan
                        + ", Perlu ditinjau lebih lanjut: " + perluDitinjau
        );

        return hasilBaru;
    }

    public List<HasilSeleksi> getSemuaHasil() {
        List<HasilSeleksi> hasil = new ArrayList<>();
        List<String> baris = CsvUtil.readLines(lokasiFile);

        for (int i = 1; i < baris.size(); i++) {
            if (baris.get(i).isBlank()) continue;
            List<String> kolom = CsvUtil.parse(baris.get(i));
            if (kolom.size() < 9) continue;

            try {
                hasil.add(new HasilSeleksi(
                        kolom.get(0),
                        kolom.get(1),
                        kolom.get(2),
                        Long.parseLong(kolom.get(3).trim()),
                        Integer.parseInt(kolom.get(4).trim()),
                        Integer.parseInt(kolom.get(5).trim()),
                        kolom.get(6),
                        kolom.get(7),
                        kolom.get(8)
                ));
            } catch (NumberFormatException e) {
                throw new IllegalStateException("Format angka tidak valid pada data seleksi baris " + (i + 1), e);
            }
        }
        return hasil;
    }

    private void simpanHasil(List<HasilSeleksi> hasil) {
        List<String> baris = new ArrayList<>();
        baris.add(HEADER);

        for (HasilSeleksi data : hasil) {
            baris.add(String.join(",",
                    CsvUtil.encode(data.getIdPengajuan()),
                    CsvUtil.encode(data.getNamaMasyarakat()),
                    CsvUtil.encode(data.getNamaBantuan()),
                    CsvUtil.encode(String.valueOf(data.getPenghasilan())),
                    CsvUtil.encode(String.valueOf(data.getJumlahTanggungan())),
                    CsvUtil.encode(String.valueOf(data.getSkor())),
                    CsvUtil.encode(data.getRekomendasi()),
                    CsvUtil.encode(data.getKeterangan()),
                    CsvUtil.encode(data.getTanggalSeleksi())
            ));
        }

        CsvUtil.writeLines(lokasiFile, baris);
    }
}