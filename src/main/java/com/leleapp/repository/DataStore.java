package com.leleapp.repository;

import com.leleapp.model.AppData;
import com.leleapp.model.DiagnosisHistory;
import com.leleapp.model.Disease;
import com.leleapp.model.Solution;
import com.leleapp.model.Symptom;
import com.leleapp.model.UserAccount;
import com.leleapp.util.AppException;
import com.leleapp.util.IdGenerator;
import com.leleapp.util.PasswordUtil;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

public class DataStore {
    private static final String DATA_FOLDER = ".aplikasi-penyakit-lele";
    private static final String DATA_FILE = "app-data.ser";

    private final Path dataPath;

    public DataStore() {
        this.dataPath = Path.of(System.getProperty("user.home"), DATA_FOLDER, DATA_FILE);
    }

    public AppData load() {
        if (!Files.exists(dataPath)) {
            AppData seeded = createSeedData();
            save(seeded);
            return seeded;
        }

        try (ObjectInputStream input = new ObjectInputStream(Files.newInputStream(dataPath))) {
            return (AppData) input.readObject();
        } catch (IOException | ClassNotFoundException ex) {
            throw new AppException("Gagal membaca data aplikasi: " + dataPath, ex);
        }
    }

    public void save(AppData data) {
        try {
            Files.createDirectories(dataPath.getParent());
            try (ObjectOutputStream output = new ObjectOutputStream(Files.newOutputStream(dataPath))) {
                output.writeObject(data);
            }
        } catch (IOException ex) {
            throw new AppException("Gagal menyimpan data aplikasi: " + dataPath, ex);
        }
    }

    public Path getDataPath() {
        return dataPath;
    }

    private AppData createSeedData() {
        AppData data = new AppData();

        String adminSalt = PasswordUtil.generateSalt();
        data.getUsers().add(new UserAccount(
                IdGenerator.nextId("USR"),
                "Administrator",
                "admin",
                adminSalt,
                PasswordUtil.hash("admin123".toCharArray(), adminSalt)
        ));

        Symptom g001 = symptom("G001", "Nafsu makan menurun", "Lele tidak responsif saat pakan diberikan.");
        Symptom g002 = symptom("G002", "Bercak putih pada kulit atau insang", "Terdapat titik/bercak putih seperti garam.");
        Symptom g003 = symptom("G003", "Luka merah atau borok", "Muncul luka kemerahan pada kulit, pangkal sirip, atau perut.");
        Symptom g004 = symptom("G004", "Berenang lemah atau menggantung", "Gerakan lambat, sering di permukaan, atau pasif di dasar kolam.");
        Symptom g005 = symptom("G005", "Perut kembung", "Perut tampak membesar dan ikan sulit menjaga keseimbangan.");
        Symptom g006 = symptom("G006", "Sirip rusak atau terkikis", "Tepi sirip sobek, memutih, atau tampak membusuk.");
        Symptom g007 = symptom("G007", "Lendir berlebih", "Permukaan tubuh terasa licin berlebihan atau tampak berlendir.");
        Symptom g008 = symptom("G008", "Mata menonjol", "Satu atau kedua mata terlihat menonjol.");
        Symptom g009 = symptom("G009", "Insang pucat", "Warna insang pucat, kecoklatan, atau berlendir.");
        Symptom g010 = symptom("G010", "Menggosokkan badan ke dinding kolam", "Lele tampak gelisah dan sering menggesek badan.");
        data.getSymptoms().addAll(List.of(g001, g002, g003, g004, g005, g006, g007, g008, g009, g010));

        Disease p001 = disease("P001", "White Spot / Bintik Putih", "Infeksi parasit yang menimbulkan bercak putih dan gatal.", List.of(g002, g004, g007, g010));
        Disease p002 = disease("P002", "Aeromonas / Borok Merah", "Infeksi bakteri yang sering muncul saat kualitas air buruk atau ikan stres.", List.of(g001, g003, g004, g008));
        Disease p003 = disease("P003", "Jamur Saprolegnia", "Infeksi jamur pada luka atau jaringan tubuh yang lemah.", List.of(g002, g003, g004, g007));
        Disease p004 = disease("P004", "Gangguan Insang", "Gangguan pernapasan akibat kualitas air buruk, amonia tinggi, atau parasit insang.", List.of(g001, g004, g009, g010));
        Disease p005 = disease("P005", "Dropsy / Perut Kembung", "Gangguan internal yang biasanya ditandai perut membesar dan kondisi tubuh melemah.", List.of(g001, g004, g005, g008));
        Disease p006 = disease("P006", "Busuk Sirip", "Infeksi bakteri pada sirip yang menyebabkan sirip rusak dan luka.", List.of(g001, g003, g004, g006));
        data.getDiseases().addAll(List.of(p001, p002, p003, p004, p005, p006));

        data.getSolutions().addAll(List.of(
                solution(p001, "Penanganan White Spot", "Karantina ikan sakit, tingkatkan aerasi, stabilkan suhu, dan gunakan obat antiparasit sesuai dosis produk.", "Jaga kualitas air, hindari kepadatan berlebih, dan lakukan karantina bibit baru."),
                solution(p002, "Penanganan Aeromonas", "Pisahkan ikan luka, ganti air bertahap, buang ikan mati, dan gunakan antibakteri/garam ikan sesuai arahan teknis.", "Kurangi stres, jaga pH dan amonia, serta hindari pemberian pakan berlebih."),
                solution(p003, "Penanganan Jamur", "Karantina, bersihkan luka, gunakan antijamur untuk ikan, dan perbaiki kualitas air kolam.", "Cegah luka saat sortasi, bersihkan sisa pakan, dan hindari air terlalu kotor."),
                solution(p004, "Penanganan Gangguan Insang", "Tingkatkan aerasi, lakukan penggantian air 20-30%, cek amonia/pH, dan kurangi pakan sementara.", "Pantau kualitas air rutin dan bersihkan endapan organik di dasar kolam."),
                solution(p005, "Penanganan Dropsy", "Karantina ikan, hentikan pakan sementara, jaga air bersih, dan konsultasikan obat antibakteri bila kondisi berat.", "Gunakan pakan berkualitas, hindari pakan basi, dan jaga kepadatan kolam."),
                solution(p006, "Penanganan Busuk Sirip", "Karantina ikan, perbaiki kualitas air, gunakan garam ikan/antibakteri sesuai dosis, dan pantau luka.", "Jaga kolam bersih, hindari kepadatan tinggi, dan minimalkan luka saat panen/sortasi.")
        ));

        data.getHistories().add(new DiagnosisHistory(
                IdGenerator.nextId("HIS"),
                LocalDateTime.now(),
                "admin",
                p002.getId(),
                75.0,
                List.of(g001.getId(), g003.getId(), g004.getId()),
                "Contoh riwayat diagnosa awal.",
                "Data contoh dapat dihapus dari halaman Riwayat jika tidak dibutuhkan."
        ));

        return data;
    }

    private Symptom symptom(String code, String name, String description) {
        return new Symptom(IdGenerator.nextId("GJL"), code, name, description);
    }

    private Disease disease(String code, String name, String description, List<Symptom> symptoms) {
        return new Disease(
                IdGenerator.nextId("PNY"),
                code,
                name,
                description,
                symptoms.stream().map(Symptom::getId).toList()
        );
    }

    private Solution solution(Disease disease, String title, String handling, String prevention) {
        return new Solution(IdGenerator.nextId("SOL"), disease.getId(), title, handling, prevention);
    }
}
