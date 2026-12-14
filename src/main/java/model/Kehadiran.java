package model;

import java.time.LocalDate;

/** Model data kehadiran peserta pada satu pertemuan kelas. */
public class Kehadiran {
    private int idKehadiran;
    private int idPendaftaran;
    private int pertemuan;
    private LocalDate tanggal;
    private String status;
    private String keterangan;

    public Kehadiran(int idKehadiran, int idPendaftaran, int pertemuan,
            LocalDate tanggal, String status, String keterangan) {
        setIdKehadiran(idKehadiran);
        setIdPendaftaran(idPendaftaran);
        setPertemuan(pertemuan);
        setTanggal(tanggal);
        setStatus(status);
        setKeterangan(keterangan);
    }

    public int getIdKehadiran() { return idKehadiran; }
    public int getIdPendaftaran() { return idPendaftaran; }
    public int getPertemuan() { return pertemuan; }
    public LocalDate getTanggal() { return tanggal; }
    public String getStatus() { return status; }
    public String getKeterangan() { return keterangan; }

    public void setIdKehadiran(int idKehadiran) {
        if (idKehadiran < 0) throw new IllegalArgumentException("ID kehadiran tidak valid.");
        this.idKehadiran = idKehadiran;
    }

    public void setIdPendaftaran(int idPendaftaran) {
        if (idPendaftaran <= 0) throw new IllegalArgumentException("Pilih pendaftaran peserta.");
        this.idPendaftaran = idPendaftaran;
    }

    public void setPertemuan(int pertemuan) {
        if (pertemuan < 1 || pertemuan > 100) {
            throw new IllegalArgumentException("Pertemuan harus berada pada rentang 1 sampai 100.");
        }
        this.pertemuan = pertemuan;
    }

    public void setTanggal(LocalDate tanggal) {
        if (tanggal == null) throw new IllegalArgumentException("Tanggal kehadiran wajib diisi.");
        this.tanggal = tanggal;
    }

    public void setStatus(String status) {
        if (status == null || !status.matches("Hadir|Izin|Sakit|Alpa")) {
            throw new IllegalArgumentException("Status kehadiran tidak valid.");
        }
        this.status = status;
    }

    public void setKeterangan(String keterangan) {
        String value = keterangan == null ? "" : keterangan.trim();
        if (value.length() > 255) {
            throw new IllegalArgumentException("Keterangan maksimal 255 karakter.");
        }
        this.keterangan = value;
    }
}
