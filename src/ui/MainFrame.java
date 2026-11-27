package ui;

import dao.StudentDAO;
import db.DBConnection;
import model.Student;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.util.List;

public class MainFrame extends JFrame {

    private final StudentDAO dao = new StudentDAO();

    private final JTextField tfNim   = new JTextField(12);
    private final JTextField tfName  = new JTextField(16);
    private final JTextField tfMajor = new JTextField(14);

    // ── Komponen Tabel ───────────────────────────────────────────────────────
    private final String[] COLUMNS = {"ID", "NIM", "Name", "Major"};
    private final DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable table = new JTable(tableModel);

    // ── Status Label & Tombol ────────────────────────────────────────────────
    private final JLabel  lblStatus  = new JLabel(" ");   // "Saving..." tampil di sini
    private final JButton btnSave    = new JButton("Save");
    private final JButton btnUpdate  = new JButton("Update");
    private final JButton btnDelete  = new JButton("Delete");
    private final JButton btnRefresh = new JButton("Refresh");

    // ID baris yang sedang dipilih (untuk update & delete)
    private int selectedId = -1;

    // ── Konstruktor ──────────────────────────────────────────────────────────
    public MainFrame() {
        super("Java Thread & Database – Student CRUD");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) {
                DBConnection.closeConnection();
                dispose();
            }
        });

        buildUI();
        loadTable();          // muat data pertama kali

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // ────────────────────────────────────────────────────────────────────────
    //  Bangun layout
    // ────────────────────────────────────────────────────────────────────────
    private void buildUI() {
        setLayout(new BorderLayout(8, 8));
        getRootPane().setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ── Panel Form ───────────────────────────────────────────────────────
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Student Form"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;

        addFormRow(formPanel, gbc, 0, "NIM :",   tfNim);
        addFormRow(formPanel, gbc, 1, "Name :",  tfName);
        addFormRow(formPanel, gbc, 2, "Major :", tfMajor);

        // ── Panel Tombol ──────────────────────────────────────────────────────
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        btnPanel.add(btnSave);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnRefresh);

        // ── Status Label ──────────────────────────────────────────────────────
        lblStatus.setForeground(new Color(0, 120, 0));
        lblStatus.setFont(lblStatus.getFont().deriveFont(Font.BOLD));

        // ── Panel Atas (form + tombol + status) ───────────────────────────────
        JPanel topPanel = new JPanel(new BorderLayout(4, 4));
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(btnPanel,  BorderLayout.SOUTH);

        // ── Tabel ─────────────────────────────────────────────────────────────
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Data Students"));
        scrollPane.setPreferredSize(new Dimension(560, 220));

        // ── Susun ke frame ────────────────────────────────────────────────────
        add(topPanel,   BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(lblStatus,  BorderLayout.SOUTH);

        // ── Event Listeners ───────────────────────────────────────────────────
        btnSave.addActionListener(e    -> handleSave());
        btnUpdate.addActionListener(e  -> handleUpdate());
        btnDelete.addActionListener(e  -> handleDelete());
        btnRefresh.addActionListener(e -> loadTable());

        // Pilih baris ➜ isi form
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                selectedId = (int) tableModel.getValueAt(row, 0);
                tfNim.setText  ((String) tableModel.getValueAt(row, 1));
                tfName.setText ((String) tableModel.getValueAt(row, 2));
                tfMajor.setText((String) tableModel.getValueAt(row, 3));
            }
        });
    }

    private void addFormRow(JPanel p, GridBagConstraints gbc, int row, String label, JTextField tf) {
        gbc.gridx = 0; gbc.gridy = row;
        p.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        p.add(tf, gbc);
    }

    // ────────────────────────────────────────────────────────────────────────
    //  Pola utama: Thread + invokeLater
    // ────────────────────────────────────────────────────────────────────────

    /**
     * Menjalankan operasi database di background thread.
     * Sebelum: disable semua tombol + tampilkan pesan status.
     * Sesudah: invokeLater → enable kembali + perbarui status + reload tabel.
     *
     * @param statusMsg  pesan yang ditampilkan selama proses (misal "Saving...")
     * @param dbTask     lambda yang berisi operasi DB (berjalan di luar EDT)
     */
    private void runOnThread(String statusMsg, DBTask dbTask) {
        // 1. Di EDT: disable UI ─────────────────────────────────────────────
        setButtonsEnabled(false);
        lblStatus.setText(statusMsg);       // ← tampilkan "Saving..." dll.

        // 2. Jalankan operasi DB di background thread ───────────────────────
        Thread worker = new Thread(() -> {
            String resultMsg;
            try {
                resultMsg = dbTask.run();   // ← operasi DB (di luar EDT)
            } catch (SQLException ex) {
                resultMsg = "Error: " + ex.getMessage();
                ex.printStackTrace();
            }

            final String finalMsg = resultMsg;

            // 3. Kembali ke EDT lewat invokeLater ───────────────────────────
            SwingUtilities.invokeLater(() -> {
                lblStatus.setText(finalMsg);
                setButtonsEnabled(true);
                loadTable();                // refresh tabel setelah operasi
            });
        });
        worker.setDaemon(true);
        worker.start();
    }

    @FunctionalInterface
    interface DBTask {
        String run() throws SQLException;
    }

    // ────────────────────────────────────────────────────────────────────────
    //  Handler tombol
    // ────────────────────────────────────────────────────────────────────────

    /** Contoh click handler: klik Save ➜ disable button ➜ tampil "Saving..." */
    private void handleSave() {
        String nim   = tfNim.getText().trim();
        String name  = tfName.getText().trim();
        String major = tfMajor.getText().trim();

        if (nim.isEmpty() || name.isEmpty() || major.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua field harus diisi!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Student s = new Student(nim, name, major);

        // ── klik ➜ disable button ➜ label "Saving..." ──────────────────────
        runOnThread("⏳ Saving...", () -> {
            boolean ok = dao.insertStudent(s);
            return ok ? "✅ Data berhasil disimpan." : "⚠ Gagal menyimpan.";
        });
    }

    private void handleUpdate() {
        if (selectedId < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris yang akan diupdate.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Student s = new Student(selectedId, tfNim.getText().trim(),
                                tfName.getText().trim(), tfMajor.getText().trim());

        runOnThread("⏳ Updating...", () -> {
            boolean ok = dao.updateStudent(s);
            return ok ? "✅ Data berhasil diupdate." : "⚠ Gagal update.";
        });
    }

    private void handleDelete() {
        if (selectedId < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris yang akan dihapus.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Hapus data ID=" + selectedId + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        final int idToDelete = selectedId;
        runOnThread("⏳ Deleting...", () -> {
            boolean ok = dao.deleteStudent(idToDelete);
            if (ok) { selectedId = -1; clearForm(); }
            return ok ? "✅ Data berhasil dihapus." : "⚠ Gagal hapus.";
        });
    }

    // ────────────────────────────────────────────────────────────────────────
    //  Helper
    // ────────────────────────────────────────────────────────────────────────

    /** Muat ulang tabel dari database (berjalan di background thread). */
    private void loadTable() {
        Thread loader = new Thread(() -> {
            try {
                List<Student> list = dao.getAllStudents();
                SwingUtilities.invokeLater(() -> {
                    tableModel.setRowCount(0);
                    for (Student s : list) {
                        tableModel.addRow(new Object[]{
                                s.getId(), s.getNim(), s.getName(), s.getMajor()
                        });
                    }
                });
            } catch (SQLException e) {
                SwingUtilities.invokeLater(() ->
                        lblStatus.setText("Error memuat data: " + e.getMessage()));
                e.printStackTrace();
            }
        });
        loader.setDaemon(true);
        loader.start();
    }

    private void setButtonsEnabled(boolean enabled) {
        btnSave.setEnabled(enabled);
        btnUpdate.setEnabled(enabled);
        btnDelete.setEnabled(enabled);
        btnRefresh.setEnabled(enabled);
    }

    private void clearForm() {
        SwingUtilities.invokeLater(() -> {
            tfNim.setText("");
            tfName.setText("");
            tfMajor.setText("");
        });
    }

    // ── Entry point ──────────────────────────────────────────────────────────
    public static void main(String[] args) {
        // Selalu buat Swing GUI di Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(MainFrame::new);
    }
}
