package dao;

import config.Database;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import model.Kehadiran;

/** Akses data kehadiran dan pilihan pendaftaran peserta. */
public final class KehadiranDAO {
    private static final String SELECT_KEHADIRAN =
            "SELECT kh.id_kehadiran, kh.id_pendaftaran, ps.nim, ps.nama AS nama_peserta, "
            + "kls.nama_kelas, kh.pertemuan, kh.tanggal, kh.status, kh.keterangan "
            + "FROM kehadiran kh "
            + "INNER JOIN pendaftaran p ON p.id_pendaftaran = kh.id_pendaftaran "
            + "INNER JOIN peserta ps ON ps.id_peserta = p.id_peserta "
            + "INNER JOIN kelas kls ON kls.id_kelas = p.id_kelas ";

    public List<Object[]> findAll() throws SQLException {
        List<Object[]> rows = new ArrayList<Object[]>();
        String sql = SELECT_KEHADIRAN + "ORDER BY kh.tanggal DESC, kh.id_kehadiran DESC";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(new Object[]{
                    Integer.valueOf(rs.getInt("id_kehadiran")),
                    Integer.valueOf(rs.getInt("id_pendaftaran")),
                    rs.getString("nim"),
                    rs.getString("nama_peserta"),
                    rs.getString("nama_kelas"),
                    Integer.valueOf(rs.getInt("pertemuan")),
                    rs.getDate("tanggal"),
                    rs.getString("status"),
                    rs.getString("keterangan")
                });
            }
        }
        return rows;
    }

    public List<PendaftaranOption> findPendaftaranOptions() throws SQLException {
        List<PendaftaranOption> rows = new ArrayList<PendaftaranOption>();
        String sql = "SELECT p.id_pendaftaran, ps.nim, ps.nama AS nama_peserta, kls.nama_kelas "
                + "FROM pendaftaran p "
                + "INNER JOIN peserta ps ON ps.id_peserta = p.id_peserta "
                + "INNER JOIN kelas kls ON kls.id_kelas = p.id_kelas "
                + "ORDER BY p.id_pendaftaran DESC";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(new PendaftaranOption(
                        rs.getInt("id_pendaftaran"),
                        rs.getString("nim"),
                        rs.getString("nama_peserta"),
                        rs.getString("nama_kelas")));
            }
        }
        return rows;
    }

    public boolean insert(Kehadiran item) throws SQLException {
        String sql = "INSERT INTO kehadiran "
                + "(id_pendaftaran, pertemuan, tanggal, status, keterangan) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, item);
            if (ps.executeUpdate() != 1) return false;
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) item.setIdKehadiran(keys.getInt(1));
            }
            return true;
        }
    }

    public boolean update(Kehadiran item) throws SQLException {
        if (item == null || item.getIdKehadiran() <= 0) {
            throw new IllegalArgumentException("Pilih data kehadiran yang akan diubah.");
        }
        String sql = "UPDATE kehadiran SET id_pendaftaran=?, pertemuan=?, tanggal=?, "
                + "status=?, keterangan=? WHERE id_kehadiran=?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, item);
            ps.setInt(6, item.getIdKehadiran());
            return ps.executeUpdate() > 0;
        }
    }

    private void bind(PreparedStatement ps, Kehadiran item) throws SQLException {
        ps.setInt(1, item.getIdPendaftaran());
        ps.setInt(2, item.getPertemuan());
        ps.setDate(3, Date.valueOf(item.getTanggal()));
        ps.setString(4, item.getStatus());
        if (item.getKeterangan() == null || item.getKeterangan().trim().isEmpty()) {
            ps.setNull(5, Types.VARCHAR);
        } else {
            ps.setString(5, item.getKeterangan().trim());
        }
    }

    public boolean delete(int idKehadiran) throws SQLException {
        if (idKehadiran <= 0) throw new IllegalArgumentException("ID kehadiran tidak valid.");
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "DELETE FROM kehadiran WHERE id_kehadiran=?")) {
            ps.setInt(1, idKehadiran);
            return ps.executeUpdate() > 0;
        }
    }

    /** Representasi pendaftaran yang ditampilkan pada pilihan peserta. */
    public static final class PendaftaranOption {
        private final int idPendaftaran;
        private final String nim;
        private final String namaPeserta;
        private final String namaKelas;

        public PendaftaranOption(int idPendaftaran, String nim,
                String namaPeserta, String namaKelas) {
            this.idPendaftaran = idPendaftaran;
            this.nim = nim == null ? "" : nim;
            this.namaPeserta = namaPeserta == null ? "" : namaPeserta;
            this.namaKelas = namaKelas == null ? "" : namaKelas;
        }

        public int getIdPendaftaran() { return idPendaftaran; }

        @Override
        public String toString() {
            return "ID " + idPendaftaran + " | " + nim + " - "
                    + namaPeserta + " | " + namaKelas;
        }
    }
}
