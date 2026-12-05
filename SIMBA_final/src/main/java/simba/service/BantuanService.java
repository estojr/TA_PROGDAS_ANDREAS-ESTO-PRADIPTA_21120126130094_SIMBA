package simba.service;

import simba.model.Bantuan;
import simba.utils.CsvUtil;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BantuanService {
    private static final String HEADER = "id,nama,deskripsi,bentuk,nominal,periode,kuota,aktif";
    private final Path file = Paths.get("data", "bantuan.csv");
    private final List<Bantuan> daftarBantuan = new ArrayList<>();
    private final RiwayatService riwayatService = RiwayatService.getInstance();

    public BantuanService() {
        CsvUtil.ensureFile(file, HEADER);
        bacaData();
    }

    public void bacaData() {
        daftarBantuan.clear();
        List<String> baris = CsvUtil.readLines(file);

        for (int i = 1; i < baris.size(); i++) {
            if (baris.get(i).isBlank()) continue;
            List<String> kolom = CsvUtil.parse(baris.get(i));
            if (kolom.size() < 8) continue;

            try {
                daftarBantuan.add(new Bantuan(
                        kolom.get(0),
                        kolom.get(1),
                        kolom.get(2),
                        kolom.get(3),
                        Long.parseLong(kolom.get(4).trim()),
                        kolom.get(5),
                        Integer.parseInt(kolom.get(6).trim()),
                        Boolean.parseBoolean(kolom.get(7).trim())
                ));
            } catch (NumberFormatException e) {
                throw new IllegalStateException("Format angka tidak valid pada data bantuan baris " + (i + 1), e);
            }
        }
    }

    public List<Bantuan> getSemua() {
        return new ArrayList<>(daftarBantuan);
    }

    public List<Bantuan> cari(String keyword) {
        String kata = keyword == null ? "" : keyword.trim().toLowerCase();
        if (kata.isEmpty()) return getSemua();

        List<Bantuan> hasil = new ArrayList<>();
        for (Bantuan b : daftarBantuan) {
            if (b.getNama().toLowerCase().contains(kata) || b.getId().toLowerCase().contains(kata)) {
                hasil.add(b);
            }
        }
        return hasil;
    }

    public void tambah(String nama, String deskripsi, String bentuk,
                       long nominal, String periode, int kuota, boolean aktif) {
        validasi(nama, deskripsi, bentuk, nominal, periode, kuota);

        String id = "B-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Bantuan bantuan = new Bantuan(
                id, nama.trim(), deskripsi.trim(), bentuk.trim(),
                nominal, periode.trim(), kuota, aktif
        );

        daftarBantuan.add(bantuan);
        simpanData();

        riwayatService.catat("Tambah Bantuan", "Menambahkan jenis bantuan: " + bantuan.getNama());
    }

    public void ubah(String id, String nama, String deskripsi, String bentuk,
                     long nominal, String periode, int kuota, boolean aktif) {
        validasi(nama, deskripsi, bentuk, nominal, periode, kuota);

        Bantuan target = cariId(id);
        if (target == null) {
            throw new IllegalArgumentException("Data bantuan tidak ditemukan.");
        }

        target.setNama(nama.trim());
        target.setDeskripsi(deskripsi.trim());
        target.setBentuk(bentuk.trim());
        target.setNominal(nominal);
        target.setPeriode(periode.trim());
        target.setKuota(kuota);
        target.setAktif(aktif);

        simpanData();

        riwayatService.catat("Ubah Bantuan", "Memperbarui jenis bantuan: " + target.getNama());
    }

    public void hapus(String id) {
        Bantuan target = cariId(id);
        if (target == null) {
            throw new IllegalArgumentException("Data bantuan tidak ditemukan.");
        }

        String namaBantuan = target.getNama();
        daftarBantuan.remove(target);
        simpanData();

        riwayatService.catat("Hapus Bantuan", "Menghapus jenis bantuan: " + namaBantuan);
    }

    private Bantuan cariId(String id) {
        for (Bantuan b : daftarBantuan) {
            if (b.getId().equals(id)) {
                return b;
            }
        }
        return null;
    }

    private void validasi(String nama, String deskripsi, String bentuk,
                          long nominal, String periode, int kuota) {
        if (nama == null || nama.isBlank()
                || deskripsi == null || deskripsi.isBlank()
                || bentuk == null || bentuk.isBlank()
                || periode == null || periode.isBlank()) {
            throw new IllegalArgumentException("Semua kolom wajib diisi.");
        }
        if (nominal < 0) {
            throw new IllegalArgumentException("Nominal tidak boleh negatif.");
        }
        if (kuota < 0) {
            throw new IllegalArgumentException("Kuota tidak boleh negatif.");
        }
    }

    private void simpanData() {
        List<String> baris = new ArrayList<>();
        baris.add(HEADER);

        for (Bantuan b : daftarBantuan) {
            baris.add(String.join(",",
                    CsvUtil.encode(b.getId()),
                    CsvUtil.encode(b.getNama()),
                    CsvUtil.encode(b.getDeskripsi()),
                    CsvUtil.encode(b.getBentuk()),
                    String.valueOf(b.getNominal()),
                    CsvUtil.encode(b.getPeriode()),
                    String.valueOf(b.getKuota()),
                    String.valueOf(b.isAktif())
            ));
        }

        CsvUtil.writeLines(file, baris);
    }
}