import javax.swing.*;
import java.awt.*;

public class StudentPanel extends JPanel {

    public StudentPanel(JPanel mainPanel, CardLayout cardLayout) {
        setLayout(new BorderLayout());
        setBackground(new Color(39, 174, 96));

        // ── Top Bar ──────────────────────────────────────────
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(30, 139, 76));
        topBar.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));

        JLabel titleLbl = new JLabel("🎓 STUDENT DASHBOARD");
        titleLbl.setForeground(Color.WHITE);
        titleLbl.setFont(new Font("Arial", Font.BOLD, 18));

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> {
            Session.logout();
            cardLayout.show(mainPanel, "Login");
        });

        topBar.add(titleLbl,  BorderLayout.WEST);
        topBar.add(logoutBtn, BorderLayout.EAST);

        // ── Center ───────────────────────────────────────────
        JPanel center = new JPanel(new GridLayout(1, 2, 20, 20));
        center.setBackground(new Color(39, 174, 96));
        center.setBorder(BorderFactory.createEmptyBorder(60, 80, 60, 80));

        JButton borrowBtn = new JButton("<html><center>📖<br>Borrow a Book</center></html>");
        JButton returnBtn = new JButton("<html><center>↩️<br>Return a Book</center></html>");

        for (JButton btn : new JButton[]{borrowBtn, returnBtn}) {
            btn.setFont(new Font("Arial", Font.BOLD, 16));
            btn.setBackground(Color.WHITE);
            btn.setPreferredSize(new Dimension(180, 100));
            center.add(btn);
        }

        borrowBtn.addActionListener(e -> cardLayout.show(mainPanel, "BorrowBook"));
        returnBtn.addActionListener(e -> cardLayout.show(mainPanel, "ReturnBook"));

        // ── Bottom ───────────────────────────────────────────
        JLabel sessionLbl = new JLabel("  Logged in as: "
            + Session.getUser() + " | Role: " + Session.getRole());
        sessionLbl.setForeground(Color.WHITE);

        add(topBar,     BorderLayout.NORTH);
        add(center,     BorderLayout.CENTER);
        add(sessionLbl, BorderLayout.SOUTH);
    }
}