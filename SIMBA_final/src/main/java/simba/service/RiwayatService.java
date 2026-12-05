package simba.service;

import simba.model.Aktivitas;
import simba.utils.CsvUtil;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;
import java.util.UUID;

public class RiwayatService {
    private static final String HEADER = "id,waktu,pengguna,aksi,detail";
    private static final int BATAS_TAMPILAN = 100;
    private static final RiwayatService INSTANCE = new RiwayatService();

    private final Stack<Aktivitas> riwayat;
    private final Path lokasiFile;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private String penggunaAktif = "admin";

    public static RiwayatService getInstance() {
        return INSTANCE;
    }

    private RiwayatService() {
        this.riwayat = new Stack<>();
        this.lokasiFile = Path.of("data", "riwayat.csv");
        CsvUtil.ensureFile(lokasiFile, HEADER);
        muatRiwayat();
    }

    private void muatRiwayat() {
        riwayat.clear();
        List<String> baris = CsvUtil.readLines(lokasiFile);

        for (int i = 1; i < baris.size(); i++) {
            if (baris.get(i).isBlank()) continue;
            List<String> kolom = CsvUtil.parse(baris.get(i));
            if (kolom.size() < 5) continue;

            riwayat.push(new Aktivitas(
                    kolom.get(0),
                    kolom.get(1),
                    kolom.get(2),
                    kolom.get(3),
                    kolom.get(4)
            ));
        }
    }

    public void setPenggunaAktif(String pengguna) {
        if (pengguna == null || pengguna.isBlank()) {
            throw new IllegalArgumentException("Pengguna aktif tidak boleh kosong.");
        }
        this.penggunaAktif = pengguna.trim();
    }

    public String getPenggunaAktif() {
        return penggunaAktif;
    }

    public void tambahAktivitas(String pengguna, String aksi, String detail) {
        if (pengguna == null || pengguna.isBlank()) {
            throw new IllegalArgumentException("Nama pengguna tidak boleh kosong.");
        }
        if (aksi == null || aksi.isBlank()) {
            throw new IllegalArgumentException("Jenis aktivitas tidak boleh kosong.");
        }

        Aktivitas aktivitas = new Aktivitas(
                UUID.randomUUID().toString(),
                LocalDateTime.now().format(formatter),
                pengguna.trim(),
                aksi.trim(),
                detail == null ? "" : detail.trim()
        );

        riwayat.push(aktivitas);
        try {
            simpanSemua();
        } catch (RuntimeException e) {
            riwayat.pop();
            throw e;
        }
    }

    public void catat(String aksi, String detail) {
        tambahAktivitas(penggunaAktif, aksi, detail);
    }

    public Aktivitas lihatAktivitasTerbaru() {
        return riwayat.isEmpty() ? null : riwayat.peek();
    }

    public Aktivitas ambilAktivitasTerbaru() {
        if (riwayat.isEmpty()) {
            return null;
        }

        Aktivitas aktivitas = riwayat.pop();
        try {
            simpanSemua();
            return aktivitas;
        } catch (RuntimeException e) {
            riwayat.push(aktivitas);
            throw e;
        }
    }

    public List<Aktivitas> getSemua() {
        List<Aktivitas> hasil = new ArrayList<>();
        for (int i = riwayat.size() - 1; i >= 0; i--) {
            hasil.add(riwayat.get(i));
        }
        return hasil;
    }

    public List<Aktivitas> cari(String kataKunci) {
        if (kataKunci == null || kataKunci.isBlank()) {
            return getSemua();
        }

        String keyword = kataKunci.toLowerCase().trim();
        List<Aktivitas> hasil = new ArrayList<>();

        for (Aktivitas aktivitas : getSemua()) {
            boolean cocok = aktivitas.getPengguna().toLowerCase().contains(keyword)
                    || aktivitas.getAksi().toLowerCase().contains(keyword)
                    || aktivitas.getDetail().toLowerCase().contains(keyword);
            if (cocok) {
                hasil.add(aktivitas);
            }
        }
        return hasil;
    }

    public List<Aktivitas> filterTanggal(LocalDate awal, LocalDate akhir) {
        if (awal != null && akhir != null && awal.isAfter(akhir)) {
            throw new IllegalArgumentException("Tanggal awal tidak boleh melewati tanggal akhir.");
        }

        List<Aktivitas> hasil = new ArrayList<>();
        for (Aktivitas aktivitas : getSemua()) {
            try {
                LocalDate tanggalAktivitas = LocalDateTime.parse(aktivitas.getWaktu(), formatter).toLocalDate();
                boolean setelahAwal = awal == null || !tanggalAktivitas.isBefore(awal);
                boolean sebelumAkhir = akhir == null || !tanggalAktivitas.isAfter(akhir);
                if (setelahAwal && sebelumAkhir) {
                    hasil.add(aktivitas);
                }
            } catch (Exception ignored) {
                // Abaikan entri dengan format waktu yang tidak sesuai.
            }
        }
        return hasil;
    }

    public List<Aktivitas> getTerbaru(int batas) {
        if (batas <= 0) {
            return new ArrayList<>();
        }
        List<Aktivitas> semua = getSemua();
        int jumlah = Math.min(batas, semua.size());
        return new ArrayList<>(semua.subList(0, jumlah));
    }

    public List<Aktivitas> getTerbaru() {
        return getTerbaru(BATAS_TAMPILAN);
    }

    public int getJumlahAktivitas() {
        return riwayat.size();
    }

    public boolean isKosong() {
        return riwayat.isEmpty();
    }

    public void hapusSemua() {
        Stack<Aktivitas> cadangan = new Stack<>();
        cadangan.addAll(riwayat);
        riwayat.clear();

        try {
            simpanSemua();
        } catch (RuntimeException e) {
            riwayat.addAll(cadangan);
            throw e;
        }
    }

    private void simpanSemua() {
        List<String> baris = new ArrayList<>();
        baris.add(HEADER);

        // Iterasi dari dasar stack ke atas agar urutan tetap terjaga saat dimuat ulang.
        for (Aktivitas aktivitas : riwayat) {
            baris.add(String.join(",",
                    CsvUtil.encode(aktivitas.getId()),
                    CsvUtil.encode(aktivitas.getWaktu()),
                    CsvUtil.encode(aktivitas.getPengguna()),
                    CsvUtil.encode(aktivitas.getAksi()),
                    CsvUtil.encode(aktivitas.getDetail())
            ));
        }

        CsvUtil.writeLines(lokasiFile, baris);
    }
}
