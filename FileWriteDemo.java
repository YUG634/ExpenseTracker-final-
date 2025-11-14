import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.BorderLayout;

public class FileWriteDemo extends JFrame implements ActionListener {

    private JTextArea textArea;
    private JButton saveButton;
    private final String FILENAME = "testfile.csv";

    public FileWriteDemo() {
        // --- UI Setup ---
        setTitle("File Writer UI");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center the window

        // --- Components ---
        textArea = new JTextArea();
        textArea.setToolTipText("Enter text to save to the file");
        JScrollPane scrollPane = new JScrollPane(textArea); // Allow scrolling for long text

        saveButton = new JButton("Save to " + FILENAME);
        saveButton.addActionListener(this);

        // --- Layout ---
        setLayout(new BorderLayout(10, 10));
        add(scrollPane, BorderLayout.CENTER);
        add(saveButton, BorderLayout.SOUTH);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == saveButton) {
            String content = textArea.getText();
            // The file operation logic, now triggered by the button  
            try (FileWriter myWriter = new FileWriter("testfile.csv")) {
                myWriter.write(content);
                JOptionPane.showMessageDialog(this, "Successfully wrote to " + FILENAME, "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "An error occurred while writing to the file.", "Error", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        }
    }

    public static void main(String[] args) {
        // Run the UI on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> new FileWriteDemo().setVisible(true));
    }
}
