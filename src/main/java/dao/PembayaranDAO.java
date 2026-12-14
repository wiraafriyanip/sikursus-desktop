package dao;

import config.Database;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Mengambil daftar transaksi pembayaran beserta data peserta, kelas, dan kursus. */
public final class PembayaranDAO {
    private static final String SQL =
            "SELECT pb.id_pembayaran, pb.tanggal_bayar, ps.nim, "
            + "ps.nama AS nama_peserta, krs.nama_kursus, kls.nama_kelas, "
            + "pb.nominal, pb.metode, pb.status AS status_pembayaran "
            + "FROM pembayaran pb "
            + "INNER JOIN pendaftaran p ON pb.id_pendaftaran = p.id_pendaftaran "
            + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
            + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas "
            + "INNER JOIN kursus krs ON kls.id_kursus = krs.id_kursus "
            + "ORDER BY pb.id_pembayaran DESC";

    private static final NumberFormat RUPIAH =
            NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    public List<Object[]> findAll() throws SQLException {
        List<Object[]> rows = new ArrayList<Object[]>();

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                BigDecimal nominal = result.getBigDecimal("nominal");
                rows.add(new Object[]{
                    Integer.valueOf(result.getInt("id_pembayaran")),
                    result.getDate("tanggal_bayar"),
                    result.getString("nim"),
                    result.getString("nama_peserta"),
                    result.getString("nama_kursus"),
                    result.getString("nama_kelas"),
                    nominal == null ? "Rp0" : RUPIAH.format(nominal),
                    result.getString("metode"),
                    result.getString("status_pembayaran")
                });
            }
        }

        return rows;
    }
}
