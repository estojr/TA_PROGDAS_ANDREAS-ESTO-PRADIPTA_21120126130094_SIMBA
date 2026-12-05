package simba.service;

import simba.model.Pengajuan;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

public class AntreanService {
    private final PengajuanService pengajuanService;
    private Queue<Pengajuan> antrean;
    private final RiwayatService riwayatService = RiwayatService.getInstance();

    public AntreanService() {
        this.pengajuanService = new PengajuanService();
        this.antrean = new ArrayDeque<>();
        muatAntrean();
    }

    public void muatAntrean() {
        antrean = new ArrayDeque<>();
        for (Pengajuan pengajuan : pengajuanService.getSemua()) {
            if ("Menunggu".equalsIgnoreCase(pengajuan.getStatus())) {
                antrean.offer(pengajuan);
            }
        }
    }

    public List<Pengajuan> getAntrean() {
        return new ArrayList<>(antrean);
    }

    public Pengajuan lihatBerikutnya() {
        return antrean.peek();
    }

    public Pengajuan prosesBerikutnya() {
        Pengajuan berikutnya = antrean.peek();
        if (berikutnya == null) {
            return null;
        }

        // Pastikan perubahan status tersimpan sebelum elemen dikeluarkan dari queue.
        pengajuanService.ubahStatus(berikutnya.getId(), "Diproses");
        antrean.poll();

        riwayatService.catat(
                "Proses Antrean",
                "Memproses pengajuan ID: " + berikutnya.getId() + " menggunakan sistem FIFO."
        );

        return berikutnya;
    }
}