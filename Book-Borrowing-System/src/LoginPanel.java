import javax.swing.*;
import java.awt.*;

public class LoginPanel extends JPanel {

    public LoginPanel(JPanel mainPanel, CardLayout cardLayout) {
        setLayout(new GridBagLayout());
        setBackground(new Color(44, 62, 80));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel title = new JLabel("📚 LIBRARY BOOK BORROWING SYSTEM");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 18));

        JLabel userLabel = new JLabel("Username:");
        userLabel.setForeground(Color.WHITE);
        JTextField userField = new JTextField(15);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setForeground(Color.WHITE);
        JPasswordField passField = new JPasswordField(15);

        JButton loginBtn = new JButton("Login");
        JLabel  msgLabel = new JLabel("");
        msgLabel.setForeground(Color.RED);

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1; add(userLabel, gbc);
        gbc.gridx = 1; gbc.gridy = 1; add(userField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; add(passLabel, gbc);
        gbc.gridx = 1; gbc.gridy = 2; add(passField, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        add(loginBtn, gbc);

        gbc.gridy = 4;
        add(msgLabel, gbc);

        loginBtn.addActionListener(e -> {
            String user = userField.getText().trim();
            String pass = new String(passField.getPassword()).trim();

            if (user.equals("admin") && pass.equals("admin123")) {
                Session.login(user, "ADMIN");
                cardLayout.show(mainPanel, "Admin");
            } else if (user.equals("student") && pass.equals("student123")) {
                Session.login(user, "STUDENT");
                cardLayout.show(mainPanel, "Student");
            } else {
                msgLabel.setText("❌ Invalid username or password!");
            }
        });
    }
}