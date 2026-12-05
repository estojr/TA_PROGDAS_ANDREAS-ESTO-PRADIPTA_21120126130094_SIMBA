package simba.service;

import simba.model.Bantuan;
import simba.model.HasilSeleksi;
import simba.model.Masyarakat;
import simba.model.Pengajuan;
import simba.model.Penyaluran;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LaporanService {
    private final MasyarakatService masyarakatService;
    private final BantuanService bantuanService;
    private final PengajuanService pengajuanService;
    private final SeleksiService seleksiService;
    private final PenyaluranService penyaluranService;

    public LaporanService() {
        this.masyarakatService = new MasyarakatService();
        this.bantuanService = new BantuanService();
        this.pengajuanService = new PengajuanService();
        this.seleksiService = new SeleksiService();
        this.penyaluranService = new PenyaluranService();
    }

    public Laporan buatLaporan(LocalDate awal, LocalDate akhir) {
        List<Masyarakat> masyarakat = masyarakatService.getSemua();
        List<Bantuan> bantuan = bantuanService.getSemua();

        List<Pengajuan> pengajuan = new ArrayList<>();
        for (Pengajuan p : pengajuanService.getSemua()) {
            if (dalamPeriode(p.getTanggal(), awal, akhir)) {
                pengajuan.add(p);
            }
        }

        List<HasilSeleksi> seleksi = new ArrayList<>();
        for (HasilSeleksi h : seleksiService.getSemuaHasil()) {
            if (dalamPeriode(h.getTanggalSeleksi(), awal, akhir)) {
                seleksi.add(h);
            }
        }

        List<Penyaluran> penyaluran = new ArrayList<>();
        for (Penyaluran p : penyaluranService.getSemua()) {
            String tanggal = p.getTanggalRealisasi();
            if (tanggal == null || tanggal.isBlank()) {
                tanggal = p.getTanggalRencana();
            }
            if (dalamPeriode(tanggal, awal, akhir)) {
                penyaluran.add(p);
            }
        }

        return new Laporan(masyarakat.size(), bantuan.size(), pengajuan, seleksi, penyaluran);
    }

    private boolean dalamPeriode(String tanggal, LocalDate awal, LocalDate akhir) {
        if (tanggal == null || tanggal.isBlank()) {
            return false;
        }
        try {
            LocalDate tanggalData = LocalDate.parse(tanggal.trim());
            if (awal != null && tanggalData.isBefore(awal)) return false;
            if (akhir != null && tanggalData.isAfter(akhir)) return false;
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static class Laporan {
        private final int jumlahMasyarakat;
        private final int jumlahBantuan;
        private final List<Pengajuan> pengajuan;
        private final List<HasilSeleksi> seleksi;
        private final List<Penyaluran> penyaluran;

        public Laporan(int jumlahMasyarakat, int jumlahBantuan,
                       List<Pengajuan> pengajuan, List<HasilSeleksi> seleksi,
                       List<Penyaluran> penyaluran) {
            this.jumlahMasyarakat = jumlahMasyarakat;
            this.jumlahBantuan = jumlahBantuan;
            this.pengajuan = pengajuan;
            this.seleksi = seleksi;
            this.penyaluran = penyaluran;
        }

        public int getJumlahMasyarakat() {
            return jumlahMasyarakat;
        }

        public int getJumlahBantuan() {
            return jumlahBantuan;
        }

        public int getJumlahPengajuan() {
            return pengajuan.size();
        }

        public int hitungStatusPengajuan(String status) {
            int jumlah = 0;
            for (Pengajuan p : pengajuan) {
                if (status != null && status.equalsIgnoreCase(p.getStatus())) {
                    jumlah++;
                }
            }
            return jumlah;
        }

        public int getJumlahSeleksi() {
            return seleksi.size();
        }

        public int getJumlahDirekomendasikan() {
            int jumlah = 0;
            for (HasilSeleksi h : seleksi) {
                if ("Direkomendasikan untuk Ditinjau".equalsIgnoreCase(h.getRekomendasi())) {
                    jumlah++;
                }
            }
            return jumlah;
        }

        public int getJumlahPenyaluran() {
            return penyaluran.size();
        }

        public int getJumlahSudahDisalurkan() {
            int jumlah = 0;
            for (Penyaluran p : penyaluran) {
                if ("Disalurkan".equalsIgnoreCase(p.getStatus())) {
                    jumlah++;
                }
            }
            return jumlah;
        }

        public int getJumlahBelumDisalurkan() {
            int jumlah = 0;
            for (Penyaluran p : penyaluran) {
                if (!"Disalurkan".equalsIgnoreCase(p.getStatus())) {
                    jumlah++;
                }
            }
            return jumlah;
        }

        public long getTotalNominalDisalurkan() {
            long total = 0;
            for (Penyaluran p : penyaluran) {
                if ("Disalurkan".equalsIgnoreCase(p.getStatus())) {
                    total += p.getNominal();
                }
            }
            return total;
        }

        public List<Pengajuan> getPengajuan() {
            return pengajuan;
        }

        public List<HasilSeleksi> getSeleksi() {
            return seleksi;
        }

        public List<Penyaluran> getPenyaluran() {
            return penyaluran;
        }
    }
}
