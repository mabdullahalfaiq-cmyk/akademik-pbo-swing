package akademikpbo;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;

public class MainFrame extends JFrame {

    private static final Color BG_APP = new Color(241, 245, 249);
    private static final Color BG_CARD = Color.WHITE;
    private static final Color BORDER_SUBTLE = new Color(226, 232, 240);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color TEXT_DARK = new Color(15, 23, 42);
    private static final Color ACCENT_BLUE = new Color(37, 99, 235);

    private final MataKuliahDAO mkDAO = new MataKuliahDAO();
    private final TugasDAO tugasDAO = new TugasDAO();
    private final KalkulatorIPK kalkulator = new KalkulatorIPK();

    private JLabel lblIpk;
    private JLabel lblTotalSks;
    private JLabel lblTargetIpk;
    private JLabel lblTugasTerdekat;
    private JLabel lblStatusDb;

    private DefaultTableModel modelDashboardTugas;
    private JTable tblDashboardTugas;

    private JTextField txtSimTarget;
    private JTextField txtSimSks;
    private JLabel lblSimHasil;

    private DefaultTableModel modelMK;
    private JTable tblMK;
    private JTextField txtKodeMK;
    private JTextField txtNamaMK;
    private JTextField txtSksMK;
    private JTextField txtSemesterMK;
    private JTextField txtNilaiMK;
    private JComboBox<String> cmbTargetHuruf;

    private DefaultTableModel modelTugas;
    private JTable tblTugas;
    private JComboBox<MataKuliahItem> cmbMK;
    private JComboBox<String> cmbTipe;
    private JTextField txtJudulTugas;
    private JTextField txtDeadline;
    private JComboBox<String> cmbStatus;
    private JTextField txtCatatanTim;

    private static class MataKuliahItem {
        final int id;
        final String label;

        MataKuliahItem(int id, String label) {
            this.id = id;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private static class BadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
            String text = value == null ? "" : value.toString().trim().toUpperCase();
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setFont(label.getFont().deriveFont(Font.BOLD, 11f));
            label.setOpaque(true);

            if (isSelected) {
                label.setBackground(table.getSelectionBackground());
                label.setForeground(table.getSelectionForeground());
                label.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
                return label;
            }

            Color bg;
            Color fg;
            switch (text) {
                case "SELESAI":
                    bg = new Color(220, 252, 231);
                    fg = new Color(22, 101, 52);
                    break;
                case "PROSES":
                    bg = new Color(254, 243, 199);
                    fg = new Color(146, 64, 14);
                    break;
                case "KELOMPOK":
                    bg = new Color(219, 234, 254);
                    fg = new Color(29, 78, 216);
                    break;
                case "INDIVIDU":
                    bg = new Color(224, 231, 255);
                    fg = new Color(55, 48, 163);
                    break;
                default:
                    bg = new Color(241, 245, 249);
                    fg = new Color(71, 85, 105);
                    break;
            }

            label.setBackground(bg);
            label.setForeground(fg);
            label.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createEmptyBorder(4, 10, 4, 10),
                    BorderFactory.createLineBorder(bg, 1)
            ));
            return label;
        }
    }

    public MainFrame() {
        setTitle("Akademik PBO - Academic Planner & Kalkulator IPK");
        setSize(1180, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_APP);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(BG_CARD);
        tabs.addTab("Dashboard & IPK", buatTabDashboard());
        tabs.addTab("Mata Kuliah", buatTabMataKuliah());
        tabs.addTab("Tugas & Jadwal", buatTabTugas());

        setLayout(new BorderLayout());
        add(tabs, BorderLayout.CENTER);

        lblStatusDb = new JLabel("Terhubung ke Database MySQL (localhost:3306/akademik_pbo)");
        lblStatusDb.setOpaque(true);
        lblStatusDb.setBackground(BG_CARD);
        lblStatusDb.setForeground(TEXT_MUTED);
        lblStatusDb.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_SUBTLE),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)
        ));
        add(lblStatusDb, BorderLayout.SOUTH);

        muatSemuaData();
    }

    private JPanel buatTabDashboard() {
        JPanel root = new JPanel(new BorderLayout(14, 14));
        root.setBackground(BG_APP);
        root.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel cards = new JPanel(new GridLayout(1, 4, 14, 0));
        cards.setOpaque(false);
        lblIpk = buatKartu(cards, "IPK Sementara", "0,00", ACCENT_BLUE);
        lblTotalSks = buatKartu(cards, "Total SKS Terambil", "0 SKS", TEXT_DARK);
        lblTargetIpk = buatKartu(cards, "Target IPK", "3.80", new Color(22, 163, 74));
        lblTugasTerdekat = buatKartu(cards, "Tugas Terdekat", "0 Tugas", new Color(217, 119, 6));
        root.add(cards, BorderLayout.NORTH);

        JPanel tengah = new JPanel(new BorderLayout(14, 0));
        tengah.setOpaque(false);

        JPanel panelKiri = new JPanel(new BorderLayout(10, 10));
        panelKiri.setBackground(BG_CARD);
        panelKiri.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SUBTLE),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)
        ));

        JPanel headerKiri = new JPanel(new BorderLayout());
        headerKiri.setOpaque(false);
        JLabel lblJudulKiri = new JLabel("Daftar Tugas & Deadline Terdekat");
        lblJudulKiri.setFont(lblJudulKiri.getFont().deriveFont(Font.BOLD, 15f));
        lblJudulKiri.setForeground(TEXT_DARK);
        headerKiri.add(lblJudulKiri, BorderLayout.WEST);

        JPanel aksiKiri = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        aksiKiri.setOpaque(false);
        JButton btnRefresh = new JButton("Refresh");
        JButton btnSelesai = new JButton("Tandai Selesai");
        JButton btnHapusDash = new JButton("Hapus");
        gayaTombolUtama(btnSelesai);
        aksiKiri.add(btnRefresh);
        aksiKiri.add(btnSelesai);
        aksiKiri.add(btnHapusDash);
        headerKiri.add(aksiKiri, BorderLayout.EAST);
        panelKiri.add(headerKiri, BorderLayout.NORTH);

        modelDashboardTugas = new DefaultTableModel(
                new Object[]{"ID", "Mata Kuliah", "Judul Tugas", "Tipe", "Deadline", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblDashboardTugas = new JTable(modelDashboardTugas);
        tblDashboardTugas.getColumnModel().getColumn(3).setCellRenderer(new BadgeRenderer());
        tblDashboardTugas.getColumnModel().getColumn(5).setCellRenderer(new BadgeRenderer());
        aturLebarKolom(tblDashboardTugas, 55, 220, 230, 110, 115, 105);

        JScrollPane scrollDash = new JScrollPane(tblDashboardTugas);
        scrollDash.setBorder(BorderFactory.createLineBorder(BORDER_SUBTLE));
        panelKiri.add(scrollDash, BorderLayout.CENTER);
        tengah.add(panelKiri, BorderLayout.CENTER);

        JPanel panelKanan = new JPanel();
        panelKanan.setLayout(new BoxLayout(panelKanan, BoxLayout.Y_AXIS));
        panelKanan.setBackground(BG_CARD);
        panelKanan.setPreferredSize(new Dimension(300, 0));
        panelKanan.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SUBTLE),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));

        JLabel lblJudulKanan = new JLabel("Kalkulator & Simulasi IPK");
        lblJudulKanan.setFont(lblJudulKanan.getFont().deriveFont(Font.BOLD, 15f));
        lblJudulKanan.setForeground(TEXT_DARK);
        lblJudulKanan.setAlignmentX(LEFT_ALIGNMENT);

        Dimension inputSize = new Dimension(Integer.MAX_VALUE, 34);
        txtSimTarget = new JTextField("3.80");
        txtSimTarget.setMaximumSize(inputSize);
        txtSimTarget.setAlignmentX(LEFT_ALIGNMENT);

        txtSimSks = new JTextField("21");
        txtSimSks.setMaximumSize(inputSize);
        txtSimSks.setAlignmentX(LEFT_ALIGNMENT);

        JButton btnHitung = new JButton("Hitung Simulasi Nilai");
        btnHitung.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnHitung.setAlignmentX(LEFT_ALIGNMENT);
        gayaTombolUtama(btnHitung);

        lblSimHasil = new JLabel("<html><div style='color:#64748B;'><b>Nilai Rata-Rata Dibutuhkan:</b><br>-</div></html>");
        lblSimHasil.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblTargetField = new JLabel("Target IPK yang Diinginkan:");
        lblTargetField.setForeground(TEXT_MUTED);
        lblTargetField.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblSksField = new JLabel("SKS Semester Ini:");
        lblSksField.setForeground(TEXT_MUTED);
        lblSksField.setAlignmentX(LEFT_ALIGNMENT);

        panelKanan.add(lblJudulKanan);
        panelKanan.add(Box.createVerticalStrut(14));
        panelKanan.add(lblTargetField);
        panelKanan.add(Box.createVerticalStrut(4));
        panelKanan.add(txtSimTarget);
        panelKanan.add(Box.createVerticalStrut(12));
        panelKanan.add(lblSksField);
        panelKanan.add(Box.createVerticalStrut(4));
        panelKanan.add(txtSimSks);
        panelKanan.add(Box.createVerticalStrut(14));
        panelKanan.add(btnHitung);
        panelKanan.add(Box.createVerticalStrut(16));
        panelKanan.add(lblSimHasil);

        tengah.add(panelKanan, BorderLayout.EAST);
        root.add(tengah, BorderLayout.CENTER);

        btnRefresh.addActionListener(e -> muatSemuaData());
        btnSelesai.addActionListener(e -> tandaiTugasSelesai());
        btnHapusDash.addActionListener(e -> hapusTugasTerpilih(tblDashboardTugas, modelDashboardTugas));
        btnHitung.addActionListener(e -> hitungSimulasiTarget());

        return root;
    }

    private JLabel buatKartu(JPanel parent, String judul, String nilai, Color warnaAngka) {
        JPanel card = new JPanel(new BorderLayout(6, 6));
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SUBTLE),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));
        JLabel lblJudul = new JLabel(judul);
        lblJudul.setForeground(TEXT_MUTED);
        lblJudul.setFont(lblJudul.getFont().deriveFont(Font.PLAIN, 12.5f));

        JLabel lblNilai = new JLabel(nilai, SwingConstants.LEFT);
        lblNilai.setForeground(warnaAngka);
        lblNilai.setFont(lblNilai.getFont().deriveFont(Font.BOLD, 25f));

        card.add(lblJudul, BorderLayout.NORTH);
        card.add(lblNilai, BorderLayout.CENTER);
        parent.add(card);
        return lblNilai;
    }

    private void gayaTombolUtama(JButton button) {
        button.setBackground(ACCENT_BLUE);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.putClientProperty("JButton.buttonType", "roundRect");
    }

    private void aturLebarKolom(JTable table, int... widths) {
        table.setRowHeight(30);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        TableColumnModel cols = table.getColumnModel();
        for (int i = 0; i < widths.length && i < cols.getColumnCount(); i++) {
            cols.getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    private JPanel buatTabMataKuliah() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(BG_APP);
        root.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel atas = new JPanel(new BorderLayout(10, 10));
        atas.setBackground(BG_CARD);
        atas.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SUBTLE),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)
        ));

        JPanel form = new JPanel(new GridLayout(2, 6, 10, 6));
        form.setOpaque(false);
        txtKodeMK = new JTextField();
        txtNamaMK = new JTextField();
        txtSksMK = new JTextField("3");
        txtSemesterMK = new JTextField("3");
        txtNilaiMK = new JTextField();
        cmbTargetHuruf = new JComboBox<>(new String[]{"A", "A-", "B+", "B", "B-", "C+", "C", "D"});

        form.add(new JLabel("Kode"));
        form.add(new JLabel("Nama Mata Kuliah"));
        form.add(new JLabel("SKS"));
        form.add(new JLabel("Semester"));
        form.add(new JLabel("Nilai (0-4)"));
        form.add(new JLabel("Target"));
        form.add(txtKodeMK);
        form.add(txtNamaMK);
        form.add(txtSksMK);
        form.add(txtSemesterMK);
        form.add(txtNilaiMK);
        form.add(cmbTargetHuruf);

        JPanel tombolMK = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        tombolMK.setOpaque(false);
        JButton btnTambahMK = new JButton("+ Tambah MK");
        JButton btnHapusMK = new JButton("Hapus MK");
        gayaTombolUtama(btnTambahMK);
        tombolMK.add(btnTambahMK);
        tombolMK.add(btnHapusMK);

        atas.add(form, BorderLayout.CENTER);
        atas.add(tombolMK, BorderLayout.SOUTH);
        root.add(atas, BorderLayout.NORTH);

        modelMK = new DefaultTableModel(
                new Object[]{"ID", "Kode", "Nama Mata Kuliah", "SKS", "Semester", "Nilai", "Target"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblMK = new JTable(modelMK);
        aturLebarKolom(tblMK, 55, 95, 280, 65, 80, 80, 80);

        JPanel panelTabel = new JPanel(new BorderLayout());
        panelTabel.setBackground(BG_CARD);
        panelTabel.setBorder(BorderFactory.createLineBorder(BORDER_SUBTLE));
        panelTabel.add(new JScrollPane(tblMK), BorderLayout.CENTER);
        root.add(panelTabel, BorderLayout.CENTER);

        btnTambahMK.addActionListener(e -> tambahMataKuliah());
        btnHapusMK.addActionListener(e -> hapusMataKuliah());

        return root;
    }

    private JPanel buatTabTugas() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(BG_APP);
        root.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel panelForm = new JPanel(new BorderLayout());
        panelForm.setBackground(BG_CARD);
        panelForm.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SUBTLE),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)
        ));

        JPanel form = new JPanel(new GridLayout(2, 7, 8, 6));
        form.setOpaque(false);
        cmbMK = new JComboBox<>();
        cmbTipe = new JComboBox<>(new String[]{"INDIVIDU", "KELOMPOK"});
        txtJudulTugas = new JTextField();
        txtDeadline = new JTextField("2026-12-31");
        cmbStatus = new JComboBox<>(new String[]{"BELUM", "PROSES", "SELESAI"});
        txtCatatanTim = new JTextField();
        JButton btnSimpanTugas = new JButton("+ Simpan Tugas");
        gayaTombolUtama(btnSimpanTugas);

        form.add(new JLabel("Mata Kuliah"));
        form.add(new JLabel("Tipe"));
        form.add(new JLabel("Judul"));
        form.add(new JLabel("Deadline (YYYY-MM-DD)"));
        form.add(new JLabel("Status"));
        form.add(new JLabel("Catatan Tim"));
        form.add(new JLabel("Aksi"));

        form.add(cmbMK);
        form.add(cmbTipe);
        form.add(txtJudulTugas);
        form.add(txtDeadline);
        form.add(cmbStatus);
        form.add(txtCatatanTim);
        form.add(btnSimpanTugas);

        panelForm.add(form, BorderLayout.CENTER);
        root.add(panelForm, BorderLayout.NORTH);

        modelTugas = new DefaultTableModel(
                new Object[]{"ID", "Mata Kuliah", "Judul Tugas", "Tipe", "Deadline", "Status", "Catatan Tim"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblTugas = new JTable(modelTugas);
        tblTugas.getColumnModel().getColumn(3).setCellRenderer(new BadgeRenderer());
        tblTugas.getColumnModel().getColumn(5).setCellRenderer(new BadgeRenderer());
        aturLebarKolom(tblTugas, 55, 210, 220, 105, 115, 105, 190);

        JPanel panelTabel = new JPanel(new BorderLayout());
        panelTabel.setBackground(BG_CARD);
        panelTabel.setBorder(BorderFactory.createLineBorder(BORDER_SUBTLE));
        panelTabel.add(new JScrollPane(tblTugas), BorderLayout.CENTER);
        root.add(panelTabel, BorderLayout.CENTER);

        btnSimpanTugas.addActionListener(e -> tambahTugas());

        return root;
    }

    private void muatSemuaData() {
        try {
            List<MataKuliah> daftarMK = mkDAO.findAll();
            KalkulatorIPK.RingkasanIPK ringkasan = kalkulator.hitungIPK(daftarMK);

            lblIpk.setText(String.format("%.2f", ringkasan.ipk));
            lblTotalSks.setText(ringkasan.totalSks + " SKS");

            modelMK.setRowCount(0);
            cmbMK.removeAllItems();
            for (MataKuliah mk : daftarMK) {
                modelMK.addRow(new Object[]{
                        mk.getId(), mk.getKode(), mk.getNama(), mk.getSks(),
                        mk.getSemester(), mk.getNilaiAngka(), mk.getTargetHuruf()
                });
                cmbMK.addItem(new MataKuliahItem(mk.getId(), mk.getKode() + " - " + mk.getNama()));
            }
            aturLebarKolom(tblMK, 55, 95, 280, 65, 80, 80, 80);

            List<TugasDAO.TugasRow> daftarTugas = tugasDAO.findAllWithMataKuliah();
            modelDashboardTugas.setRowCount(0);
            modelTugas.setRowCount(0);
            int aktif = 0;

            for (TugasDAO.TugasRow t : daftarTugas) {
                modelDashboardTugas.addRow(new Object[]{
                        t.id, t.namaMataKuliah, t.judul, t.tipe, t.deadline, t.status
                });
                modelTugas.addRow(new Object[]{
                        t.id, t.namaMataKuliah, t.judul, t.tipe, t.deadline, t.status, t.catatanTim
                });
                if (!"SELESAI".equalsIgnoreCase(t.status)) {
                    aktif++;
                }
            }
            aturLebarKolom(tblDashboardTugas, 55, 220, 230, 110, 115, 105);
            aturLebarKolom(tblTugas, 55, 210, 220, 105, 115, 105, 190);

            lblTugasTerdekat.setText(aktif + " Tugas");
            lblStatusDb.setText("Terhubung ke Database MySQL (localhost:3306/akademik_pbo) | "
                    + daftarMK.size() + " Mata Kuliah, " + daftarTugas.size() + " Tugas");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data: " + ex.getMessage(), "Error DB", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tambahMataKuliah() {
        try {
            String kode = txtKodeMK.getText().trim();
            String nama = txtNamaMK.getText().trim();
            int sks = Integer.parseInt(txtSksMK.getText().trim());
            int semester = Integer.parseInt(txtSemesterMK.getText().trim());
            String nilaiText = txtNilaiMK.getText().trim();
            Double nilai = nilaiText.isEmpty() ? null : Double.parseDouble(nilaiText);
            String target = (String) cmbTargetHuruf.getSelectedItem();

            MataKuliah mk = new MataKuliah(0, kode, nama, sks, semester, nilai, target);
            mkDAO.insert(mk);

            txtKodeMK.setText("");
            txtNamaMK.setText("");
            txtNilaiMK.setText("");
            muatSemuaData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Input MK tidak valid: " + ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void hapusMataKuliah() {
        int row = tblMK.getSelectedRow();
        if (row < 0) return;
        int id = (int) modelMK.getValueAt(row, 0);
        try {
            mkDAO.delete(id);
            muatSemuaData();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal hapus MK: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tambahTugas() {
        MataKuliahItem mkItem = (MataKuliahItem) cmbMK.getSelectedItem();
        if (mkItem == null) {
            JOptionPane.showMessageDialog(this, "Tambahkan mata kuliah terlebih dahulu.");
            return;
        }
        try {
            String tipe = (String) cmbTipe.getSelectedItem();
            String judul = txtJudulTugas.getText().trim();
            Date deadline = Date.valueOf(txtDeadline.getText().trim());
            String status = (String) cmbStatus.getSelectedItem();
            String catatan = txtCatatanTim.getText().trim();

            tugasDAO.insert(mkItem.id, tipe, judul, deadline, status, catatan);
            txtJudulTugas.setText("");
            txtCatatanTim.setText("");
            muatSemuaData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Input tugas tidak valid: " + ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void tandaiTugasSelesai() {
        int row = tblDashboardTugas.getSelectedRow();
        if (row < 0) return;
        int id = (int) modelDashboardTugas.getValueAt(row, 0);
        try {
            tugasDAO.updateStatus(id, "SELESAI");
            muatSemuaData();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal update status: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapusTugasTerpilih(JTable table, DefaultTableModel model) {
        int row = table.getSelectedRow();
        if (row < 0) return;
        int id = (int) model.getValueAt(row, 0);
        try {
            tugasDAO.delete(id);
            muatSemuaData();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal hapus tugas: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hitungSimulasiTarget() {
        try {
            double target = Double.parseDouble(txtSimTarget.getText().trim());
            int sksSem = Integer.parseInt(txtSimSks.getText().trim());
            List<MataKuliah> daftarMK = mkDAO.findAll();
            KalkulatorIPK.RingkasanIPK ringkasan = kalkulator.hitungIPK(daftarMK);

            double butuh = kalkulator.hitungRataRataDibutuhkan(ringkasan.ipk, ringkasan.totalSks, target, sksSem);
            String huruf = kalkulator.konversiHuruf(butuh);
            lblTargetIpk.setText(String.format("%.2f", target));
            lblSimHasil.setText(String.format(
                    "<html><div style='color:#0F172A;'><b>Nilai Rata-Rata Dibutuhkan:</b><br>"
                            + "<span style='font-size:16px;color:#16A34A;'>%.2f (%s)</span></div></html>",
                    butuh, huruf
            ));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Periksa input simulasi: " + ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    public static void main(String[] args) {
        FlatLightLaf.setup();
        UIManager.put("TabbedPane.selectedBackground", Color.WHITE);
        UIManager.put("TabbedPane.underlineColor", ACCENT_BLUE);
        UIManager.put("TabbedPane.underlineHeight", 3);
        UIManager.put("TabbedPane.tabInsets", new Insets(10, 18, 10, 18));
        UIManager.put("Component.arc", 10);
        UIManager.put("Button.arc", 10);
        UIManager.put("TextComponent.arc", 8);

        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}