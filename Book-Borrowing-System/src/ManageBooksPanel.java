import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ManageBooksPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;

    public ManageBooksPanel(JPanel mainPanel, CardLayout cardLayout) {
        setLayout(new BorderLayout());
        setBackground(new Color(44, 62, 80));

        // ── Top Bar ──────────────────────────────────────────
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(41, 57, 74));
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel titleLbl = new JLabel("✏️ MANAGE BOOKS");
        titleLbl.setForeground(Color.WHITE);
        titleLbl.setFont(new Font("Arial", Font.BOLD, 16));

        JButton backBtn = new JButton("← Back");
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "Admin"));

        topBar.add(titleLbl, BorderLayout.WEST);
        topBar.add(backBtn,  BorderLayout.EAST);

        // ── Table ────────────────────────────────────────────
        String[] columns = {"ID", "Title", "Author", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(25);
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        loadBooks();

        JScrollPane scrollPane = new JScrollPane(table);

        // ── Buttons ──────────────────────────────────────────
        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(new Color(44, 62, 80));

        JButton editBtn    = new JButton("✏️ Edit");
        JButton deleteBtn  = new JButton("🗑️ Delete");
        JButton refreshBtn = new JButton("🔄 Refresh");

        btnPanel.add(editBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(refreshBtn);

        refreshBtn.addActionListener(e -> loadBooks());

        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(this, "Select a book first!"); return; }

            int confirm = JOptionPane.showConfirmDialog(this,
                "Delete this book?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;

            int id = (int) tableModel.getValueAt(row, 0);
            try (Connection conn = DBConnection.getConnection()) {
                PreparedStatement ps = conn.prepareStatement("DELETE FROM books WHERE id=?");
                ps.setInt(1, id);
                ps.executeUpdate();
                loadBooks();
                JOptionPane.showMessageDialog(this, "✅ Book deleted!");
            } catch (Exception ex) { ex.printStackTrace(); }
        });

        editBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(this, "Select a book first!"); return; }

            int    id     = (int)    tableModel.getValueAt(row, 0);
            String title  = (String) tableModel.getValueAt(row, 1);
            String author = (String) tableModel.getValueAt(row, 2);

            JTextField titleField  = new JTextField(title,  20);
            JTextField authorField = new JTextField(author, 20);

            JPanel form = new JPanel(new GridLayout(2, 2, 5, 5));
            form.add(new JLabel("Title:"));  form.add(titleField);
            form.add(new JLabel("Author:")); form.add(authorField);

            int result = JOptionPane.showConfirmDialog(this, form,
                "Edit Book", JOptionPane.OK_CANCEL_OPTION);
            if (result != JOptionPane.OK_OPTION) return;

            try (Connection conn = DBConnection.getConnection()) {
                PreparedStatement ps = conn.prepareStatement(
                    "UPDATE books SET title=?, author=? WHERE id=?");
                ps.setString(1, titleField.getText().trim());
                ps.setString(2, authorField.getText().trim());
                ps.setInt(3, id);
                ps.executeUpdate();
                loadBooks();
                JOptionPane.showMessageDialog(this, "✅ Book updated!");
            } catch (Exception ex) { ex.printStackTrace(); }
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