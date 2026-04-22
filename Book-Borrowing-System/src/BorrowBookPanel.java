import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class BorrowBookPanel extends JPanel {

    private JTable bookTable;
    private DefaultTableModel tableModel;

    public BorrowBookPanel(JPanel mainPanel, CardLayout cardLayout) {
        setLayout(new BorderLayout());
        setBackground(new Color(39, 174, 96));

        // ── Top Bar ──────────────────────────────────────────
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(30, 139, 76));
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel titleLbl = new JLabel("📚 AVAILABLE BOOKS");
        titleLbl.setForeground(Color.WHITE);
        titleLbl.setFont(new Font("Arial", Font.BOLD, 16));

        JButton backBtn = new JButton("← Back");
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "Student"));

        topBar.add(titleLbl, BorderLayout.WEST);
        topBar.add(backBtn,  BorderLayout.EAST);

        // ── Table ────────────────────────────────────────────
        String[] columns = {"ID", "Title", "Author", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        bookTable = new JTable(tableModel);
        bookTable.setRowHeight(25);
        loadBooks();

        JScrollPane scrollPane = new JScrollPane(bookTable);

        // ── Buttons ──────────────────────────────────────────
        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(new Color(39, 174, 96));

        JButton borrowBtn  = new JButton("📖 Borrow Selected Book");
        JButton refreshBtn = new JButton("🔄 Refresh");

        btnPanel.add(borrowBtn);
        btnPanel.add(refreshBtn);

        refreshBtn.addActionListener(e -> loadBooks());

        borrowBtn.addActionListener(e -> {
            int row = bookTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Please select a book first!");
                return;
            }

            String status = (String) tableModel.getValueAt(row, 3);
            if (status.equals("Not Available")) {
                JOptionPane.showMessageDialog(this, "❌ This book is not available!");
                return;
            }

            int    bookId    = (int)    tableModel.getValueAt(row, 0);
            String bookTitle = (String) tableModel.getValueAt(row, 1);

            // ── Borrow Form ──────────────────────────────────
            JTextField schoolIdField = new JTextField(20);
            JTextField nameField     = new JTextField(20);
            JTextField sectionField  = new JTextField(20);
            JTextField borrowField   = new JTextField("YYYY-MM-DD", 20);
            JTextField returnField   = new JTextField("YYYY-MM-DD", 20);

            JPanel form = new JPanel(new GridLayout(6, 2, 5, 8));
            form.add(new JLabel("Book:"));          form.add(new JLabel(bookTitle));
            form.add(new JLabel("School ID:"));     form.add(schoolIdField);
            form.add(new JLabel("Your Name:"));     form.add(nameField);
            form.add(new JLabel("Section/Grade:")); form.add(sectionField);
            form.add(new JLabel("Borrow Date:"));   form.add(borrowField);
            form.add(new JLabel("Return Date:"));   form.add(returnField);

            int result = JOptionPane.showConfirmDialog(this, form,
                "📖 Borrow Book", JOptionPane.OK_CANCEL_OPTION);
            if (result != JOptionPane.OK_OPTION) return;

            String schoolId = schoolIdField.getText().trim();
            String name     = nameField.getText().trim();
            String section  = sectionField.getText().trim();
            String bDate    = borrowField.getText().trim();
            String rDate    = returnField.getText().trim();

            if (schoolId.isEmpty() || name.isEmpty() || section.isEmpty()
                    || bDate.isEmpty() || rDate.isEmpty()
                    || bDate.equals("YYYY-MM-DD") || rDate.equals("YYYY-MM-DD")) {
                JOptionPane.showMessageDialog(this, "❌ Please fill in all fields!");
                return;
            }

            try (Connection conn = DBConnection.getConnection()) {
                PreparedStatement ps1 = conn.prepareStatement(
                    "INSERT INTO borrowing_records " +
                    "(school_id, student_name, section, book_id, book_title, borrow_date, return_date, returned) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, 'No')");
                ps1.setString(1, schoolId);
                ps1.setString(2, name);
                ps1.setString(3, section);
                ps1.setInt(4,    bookId);
                ps1.setString(5, bookTitle);
                ps1.setString(6, bDate);
                ps1.setString(7, rDate);
                ps1.executeUpdate();

                PreparedStatement ps2 = conn.prepareStatement(
                    "UPDATE books SET status='Not Available' WHERE id=?");
                ps2.setInt(1, bookId);
                ps2.executeUpdate();

                JOptionPane.showMessageDialog(this, "✅ Book borrowed successfully!");
                loadBooks();

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "❌ Database error!");
            }
        });

        add(topBar,     BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(btnPanel,   BorderLayout.SOUTH);
    }

    private void loadBooks() {
        tableModel.setRowCount(0);
        try (Connection conn = DBConnection.getConnection()) {
            ResultSet rs = conn.createStatement()
                .executeQuery("SELECT id, title, author, status FROM books");
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("title"),
                    rs.getString("author"),
                    rs.getString("status")
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
}