import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class RecordsPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;

    public RecordsPanel(JPanel mainPanel, CardLayout cardLayout) {
        setLayout(new BorderLayout());
        setBackground(new Color(44, 62, 80));

        // ── Top Bar ──────────────────────────────────────────
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(41, 57, 74));
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel titleLbl = new JLabel("📋 BORROWING RECORDS");
        titleLbl.setForeground(Color.WHITE);
        titleLbl.setFont(new Font("Arial", Font.BOLD, 16));

        JButton backBtn = new JButton("← Back");
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "Admin"));

        topBar.add(titleLbl, BorderLayout.WEST);
        topBar.add(backBtn,  BorderLayout.EAST);

        // ── Table ────────────────────────────────────────────
        String[] columns = {
            "Record ID", "School ID", "Student Name",
            "Section", "Book Title", "Borrow Date", "Return Date", "Returned"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(25);
        table.getColumnModel().getColumn(0).setPreferredWidth(70);
        loadRecords();

        JScrollPane scrollPane = new JScrollPane(table);

        // ── Buttons ──────────────────────────────────────────
        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(new Color(44, 62, 80));

        JButton returnBtn  = new JButton("✅ Mark as Returned");
        JButton refreshBtn = new JButton("🔄 Refresh");

        btnPanel.add(returnBtn);
        btnPanel.add(refreshBtn);

        refreshBtn.addActionListener(e -> loadRecords());

        returnBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select a record first!");
                return;
            }

            String returned = (String) tableModel.getValueAt(row, 7);
            if (returned.equals("Yes")) {
                JOptionPane.showMessageDialog(this, "This book is already returned!");
                return;
            }

            int recordId = (int) tableModel.getValueAt(row, 0);
            int bookId   = getBookIdFromRecord(recordId);

            int confirm = JOptionPane.showConfirmDialog(this,
                "Mark this book as returned?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;

            try (Connection conn = DBConnection.getConnection()) {
                // Mark record as returned
                PreparedStatement ps1 = conn.prepareStatement(
                    "UPDATE borrowing_records SET returned='Yes' WHERE id=?");
                ps1.setInt(1, recordId);
                ps1.executeUpdate();

                // Set book back to Available
                if (bookId != -1) {
                    PreparedStatement ps2 = conn.prepareStatement(
                        "UPDATE books SET status='Available' WHERE id=?");
                    ps2.setInt(1, bookId);
                    ps2.executeUpdate();
                }

                JOptionPane.showMessageDialog(this, "✅ Book marked as returned!");
                loadRecords();

            } catch (Exception ex) { ex.printStackTrace(); }
        });

        add(topBar,     BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(btnPanel,   BorderLayout.SOUTH);
    }

    private void loadRecords() {
        tableModel.setRowCount(0);
        try (Connection conn = DBConnection.getConnection()) {
            ResultSet rs = conn.createStatement().executeQuery(
                "SELECT id, school_id, student_name, section, " +
                "book_title, borrow_date, return_date, returned " +
                "FROM borrowing_records ORDER BY id DESC");
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("school_id"),
                    rs.getString("student_name"),
                    rs.getString("section"),
                    rs.getString("book_title"),
                    rs.getString("borrow_date"),
                    rs.getString("return_date"),
                    rs.getString("returned")
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private int getBookIdFromRecord(int recordId) {
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT book_id FROM borrowing_records WHERE id=?");
            ps.setInt(1, recordId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("book_id");
        } catch (Exception e) { e.printStackTrace(); }
        return -1;
    }
}