package view;

import dao.KehadiranDAO;
import dao.KehadiranDAO.PendaftaranOption;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerDateModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import model.Kehadiran;

/** Modul CRUD kehadiran peserta pada setiap pertemuan kelas. */
public class KehadiranFrame extends JFrame {
    private final KehadiranDAO dao = new KehadiranDAO();

    private JComboBox<PendaftaranOption> cmbPendaftaran;
    private JSpinner spnPertemuan;
    private JSpinner spnTanggal;
    private JComboBox<String> cmbStatus;
    private JTextArea txtKeterangan;
    private JTable tblKehadiran;
    private DefaultTableModel tableModel;
    private JButton btnSimpan;
    private JButton btnUbah;
    private JButton btnHapus;
    private JButton btnReset;
    private JButton btnMuat;
    private JLabel lblStatus;
    private int selectedId = -1;

    private static final Color NAVY = MasterFormSupport.NAVY;
    private static final Color TEAL = MasterFormSupport.TEAL;
    private static final Color INK = MasterFormSupport.INK;
    private static final Color MUTED = MasterFormSupport.MUTED;
    private static final Color LINE = MasterFormSupport.LINE;

    public KehadiranFrame() {
        setTitle("Kehadiran - SIKURSUS Desktop");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 680));
        setSize(1280, 780);
        setLocationRelativeTo(null);
        buildInterface();
        loadPendaftaran();
        loadTable();
        clearForm();
    }

    private void buildInterface() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(MasterFormSupport.BG);

        JPanel header = new JPanel(new GridBagLayout());
        header.setBackground(NAVY);
        MasterFormSupport.styleHeader(header);
        JLabel title = new JLabel("MODUL KEHADIRAN");
        title.setForeground(Color.WHITE);
        title.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 22));
        JLabel subtitle = new JLabel(
                "Pencatatan kehadiran peserta berdasarkan pendaftaran dan pertemuan kelas");
        subtitle.setForeground(new Color(205, 226, 226));
        subtitle.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 12));
        MasterFormSupport.add(header, title, 0, 0, 1, 0,
                GridBagConstraints.HORIZONTAL, new Insets(0, 0, 5, 0));
        MasterFormSupport.add(header, subtitle, 0, 1, 1, 0,
                GridBagConstraints.HORIZONTAL, new Insets(0, 0, 0, 0));
        root.add(header, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(14, 14));
        content.setBackground(MasterFormSupport.BG);
        content.setBorder(BorderFactory.createEmptyBorder(16, 16, 12, 16));

        JPanel formCard = MasterFormSupport.panel(Color.WHITE);
        MasterFormSupport.styleCard(formCard);
        formCard.setPreferredSize(new Dimension(365, 10));
        JLabel formTitle = MasterFormSupport.label("FORM INPUT KEHADIRAN", true);
        formTitle.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 14));
        MasterFormSupport.add(formCard, formTitle, 0, 0, 1, 0,
                GridBagConstraints.HORIZONTAL, new Insets(0, 0, 12, 0));

        cmbPendaftaran = new JComboBox<PendaftaranOption>();
        MasterFormSupport.styleCombo(cmbPendaftaran);
        cmbPendaftaran.setPreferredSize(new Dimension(310, 36));
        spnPertemuan = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
        spnPertemuan.setPreferredSize(new Dimension(310, 36));
        spnTanggal = new JSpinner(new SpinnerDateModel(new Date(), null, null,
                java.util.Calendar.DAY_OF_MONTH));
        spnTanggal.setEditor(new JSpinner.DateEditor(spnTanggal, "dd-MM-yyyy"));
        spnTanggal.setPreferredSize(new Dimension(310, 36));
        cmbStatus = new JComboBox<String>(new String[]{"Hadir", "Izin", "Sakit", "Alpa"});
        MasterFormSupport.styleCombo(cmbStatus);
        cmbStatus.setPreferredSize(new Dimension(310, 36));
        txtKeterangan = new JTextArea(3, 20);
        txtKeterangan.setLineWrap(true);
        txtKeterangan.setWrapStyleWord(true);
        txtKeterangan.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 12));
        txtKeterangan.setForeground(INK);
        txtKeterangan.setBorder(BorderFactory.createEmptyBorder(7, 8, 7, 8));
        JScrollPane scrollKeterangan = new JScrollPane(txtKeterangan);
        scrollKeterangan.setPreferredSize(new Dimension(310, 78));
        scrollKeterangan.setBorder(BorderFactory.createLineBorder(LINE));

        addFormRow(formCard, "Peserta / Pendaftaran", cmbPendaftaran, 1);
        addFormRow(formCard, "Pertemuan ke-", spnPertemuan, 2);
        addFormRow(formCard, "Tanggal", spnTanggal, 3);
        addFormRow(formCard, "Status Kehadiran", cmbStatus, 4);
        addFormRow(formCard, "Keterangan", scrollKeterangan, 5);

        JPanel buttonPanel = new JPanel(new GridBagLayout());
        buttonPanel.setOpaque(false);
        btnSimpan = MasterFormSupport.button("SIMPAN", TEAL, Color.WHITE);
        btnUbah = MasterFormSupport.button("UBAH", new Color(45, 107, 132), Color.WHITE);
        btnHapus = MasterFormSupport.button("HAPUS", new Color(181, 72, 72), Color.WHITE);
        btnReset = MasterFormSupport.button("RESET", new Color(228, 239, 240), INK);
        btnMuat = MasterFormSupport.button("MUAT ULANG", new Color(228, 239, 240), INK);
        btnSimpan.setPreferredSize(new Dimension(145, 38));
        btnUbah.setPreferredSize(new Dimension(145, 38));
        btnHapus.setPreferredSize(new Dimension(145, 38));
        btnReset.setPreferredSize(new Dimension(145, 38));
        btnMuat.setPreferredSize(new Dimension(145, 38));
        MasterFormSupport.add(buttonPanel, btnSimpan, 0, 0, 1, 0,
                GridBagConstraints.HORIZONTAL, new Insets(0, 0, 8, 7));
        MasterFormSupport.add(buttonPanel, btnUbah, 1, 0, 1, 0,
                GridBagConstraints.HORIZONTAL, new Insets(0, 0, 8, 0));
        MasterFormSupport.add(buttonPanel, btnHapus, 0, 1, 1, 0,
                GridBagConstraints.HORIZONTAL, new Insets(0, 0, 8, 7));
        MasterFormSupport.add(buttonPanel, btnReset, 1, 1, 1, 0,
                GridBagConstraints.HORIZONTAL, new Insets(0, 0, 8, 0));
        MasterFormSupport.add(buttonPanel, btnMuat, 0, 2, 2, 0,
                GridBagConstraints.HORIZONTAL, new Insets(0, 0, 0, 0));
        MasterFormSupport.add(formCard, buttonPanel, 0, 11, 1, 0,
                GridBagConstraints.HORIZONTAL, new Insets(15, 0, 0, 0));

        JPanel tableCard = MasterFormSupport.panel(Color.WHITE);
        MasterFormSupport.styleCard(tableCard);
        JLabel tableTitle = MasterFormSupport.label("DAFTAR KEHADIRAN", true);
        tableTitle.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 14));
        MasterFormSupport.add(tableCard, tableTitle, 0, 0, 1, 0,
                GridBagConstraints.HORIZONTAL, new Insets(0, 0, 10, 0));

        tableModel = new DefaultTableModel(new Object[]{
            "ID", "ID Pendaftaran", "NIM", "Nama Peserta", "Kelas",
            "Pertemuan", "Tanggal", "Status", "Keterangan"
        }, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tblKehadiran = new JTable(tableModel);
        MasterFormSupport.styleTable(tblKehadiran);
        tblKehadiran.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblKehadiran.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] widths = {48, 95, 95, 165, 145, 82, 100, 85, 210};
        for (int i = 0; i < widths.length; i++) {
            tblKehadiran.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        JScrollPane scrollTable = new JScrollPane(tblKehadiran);
        MasterFormSupport.styleScroll(scrollTable);
        MasterFormSupport.add(tableCard, scrollTable, 0, 1, 1, 1,
                GridBagConstraints.BOTH, new Insets(0, 0, 8, 0));
        lblStatus = MasterFormSupport.label("Siap memuat data kehadiran.", false);
        MasterFormSupport.add(tableCard, lblStatus, 0, 2, 1, 0,
                GridBagConstraints.HORIZONTAL, new Insets(3, 0, 0, 0));

        content.add(formCard, BorderLayout.WEST);
        content.add(tableCard, BorderLayout.CENTER);
        root.add(content, BorderLayout.CENTER);
        setContentPane(root);

        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnReset.addActionListener(e -> clearForm());
        btnMuat.addActionListener(e -> {
            loadPendaftaran();
            loadTable();
        });
        tblKehadiran.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) selectTableRow();
        });
    }

    private void addFormRow(JPanel parent, String caption,
            java.awt.Component component, int row) {
        JLabel label = MasterFormSupport.label(caption, true);
        MasterFormSupport.add(parent, label, 0, row * 2 - 1, 1, 0,
                GridBagConstraints.HORIZONTAL, new Insets(0, 0, 5, 0));
        MasterFormSupport.add(parent, component, 0, row * 2, 1, 0,
                GridBagConstraints.HORIZONTAL, new Insets(0, 0, 10, 0));
    }

    private void loadPendaftaran() {
        int previousId = getSelectedPendaftaranId();
        cmbPendaftaran.removeAllItems();
        try {
            List<PendaftaranOption> options = dao.findPendaftaranOptions();
            for (PendaftaranOption option : options) cmbPendaftaran.addItem(option);
            if (previousId > 0) selectPendaftaran(previousId);
            if (cmbPendaftaran.getSelectedIndex() < 0 && cmbPendaftaran.getItemCount() > 0) {
                cmbPendaftaran.setSelectedIndex(0);
            }
            if (options.isEmpty()) {
                lblStatus.setText("Belum ada pendaftaran. Tambahkan pendaftaran sebelum mencatat kehadiran.");
            }
        } catch (SQLException ex) {
            showDatabaseError("Gagal memuat pilihan pendaftaran.", ex);
        }
    }

    private void loadTable() {
        tableModel.setRowCount(0);
        try {
            List<Object[]> rows = dao.findAll();
            for (Object[] row : rows) tableModel.addRow(row);
            lblStatus.setText(rows.size() + " catatan kehadiran dimuat. Klik judul kolom untuk sorting.");
        } catch (SQLException ex) {
            lblStatus.setText("Gagal memuat data kehadiran.");
            showDatabaseError("Pastikan migrasi database UAS III sudah dijalankan.", ex);
        }
    }

    private void simpan() {
        try {
            Kehadiran item = readForm(0);
            if (dao.insert(item)) {
                JOptionPane.showMessageDialog(this, "Data kehadiran berhasil disimpan.",
                        "Simpan Kehadiran", JOptionPane.INFORMATION_MESSAGE);
                loadTable();
                clearForm();
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Validasi Data", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            showSaveError(ex);
        }
    }

    private void ubah() {
        if (selectedId <= 0) {
            JOptionPane.showMessageDialog(this, "Pilih satu catatan kehadiran pada tabel.",
                    "Pilih Data", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Kehadiran item = readForm(selectedId);
            if (dao.update(item)) {
                JOptionPane.showMessageDialog(this, "Data kehadiran berhasil diperbarui.",
                        "Ubah Kehadiran", JOptionPane.INFORMATION_MESSAGE);
                loadTable();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Data kehadiran tidak ditemukan.",
                        "Ubah Kehadiran", JOptionPane.WARNING_MESSAGE);
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Validasi Data", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            showSaveError(ex);
        }
    }

    private void hapus() {
        if (selectedId <= 0) {
            JOptionPane.showMessageDialog(this, "Pilih satu catatan kehadiran pada tabel.",
                    "Pilih Data", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Hapus catatan kehadiran yang dipilih?", "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            if (dao.delete(selectedId)) {
                JOptionPane.showMessageDialog(this, "Data kehadiran berhasil dihapus.",
                        "Hapus Kehadiran", JOptionPane.INFORMATION_MESSAGE);
                loadTable();
                clearForm();
            }
        } catch (SQLException ex) {
            showDatabaseError("Gagal menghapus data kehadiran.", ex);
        }
    }

    private Kehadiran readForm(int id) {
        PendaftaranOption option = (PendaftaranOption) cmbPendaftaran.getSelectedItem();
        if (option == null) {
            throw new IllegalArgumentException("Belum ada pendaftaran yang dapat dipilih.");
        }
        int meeting = ((Number) spnPertemuan.getValue()).intValue();
        Date selectedDate = (Date) spnTanggal.getValue();
        LocalDate date = selectedDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        return new Kehadiran(id, option.getIdPendaftaran(), meeting, date,
                (String) cmbStatus.getSelectedItem(), txtKeterangan.getText());
    }

    private void selectTableRow() {
        int viewRow = tblKehadiran.getSelectedRow();
        if (viewRow < 0) return;
        int modelRow = tblKehadiran.convertRowIndexToModel(viewRow);
        selectedId = ((Number) tableModel.getValueAt(modelRow, 0)).intValue();
        int idPendaftaran = ((Number) tableModel.getValueAt(modelRow, 1)).intValue();
        selectPendaftaran(idPendaftaran);
        spnPertemuan.setValue(((Number) tableModel.getValueAt(modelRow, 5)).intValue());
        java.sql.Date sqlDate = (java.sql.Date) tableModel.getValueAt(modelRow, 6);
        spnTanggal.setValue(Date.from(sqlDate.toLocalDate()
                .atStartOfDay(ZoneId.systemDefault()).toInstant()));
        cmbStatus.setSelectedItem(String.valueOf(tableModel.getValueAt(modelRow, 7)));
        Object description = tableModel.getValueAt(modelRow, 8);
        txtKeterangan.setText(description == null ? "" : String.valueOf(description));
    }

    private void selectPendaftaran(int id) {
        for (int i = 0; i < cmbPendaftaran.getItemCount(); i++) {
            PendaftaranOption option = cmbPendaftaran.getItemAt(i);
            if (option.getIdPendaftaran() == id) {
                cmbPendaftaran.setSelectedIndex(i);
                return;
            }
        }
    }

    private int getSelectedPendaftaranId() {
        PendaftaranOption option = (PendaftaranOption) cmbPendaftaran.getSelectedItem();
        return option == null ? -1 : option.getIdPendaftaran();
    }

    private void clearForm() {
        selectedId = -1;
        tblKehadiran.clearSelection();
        if (cmbPendaftaran.getItemCount() > 0 && cmbPendaftaran.getSelectedIndex() < 0) {
            cmbPendaftaran.setSelectedIndex(0);
        }
        spnPertemuan.setValue(Integer.valueOf(1));
        spnTanggal.setValue(new Date());
        cmbStatus.setSelectedItem("Hadir");
        txtKeterangan.setText("");
    }

    private void showSaveError(SQLException ex) {
        String message = ex.getMessage() == null ? "" : ex.getMessage();
        if ("23000".equals(ex.getSQLState()) || message.toLowerCase().contains("duplicate")) {
            JOptionPane.showMessageDialog(this,
                    "Kehadiran untuk peserta dan nomor pertemuan tersebut sudah tercatat.",
                    "Data Duplikat", JOptionPane.WARNING_MESSAGE);
        } else {
            showDatabaseError("Gagal menyimpan data kehadiran.", ex);
        }
    }

    private void showDatabaseError(String title, SQLException ex) {
        JOptionPane.showMessageDialog(this, title + "\n\n" + ex.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
    }
}
