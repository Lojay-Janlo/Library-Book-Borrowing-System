import javax.swing.*;
import java.awt.*;

public class main {
    public static void main(String[] args) {
        JFrame frame = new JFrame("📚 Library Book Borrowing System");

        CardLayout cardLayout = new CardLayout();
        JPanel mainPanel = new JPanel(cardLayout);

        LoginPanel       loginPanel   = new LoginPanel(mainPanel, cardLayout);
        AdminPanel       adminPanel   = new AdminPanel(mainPanel, cardLayout);
        StudentPanel     studentPanel = new StudentPanel(mainPanel, cardLayout);
        AddBookPanel     addPanel     = new AddBookPanel(mainPanel, cardLayout);
        ManageBooksPanel managePanel  = new ManageBooksPanel(mainPanel, cardLayout);
        RecordsPanel     recordsPanel = new RecordsPanel(mainPanel, cardLayout);
        BorrowBookPanel  borrowPanel  = new BorrowBookPanel(mainPanel, cardLayout);
        ReturnBookPanel  returnPanel  = new ReturnBookPanel(mainPanel, cardLayout);

        mainPanel.add(loginPanel,   "Login");
        mainPanel.add(adminPanel,   "Admin");
        mainPanel.add(studentPanel, "Student");
        mainPanel.add(addPanel,     "AddBook");
        mainPanel.add(managePanel,  "ManageBooks");
        mainPanel.add(recordsPanel, "Records");
        mainPanel.add(borrowPanel,  "BorrowBook");
        mainPanel.add(returnPanel,  "ReturnBook");

        cardLayout.show(mainPanel, "Login");

        frame.add(mainPanel);
        frame.setSize(800, 550);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }
}