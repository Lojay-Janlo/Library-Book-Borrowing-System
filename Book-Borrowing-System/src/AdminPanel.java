import javax.swing.*;
import java.awt.*;

public class AdminPanel extends JPanel {

    public AdminPanel(JPanel mainPanel, CardLayout cardLayout) {
        setLayout(new BorderLayout());
        setBackground(new Color(52, 73, 94));

        // ── Top Bar ──────────────────────────────────────────
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(41, 57, 74));
        topBar.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));

        JLabel titleLbl = new JLabel("👨‍💼 ADMIN DASHBOARD");
        titleLbl.setForeground(Color.WHITE);
        titleLbl.setFont(new Font("Arial", Font.BOLD, 18));

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> {
            Session.logout();
            cardLayout.show(mainPanel, "Login");
        });

        topBar.add(titleLbl,  BorderLayout.WEST);
        topBar.add(logoutBtn, BorderLayout.EAST);

        // ── Center Buttons ───────────────────────────────────
        JPanel center = new JPanel(new GridLayout(1, 3, 15, 15));
        center.setBackground(new Color(52, 73, 94));
        center.setBorder(BorderFactory.createEmptyBorder(60, 50, 60, 50));

        JButton addBookBtn     = new JButton("<html><center>➕<br>Add Book</center></html>");
        JButton manageBookBtn  = new JButton("<html><center>✏️<br>Edit / Remove Books</center></html>");
        JButton recordsBtn     = new JButton("<html><center>📋<br>Borrowing Records</center></html>");

        for (JButton btn : new JButton[]{addBookBtn, manageBookBtn, recordsBtn}) {
            btn.setFont(new Font("Arial", Font.BOLD, 14));
            btn.setBackground(Color.WHITE);
            btn.setPreferredSize(new Dimension(150, 100));
            center.add(btn);
        }

        addBookBtn.addActionListener(e    -> cardLayout.show(mainPanel, "AddBook"));
        manageBookBtn.addActionListener(e -> cardLayout.show(mainPanel, "ManageBooks"));
        recordsBtn.addActionListener(e    -> cardLayout.show(mainPanel, "Records"));

        JLabel sessionLbl = new JLabel("  Logged in as: "
            + Session.getUser() + " | Role: " + Session.getRole());
        sessionLbl.setForeground(Color.LIGHT_GRAY);

        add(topBar,     BorderLayout.NORTH);
        add(center,     BorderLayout.CENTER);
        add(sessionLbl, BorderLayout.SOUTH);
    }
}