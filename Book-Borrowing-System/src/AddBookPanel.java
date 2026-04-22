import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class AddBookPanel extends JPanel {

    public AddBookPanel(JPanel mainPanel, CardLayout cardLayout) {
        setLayout(new GridBagLayout());
        setBackground(new Color(44, 62, 80));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel titleLbl = new JLabel("➕ ADD NEW BOOK");
        titleLbl.setFont(new Font("Arial", Font.BOLD, 18));
        titleLbl.setForeground(Color.WHITE);

        JLabel bookTitleLbl = new JLabel("Book Title:");
        bookTitleLbl.setForeground(Color.WHITE);
        JTextField bookTitleField = new JTextField(20);

        JLabel authorLbl = new JLabel("Author:");
        authorLbl.setForeground(Color.WHITE);
        JTextField authorField = new JTextField(20);

        JButton saveBtn = new JButton("💾 Save Book");
        JButton backBtn = new JButton("← Back");
        JLabel  msgLbl  = new JLabel("");

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; add(titleLbl, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1; add(bookTitleLbl,  gbc);
        gbc.gridx = 1; gbc.gridy = 1; add(bookTitleField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; add(authorLbl,  gbc);
        gbc.gridx = 1; gbc.gridy = 2; add(authorField, gbc);

        gbc.gridx = 0; gbc.gridy = 3; add(backBtn, gbc);
        gbc.gridx = 1; gbc.gridy = 3; add(saveBtn, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; add(msgLbl, gbc);

        saveBtn.addActionListener(e -> {
            String bookTitle = bookTitleField.getText().trim();
            String author    = authorField.getText().trim();

            if (bookTitle.isEmpty() || author.isEmpty()) {
                msgLbl.setForeground(Color.RED);
                msgLbl.setText("❌ Please fill in all fields!");
                return;
            }

            try (Connection conn = DBConnection.getConnection()) {
                PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO books (title, author, status) VALUES (?, ?, 'Available')");
                ps.setString(1, bookTitle);
                ps.setString(2, author);
                ps.executeUpdate();

                msgLbl.setForeground(Color.GREEN);
                msgLbl.setText("✅ Book added successfully!");
                bookTitleField.setText("");
                authorField.setText("");

            } catch (Exception ex) {
                ex.printStackTrace();
                msgLbl.setForeground(Color.RED);
                msgLbl.setText("❌ Database error!");
            }
        });

        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "Admin"));
    }
}