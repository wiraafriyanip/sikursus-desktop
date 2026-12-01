package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.Arrays;
import model.UserProfile;
import util.PasswordUtil;

/** Seluruh akses database untuk fitur profil dan keamanan akun. */
public class UserProfileDAO {

    /**
     * Menambahkan kolom profil secara idempoten agar database project lama
     * dapat langsung digunakan tanpa mengubah tabel atau fitur yang sudah ada.
     */
    public void ensureProfileSchema() throws SQLException {
        try (Connection conn = Database.getConnection()) {
            addColumnIfMissing(conn, "nama_lengkap",
                    "ALTER TABLE users ADD COLUMN nama_lengkap VARCHAR(120) NULL");
            addColumnIfMissing(conn, "email",
                    "ALTER TABLE users ADD COLUMN email VARCHAR(150) NULL");
            addColumnIfMissing(conn, "no_hp",
                    "ALTER TABLE users ADD COLUMN no_hp VARCHAR(25) NULL");
            addColumnIfMissing(conn, "foto_profil",
                    "ALTER TABLE users ADD COLUMN foto_profil LONGBLOB NULL");

            try (Statement st = conn.createStatement()) {
                st.executeUpdate("UPDATE users SET nama_lengkap = username "
                        + "WHERE nama_lengkap IS NULL OR TRIM(nama_lengkap) = ''");
            }
        }
    }

    private void addColumnIfMissing(Connection conn, String columnName,
            String alterSql) throws SQLException {
        String checkSql = "SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS "
                + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'users' "
                + "AND COLUMN_NAME = ?";
        boolean exists;
        try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
            ps.setString(1, columnName);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                exists = rs.getInt(1) > 0;
            }
        }
        if (!exists) {
            try (Statement st = conn.createStatement()) {
                st.executeUpdate(alterSql);
            }
        }
    }

    public UserProfile findByUserId(int idUser) throws SQLException {
        ensureProfileSchema();
        String sql = "SELECT id_user, username, role, aktif, nama_lengkap, "
                + "email, no_hp, foto_profil FROM users WHERE id_user = ? LIMIT 1";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return new UserProfile(
                        rs.getInt("id_user"),
                        rs.getString("username"),
                        rs.getString("role"),
                        rs.getBoolean("aktif"),
                        rs.getString("nama_lengkap"),
                        rs.getString("email"),
                        rs.getString("no_hp"),
                        rs.getBytes("foto_profil"));
            }
        }
    }

    public boolean updateProfile(int idUser, String username, String namaLengkap,
            String email, String noHp, byte[] fotoProfil) throws SQLException {
        ensureProfileSchema();
        String sql = "UPDATE users SET username = ?, nama_lengkap = ?, "
                + "email = ?, no_hp = ?, foto_profil = ? WHERE id_user = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, namaLengkap);
            setNullableString(ps, 3, email);
            setNullableString(ps, 4, noHp);
            if (fotoProfil == null || fotoProfil.length == 0) {
                ps.setNull(5, Types.BLOB);
            } else {
                ps.setBytes(5, fotoProfil);
            }
            ps.setInt(6, idUser);
            return ps.executeUpdate() == 1;
        }
    }

    private void setNullableString(PreparedStatement ps, int index, String value)
            throws SQLException {
        if (value == null || value.trim().isEmpty()) {
            ps.setNull(index, Types.VARCHAR);
        } else {
            ps.setString(index, value.trim());
        }
    }

    /**
     * Mengganti password setelah memverifikasi password lama.
     * Password baru selalu disimpan menggunakan format PBKDF2 project.
     */
    public boolean changePassword(int idUser, char[] oldPassword,
            char[] newPassword) throws SQLException {
        if (oldPassword == null || oldPassword.length == 0) {
            throw new IllegalArgumentException("Password lama wajib diisi.");
        }
        if (newPassword == null || newPassword.length == 0) {
            throw new IllegalArgumentException("Password baru wajib diisi.");
        }
        if (Arrays.equals(oldPassword, newPassword)) {
            throw new IllegalArgumentException(
                    "Password baru tidak boleh sama dengan password lama.");
        }

        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String currentHash = null;
                String selectSql = "SELECT password_hash FROM users "
                        + "WHERE id_user = ? AND aktif = 1 FOR UPDATE";
                try (PreparedStatement ps = conn.prepareStatement(selectSql)) {
                    ps.setInt(1, idUser);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) currentHash = rs.getString("password_hash");
                    }
                }

                if (!PasswordUtil.verify(oldPassword, currentHash)) {
                    conn.rollback();
                    return false;
                }

                String newHash = PasswordUtil.hash(newPassword);
                String updateSql = "UPDATE users SET password_hash = ? "
                        + "WHERE id_user = ? AND aktif = 1";
                try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                    ps.setString(1, newHash);
                    ps.setInt(2, idUser);
                    int updated = ps.executeUpdate();
                    if (updated != 1) {
                        conn.rollback();
                        return false;
                    }
                }

                conn.commit();
                return true;
            } catch (SQLException | RuntimeException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }
}
