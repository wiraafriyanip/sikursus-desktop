package view;

import dao.PembayaranDAO;
import java.awt.Color;
import java.awt.Dimension;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import report.ReportService;

/** Halaman transaksi pembayaran untuk memilih satu pembayaran dan mencetak kuitansinya. */
public class PembayaranFrame extends javax.swing.JFrame {
    private final PembayaranDAO dao = new PembayaranDAO();
    private DefaultTableModel tableModel;

    public PembayaranFrame() {
        initComponents();
        setMinimumSize(new Dimension(1080, 590));
        setSize(1240, 680);
        setLocationRelativeTo(null);
        setupTable();
        setupActions();
        loadData();
    }

    private void setupTable() {
        tableModel = new DefaultTableModel(new Object[]{
            "ID Pembayaran", "Tanggal Bayar", "NIM", "Nama Peserta",
            "Kursus", "Kelas", "Nominal", "Metode", "Status"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblPembayaran.setModel(tableModel);
        MasterFormSupport.styleTable(tblPembayaran);
        MasterFormSupport.setFormattedNumberSort(tblPembayaran, 6);
        tblPembayaran.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblPembayaran.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);

        int[] widths = {100, 115, 95, 180, 205, 115, 135, 105, 100};
        for (int i = 0; i < widths.length; i++) {
            tblPembayaran.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        MasterFormSupport.styleScroll(scrollPembayaran);
    }

    private void setupActions() {
        btnCetakKuitansi.addActionListener(e -> cetakKuitansiTerpilih());
        btnMuatUlang.addActionListener(e -> loadData());
        getRootPane().setDefaultButton(btnCetakKuitansi);
    }

    private void loadData() {
        tableModel.setRowCount(0);
        try {
            List<Object[]> rows = dao.findAll();
            for (Object[] row : rows) {
                tableModel.addRow(row);
            }

            if (rows.isEmpty()) {
                lblStatus.setText("Belum ada transaksi pembayaran pada database.");
            } else {
                lblStatus.setText(rows.size() + " transaksi pembayaran dimuat. Pilih satu transaksi untuk mencetak kuitansi.");
            }
        } catch (SQLException ex) {
            lblStatus.setText("Gagal memuat transaksi pembayaran.");
            JOptionPane.showMessageDialog(this,
                    "Pastikan MySQL/Laragon aktif dan tabel pembayaran, pendaftaran, "
                    + "peserta, kelas, serta kursus tersedia.\n\n" + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cetakKuitansiTerpilih() {
        int selectedViewRow = tblPembayaran.getSelectedRow();
        if (selectedViewRow < 0) {
            JOptionPane.showMessageDialog(this,
                    "Pilih satu transaksi pembayaran pada tabel terlebih dahulu.",
                    "Pilih Pembayaran", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int selectedModelRow = tblPembayaran.convertRowIndexToModel(selectedViewRow);
        Object value = tableModel.getValueAt(selectedModelRow, 0);
        int idPembayaran;

        try {
            idPembayaran = Integer.parseInt(String.valueOf(value));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "ID pembayaran pada baris terpilih tidak valid.",
                    "Data Tidak Valid", JOptionPane.ERROR_MESSAGE);
            return;
        }

        ReportService.cetakKuitansiPembayaran(idPembayaran);
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        java.awt.GridBagConstraints gbc;

        pnlRoot = new javax.swing.JPanel(new java.awt.GridBagLayout());
        pnlRoot.setBackground(MasterFormSupport.BG);

        pnlHeader = new javax.swing.JPanel(new java.awt.GridBagLayout());
        pnlHeader.setBackground(MasterFormSupport.NAVY);
        MasterFormSupport.styleHeader(pnlHeader);

        lblTitle = new javax.swing.JLabel("TRANSAKSI PEMBAYARAN");
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 22));

        lblSubTitle = new javax.swing.JLabel(
                "SIKURSUS Desktop  |  Pilih transaksi untuk mencetak kuitansi pembayaran");
        lblSubTitle.setForeground(new Color(205, 226, 226));
        lblSubTitle.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 12));

        MasterFormSupport.add(pnlHeader, lblTitle, 0, 0, 1, 0,
                java.awt.GridBagConstraints.HORIZONTAL, new java.awt.Insets(0, 0, 4, 0));
        MasterFormSupport.add(pnlHeader, lblSubTitle, 0, 1, 1, 0,
                java.awt.GridBagConstraints.HORIZONTAL, new java.awt.Insets(0, 0, 0, 0));

        pnlContent = MasterFormSupport.panel(Color.WHITE);
        MasterFormSupport.styleCard(pnlContent);

        lblIntro = MasterFormSupport.label(
                "Pilih satu baris pembayaran. Kuitansi yang dicetak hanya memuat transaksi terpilih.", false);
        MasterFormSupport.add(pnlContent, lblIntro, 0, 0, 1, 0,
                java.awt.GridBagConstraints.HORIZONTAL, new java.awt.Insets(0, 0, 12, 0));

        scrollPembayaran = new javax.swing.JScrollPane();
        tblPembayaran = new javax.swing.JTable();
        scrollPembayaran.setViewportView(tblPembayaran);
        MasterFormSupport.add(pnlContent, scrollPembayaran, 0, 1, 1, 1,
                java.awt.GridBagConstraints.BOTH, new java.awt.Insets(0, 0, 12, 0));

        pnlActions = new javax.swing.JPanel(new java.awt.GridBagLayout());
        pnlActions.setOpaque(false);

        btnCetakKuitansi = MasterFormSupport.button(
                "CETAK KUITANSI", MasterFormSupport.TEAL, Color.WHITE);
        btnCetakKuitansi.setPreferredSize(new Dimension(190, 39));

        btnMuatUlang = MasterFormSupport.button(
                "MUAT ULANG", new Color(45, 107, 132), Color.WHITE);
        btnMuatUlang.setPreferredSize(new Dimension(145, 39));

        MasterFormSupport.add(pnlActions, btnCetakKuitansi, 0, 0, 0, 0,
                java.awt.GridBagConstraints.NONE, new java.awt.Insets(0, 0, 0, 10));
        MasterFormSupport.add(pnlActions, btnMuatUlang, 1, 0, 0, 0,
                java.awt.GridBagConstraints.NONE, new java.awt.Insets(0, 0, 0, 0));

        MasterFormSupport.add(pnlContent, pnlActions, 0, 2, 1, 0,
                java.awt.GridBagConstraints.HORIZONTAL, new java.awt.Insets(0, 0, 9, 0));

        lblStatus = MasterFormSupport.label("Menyiapkan data pembayaran...", false);
        MasterFormSupport.add(pnlContent, lblStatus, 0, 3, 1, 0,
                java.awt.GridBagConstraints.HORIZONTAL, new java.awt.Insets(2, 0, 0, 0));

        gbc = MasterFormSupport.gbc(0, 0, 1, 1, 1, 0,
                java.awt.GridBagConstraints.HORIZONTAL, new java.awt.Insets(0, 0, 0, 0));
        pnlRoot.add(pnlHeader, gbc);

        gbc = MasterFormSupport.gbc(0, 1, 1, 1, 1, 1,
                java.awt.GridBagConstraints.BOTH, new java.awt.Insets(14, 16, 14, 16));
        pnlRoot.add(pnlContent, gbc);

        getContentPane().setLayout(new java.awt.GridBagLayout());
        getContentPane().add(pnlRoot, MasterFormSupport.gbc(0, 0, 1, 1, 1, 1,
                java.awt.GridBagConstraints.BOTH, new java.awt.Insets(0, 0, 0, 0)));

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("SIKURSUS Desktop | Transaksi Pembayaran");
        pack();
    }

    private javax.swing.JButton btnCetakKuitansi;
    private javax.swing.JButton btnMuatUlang;
    private javax.swing.JLabel lblIntro;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblSubTitle;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlActions;
    private javax.swing.JPanel pnlContent;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlRoot;
    private javax.swing.JScrollPane scrollPembayaran;
    private javax.swing.JTable tblPembayaran;
}
