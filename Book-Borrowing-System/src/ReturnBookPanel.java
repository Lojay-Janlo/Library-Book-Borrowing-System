import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ReturnBookPanel extends JPanel {

    private JTable recordTable;
    private DefaultTableModel tableModel;
    private JTextField schoolIdField;

    public ReturnBookPanel(JPanel mainPanel, CardLayout cardLayout) {
        setLayout(new BorderLayout());
        setBackground(new Color(39, 174, 96));

        // ── Top Bar ──────────────────────────────────────────
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(30, 139, 76));
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel titleLbl = new JLabel("↩️ RETURN A BOOK");
        titleLbl.setForeground(Color.WHITE);
        titleLbl.setFont(new Font("Arial", Font.BOLD, 16));

        JButton backBtn = new JButton("← Back");
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "Student"));

        topBar.add(titleLbl, BorderLayout.WEST);
        topBar.add(backBtn,  BorderLayout.EAST);

        // ── Search Bar ───────────────────────────────────────
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        searchPanel.setBackground(new Color(34, 153, 84));

        JLabel schoolIdLbl = new JLabel("Enter Your School ID:");
        schoolIdLbl.setForeground(Color.WHITE);
        schoolIdLbl.setFont(new Font("Arial", Font.BOLD, 13));

        schoolIdField = new JTextField(15);

        JButton searchBtn = new JButton("🔍 Search");

        searchPanel.add(schoolIdLbl);
        searchPanel.add(schoolIdField);
        searchPanel.add(searchBtn);

        // ── Table ────────────────────────────────────────────
        String[] columns = {
            "Record ID", "School ID", "Student Name",
            "Section", "Book Title", "Borrow Date", "Return Date", "Returned"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        recordTable = new JTable(tableModel);
        recordTable.setRowHeight(25);
        recordTable.getColumnModel().getColumn(0).setPreferredWidth(70);

        JScrollPane scrollPane = new JScrollPane(recordTable);

        // ── Center (search + table) ───────────────────────────
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(searchPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane,  BorderLayout.CENTER);

        // ── Buttons ──────────────────────────────────────────
        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(new Color(39, 174, 96));

        JButton returnBtn = new JButton("✅ Return Selected Book");
        btnPanel.add(returnBtn);

        // ── Search Logic ─────────────────────────────────────
        searchBtn.addActionListener(e -> {
            String schoolId = schoolIdField.getText().trim();
            if (schoolId.isEmpty()) {
                JOptionPane.showMessageDialog(this, "❌ Please enter your School ID!");
                return;
            }
            loadRecords(schoolId);
        });

        // ── Return Logic ─────────────────────────────────────
        returnBtn.addActionListener(e -> {
            int row = recordTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Please select a record first!");
                return;
            }

            String returned = (String) tableModel.getValueAt(row, 7);
            if (returned.equals("Yes")) {
                JOptionPane.showMessageDialog(this, "⚠️ This book has already been returned!");
                return;
            }

            int    recordId  = (int)    tableModel.getValueAt(row, 0);
            String bookTitle = (String) tableModel.getValueAt(row, 4);

            int confirm = JOptionPane.showConfirmDialog(this,
                "Return the book \"" + bookTitle + "\"?",
                "Confirm Return", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;

            int bookId = getBookIdFromRecord(recordId);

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

                JOptionPane.showMessageDialog(this,
                    "✅ Book \"" + bookTitle + "\" returned successfully!");
                loadRecords(schoolIdField.getText().trim());

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "❌ Database error!");
            }
        });

        add(topBar,      BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(btnPanel,    BorderLayout.SOUTH);
    }

    // Load only THIS student's unreturned + returned records
    private void loadRecords(String schoolId) {
        tableModel.setRowCount(0);
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT id, school_id, student_name, section, " +
                "book_title, borrow_date, return_date, returned " +
                "FROM borrowing_records WHERE school_id = ? ORDER BY id DESC");
            ps.setString(1, schoolId);
            ResultSet rs = ps.executeQuery();

            boolean found = false;
            while (rs.next()) {
                found = true;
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

            if (!found) {
                JOptionPane.showMessageDialog(this,
                    "No borrowing records found for School ID: " + schoolId);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private int getBookIdFromRecord(int recordId) {
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT book_id FROM borrowing_records WHERE id=?");
            ps.setInt(1, recordId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("book_id");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }
}