package simba.utils;

import simba.model.Masyarakat;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class FileManager {
    private static final Path FILE = Paths.get("data", "masyarakat.csv");
    private static final String HEADER = "id,nama,nik,alamat,pekerjaan,penghasilan,jumlah_tanggungan";

    public FileManager() {
        CsvUtil.ensureFile(FILE, HEADER);
    }

    public List<Masyarakat> bacaMasyarakat() {
        List<Masyarakat> hasil = new ArrayList<>();
        List<String> baris = CsvUtil.readLines(FILE);

        for (int i = 1; i < baris.size(); i++) {
            if (baris.get(i).isBlank()) continue;
            List<String> kolom = CsvUtil.parse(baris.get(i));
            if (kolom.size() < 7) continue;

            try {
                hasil.add(new Masyarakat(
                        kolom.get(0),
                        kolom.get(1),
                        kolom.get(2),
                        kolom.get(3),
                        kolom.get(4),
                        Long.parseLong(kolom.get(5).trim()),
                        Integer.parseInt(kolom.get(6).trim())
                ));
            } catch (NumberFormatException e) {
                throw new IllegalStateException("Format angka tidak valid pada data masyarakat baris " + (i + 1), e);
            }
        }
        return hasil;
    }

    public void simpanMasyarakat(List<Masyarakat> data) {
        List<String> baris = new ArrayList<>();
        baris.add(HEADER);

        for (Masyarakat m : data) {
            baris.add(String.join(",",
                    CsvUtil.encode(m.getId()),
                    CsvUtil.encode(m.getNama()),
                    CsvUtil.encode(m.getNik()),
                    CsvUtil.encode(m.getAlamat()),
                    CsvUtil.encode(m.getPekerjaan()),
                    Long.toString(m.getPenghasilan()),
                    Integer.toString(m.getJumlahTanggungan())
            ));
        }

        CsvUtil.writeLines(FILE, baris);
    }
}
