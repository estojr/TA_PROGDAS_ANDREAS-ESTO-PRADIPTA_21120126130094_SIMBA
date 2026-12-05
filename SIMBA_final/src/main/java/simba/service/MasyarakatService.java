package simba.service;

import simba.model.Masyarakat;
import simba.utils.FileManager;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MasyarakatService {
    private final FileManager fileManager;
    private final List<Masyarakat> daftar;
    private final RiwayatService riwayatService = RiwayatService.getInstance();

    public MasyarakatService() {
        this.fileManager = new FileManager();
        this.daftar = new ArrayList<>(fileManager.bacaMasyarakat());
    }

    public List<Masyarakat> getSemua() {
        return new ArrayList<>(daftar);
    }

    public List<Masyarakat> cari(String kataKunci) {
        String q = kataKunci == null ? "" : kataKunci.trim().toLowerCase();
        if (q.isEmpty()) return getSemua();

        List<Masyarakat> hasil = new ArrayList<>();
        for (Masyarakat m : daftar) {
            if (m.getId().toLowerCase().contains(q)
                    || m.getNama().toLowerCase().contains(q)
                    || m.getNik().toLowerCase().contains(q)) {
                hasil.add(m);
            }
        }
        return hasil;
    }

    public void tambah(String nama, String nik, String alamat, String pekerjaan,
                       long penghasilan, int tanggungan) {
        validasi(nama, nik, alamat, pekerjaan, penghasilan, tanggungan, null);

        String id = "M-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Masyarakat masyarakat = new Masyarakat(
                id,
                nama.trim(),
                nik.trim(),
                alamat.trim(),
                pekerjaan.trim(),
                penghasilan,
                tanggungan
        );

        daftar.add(masyarakat);
        simpan();

        riwayatService.catat("Tambah Masyarakat", "Menambahkan data masyarakat: " + masyarakat.getNama());
    }

    public void hapus(String id) {
        Masyarakat target = cariId(id);
        if (target == null) {
            throw new IllegalArgumentException("Data tidak ditemukan.");
        }

        String namaMasyarakat = target.getNama();
        daftar.remove(target);
        simpan();

        riwayatService.catat("Hapus Masyarakat", "Menghapus data masyarakat: " + namaMasyarakat);
    }

    public void ubah(String id, String nama, String nik, String alamat, String pekerjaan,
                     long penghasilan, int tanggungan) {
        Masyarakat target = cariId(id);
        if (target == null) {
            throw new IllegalArgumentException("Data tidak ditemukan.");
        }

        validasi(nama, nik, alamat, pekerjaan, penghasilan, tanggungan, id);

        target.setNama(nama.trim());
        target.setNik(nik.trim());
        target.setAlamat(alamat.trim());
        target.setPekerjaan(pekerjaan.trim());
        target.setPenghasilan(penghasilan);
        target.setJumlahTanggungan(tanggungan);

        simpan();

        riwayatService.catat("Ubah Masyarakat", "Memperbarui data masyarakat: " + target.getNama());
    }

    private Masyarakat cariId(String id) {
        for (Masyarakat m : daftar) {
            if (m.getId().equals(id)) {
                return m;
            }
        }
        return null;
    }

    private void validasi(String nama, String nik, String alamat, String pekerjaan,
                          long penghasilan, int tanggungan, String idDiabaikan) {
        if (nama == null || nama.isBlank() || nik == null || nik.isBlank()
                || alamat == null || alamat.isBlank()
                || pekerjaan == null || pekerjaan.isBlank()) {
            throw new IllegalArgumentException("Semua kolom wajib diisi.");
        }

        String nikBersih = nik.trim();
        if (!nikBersih.matches("\\d{6,20}")) {
            throw new IllegalArgumentException("Nomor identitas demo harus 6–20 digit angka. Gunakan data fiktif.");
        }

        for (Masyarakat m : daftar) {
            if (m.getNik().equals(nikBersih) && !m.getId().equals(idDiabaikan)) {
                throw new IllegalArgumentException("Nomor identitas tersebut sudah terdaftar.");
            }
        }

        if (penghasilan < 0) throw new IllegalArgumentException("Penghasilan tidak boleh negatif.");
        if (tanggungan < 0) throw new IllegalArgumentException("Jumlah tanggungan tidak boleh negatif.");
    }

    private void simpan() {
        fileManager.simpanMasyarakat(daftar);
    }
}
