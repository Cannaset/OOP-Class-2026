import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {
    private final MahasiswaDAO dao = new MahasiswaDAO();

    private JTextField txtNim, txtNama, txtJurusan;
    private JButton btnSimpan, btnUpdate, btnHapus, btnClear;
    private JLabel lblStatus;
    private JTable table;
    private DefaultTableModel tableModel;
    private int selectedId = -1;

    public MainFrame() {
        setTitle("CRUD Mahasiswa - Java Thread & Database");
        setSize(650, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // --- Panel Form ---
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 8, 8));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));

        formPanel.add(new JLabel("NIM:"));
        txtNim = new JTextField();
        formPanel.add(txtNim);

        formPanel.add(new JLabel("Nama:"));
        txtNama = new JTextField();
        formPanel.add(txtNama);

        formPanel.add(new JLabel("Jurusan:"));
        txtJurusan = new JTextField();
        formPanel.add(txtJurusan);

        // --- Panel Tombol ---
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnSimpan = new JButton("Simpan");
        btnUpdate = new JButton("Update");
        btnHapus = new JButton("Hapus");
        btnClear = new JButton("Clear");

        btnPanel.add(btnSimpan);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnHapus);
        btnPanel.add(btnClear);

        formPanel.add(new JLabel("Aksi:"));
        formPanel.add(btnPanel);

        add(formPanel, BorderLayout.NORTH);

        // --- Panel Tabel ---
        tableModel = new DefaultTableModel(new String[]{"ID", "NIM", "Nama", "Jurusan"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // --- Status Bar ---
        lblStatus = new JLabel("Ready");
        lblStatus.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        lblStatus.setFont(new Font("SansSerif", Font.BOLD, 12));
        add(lblStatus, BorderLayout.SOUTH);

        // --- Event Listener Tabel ---
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                selectedId = (int) tableModel.getValueAt(row, 0);
                txtNim.setText(tableModel.getValueAt(row, 1).toString());
                txtNama.setText(tableModel.getValueAt(row, 2).toString());
                txtJurusan.setText(tableModel.getValueAt(row, 3).toString());
            }
        });

        // --- Event Listener Tombol ---
        btnSimpan.addActionListener(e -> simpanData());
        btnUpdate.addActionListener(e -> updateData());
        btnHapus.addActionListener(e -> hapusData());
        btnClear.addActionListener(e -> clearForm());

        // Muat data awal
        loadData();
    }

    private void setButtonsEnabled(boolean enabled) {
        btnSimpan.setEnabled(enabled);
        btnUpdate.setEnabled(enabled);
        btnHapus.setEnabled(enabled);
    }

    private void clearForm() {
        selectedId = -1;
        txtNim.setText("");
        txtNama.setText("");
        txtJurusan.setText("");
        table.clearSelection();
    }

    // Pola: DB on a thread > invokeLater > UI/GUI
    private void loadData() {
        lblStatus.setText("Loading data...");
        setButtonsEnabled(false);

        new Thread(() -> {
            try {
                List<Mahasiswa> list = dao.getAll();

                SwingUtilities.invokeLater(() -> {
                    tableModel.setRowCount(0);
                    for (Mahasiswa m : list) {
                        tableModel.addRow(new Object[]{m.getId(), m.getNim(), m.getNama(), m.getJurusan()});
                    }
                    lblStatus.setText("Ready (" + list.size() + " data)");
                    setButtonsEnabled(true);
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    lblStatus.setText("Error: " + ex.getMessage());
                    setButtonsEnabled(true);
                });
            }
        }).start();
    }

    private void simpanData() {
        String nim = txtNim.getText().trim();
        String nama = txtNama.getText().trim();
        String jurusan = txtJurusan.getText().trim();

        if (nim.isEmpty() || nama.isEmpty() || jurusan.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua field wajib diisi!");
            return;
        }

        // 1. Disable tombol & tampilkan status "Saving..." di EDT
        setButtonsEnabled(false);
        lblStatus.setText("Saving...");

        // 2. Jalankan proses DB di background thread
        new Thread(() -> {
            try {
                Thread.sleep(1000); // Simulasi delay agar status "Saving..." terlihat jelas
                dao.insert(new Mahasiswa(nim, nama, jurusan));

                // 3. Kembali ke EDT via invokeLater untuk update UI
                SwingUtilities.invokeLater(() -> {
                    clearForm();
                    lblStatus.setText("Saved successfully!");
                    loadData();
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this, "Gagal menyimpan: " + ex.getMessage());
                    lblStatus.setText("Failed to save.");
                    setButtonsEnabled(true);
                });
            }
        }).start();
    }

    private void updateData() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data di tabel terlebih dahulu!");
            return;
        }

        setButtonsEnabled(false);
        lblStatus.setText("Updating...");

        new Thread(() -> {
            try {
                Thread.sleep(800);
                dao.update(new Mahasiswa(selectedId, txtNim.getText().trim(), txtNama.getText().trim(), txtJurusan.getText().trim()));

                SwingUtilities.invokeLater(() -> {
                    clearForm();
                    lblStatus.setText("Updated successfully!");
                    loadData();
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this, "Gagal update: " + ex.getMessage());
                    lblStatus.setText("Failed to update.");
                    setButtonsEnabled(true);
                });
            }
        }).start();
    }

    private void hapusData() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data di tabel terlebih dahulu!");
            return;
        }

        setButtonsEnabled(false);
        lblStatus.setText("Deleting...");

        new Thread(() -> {
            try {
                Thread.sleep(800);
                dao.delete(selectedId);

                SwingUtilities.invokeLater(() -> {
                    clearForm();
                    lblStatus.setText("Deleted successfully!");
                    loadData();
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this, "Gagal hapus: " + ex.getMessage());
                    lblStatus.setText("Failed to delete.");
                    setButtonsEnabled(true);
                });
            }
        }).start();
    }

    public static void main(String[] args) {
        DatabaseConnection.initDatabase();
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}