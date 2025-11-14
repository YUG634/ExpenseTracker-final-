import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.NumberFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import javax.swing.*;

/**
 * A panel dedicated to visualizing financial data with smooth rendering.
 */
public class DataVisualizationPanel extends JPanel {

    // Modern color scheme
    private final Color backgroundDark = new Color(25, 25, 35);
    private final Color panelDark = new Color(40, 40, 50);
    private final Color textLight = new Color(240, 240, 240);
    private final Color textMuted = new Color(180, 180, 180);
    private final Color incomeColor = new Color(46, 204, 113);
    private final Color expenseColor = new Color(231, 76, 60);
    
    // Improved color palette for pie chart
    private final Color[] pieChartColors = {
        new Color(52, 152, 219), new Color(155, 89, 182), new Color(241, 196, 15),
        new Color(230, 126, 34), new Color(231, 76, 60), new Color(46, 204, 113),
        new Color(26, 188, 156), new Color(149, 165, 166), new Color(52, 73, 94),
        new Color(189, 195, 199)
    };

    private List<Transaction> transactions;
    private final int userId;
    private final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.of("en", "IN"));
    
    // Fonts
    private final Font titleFont = new Font("Segoe UI", Font.BOLD, 20);
    private final Font subtitleFont = new Font("Segoe UI", Font.BOLD, 16);
    private final Font legendFont = new Font("Segoe UI", Font.PLAIN, 13);
    private final Font valueFont = new Font("Segoe UI", Font.BOLD, 14);

    // Cached values for smooth rendering
    private Map<String, Double> cachedExpenses = new HashMap<>();
    private double cachedTotalIncome = 0;
    private double cachedTotalExpense = 0;
    private final JButton exportButton;
    private boolean dataChanged = true;

    public DataVisualizationPanel(List<Transaction> transactions, int userId) {
        this.transactions = transactions;
        this.userId = userId;
        setBackground(backgroundDark);
        setPreferredSize(new Dimension(900, 650));
        
        // Enable double buffering for smoother rendering
        setDoubleBuffered(true);
        setLayout(null); // Use null layout to manually position components

        // Create the export button ONCE
        exportButton = new JButton("Export to CSV");
        exportButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        exportButton.setForeground(Color.BLACK);
        exportButton.setBackground(new Color(67, 97, 238));
        exportButton.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        exportButton.setFocusPainted(false);
        exportButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        exportButton.addActionListener(e -> exportTransactionsToCSV());
        
        // Add the button to the panel
        add(exportButton);
    }

    /**
     * Updates the data and marks for repaint
     */
    public void updateData(List<Transaction> transactions) {
        this.transactions = transactions;
        this.dataChanged = true;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        // Use Graphics2D for better rendering
        Graphics2D g2d = (Graphics2D) g;
        
        // Set rendering hints for better quality
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        // Update cached values if data changed
        if (dataChanged) {
            updateCachedValues();
            dataChanged = false;
        }

        // Draw main title
        drawTitle(g2d);
        
        // Draw visualizations
        drawExpensePieChart(g2d);
        drawIncomeExpenseComparison(g2d);
        drawFinancialSummary(g2d);
    }

    private void updateCachedValues() {
        // Cache expense data
        cachedExpenses = transactions.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .collect(Collectors.groupingBy(
                        Transaction::getCategory,
                        Collectors.summingDouble(Transaction::getAmount)
                ));

        // Cache totals
        cachedTotalIncome = transactions.stream()
                .filter(t -> t.getType() == TransactionType.INCOME)
                .mapToDouble(Transaction::getAmount)
                .sum();
        
        cachedTotalExpense = transactions.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    private void drawTitle(Graphics2D g2d) {
        g2d.setColor(textLight);
        g2d.setFont(titleFont);
        
        String title = "Financial Dashboard";
        int titleWidth = g2d.getFontMetrics().stringWidth(title);
        g2d.drawString(title, (getWidth() - titleWidth) / 2, 35);
        
        // Draw subtitle
        g2d.setColor(textMuted);
        g2d.setFont(legendFont);
        String subtitle = "Real-time expense tracking and visualization";
        int subtitleWidth = g2d.getFontMetrics().stringWidth(subtitle);
        g2d.drawString(subtitle, (getWidth() - subtitleWidth) / 2, 55);
        
        // Position the existing button
        int buttonWidth = 120;
        int buttonHeight = 35;
        exportButton.setBounds(getWidth() - buttonWidth - 30, 25, buttonWidth, buttonHeight);
    }

    private void drawExpensePieChart(Graphics2D g2d) {
        int panelX = 30;
        int panelY = 70;
        int panelWidth = getWidth() / 2 - 50;
        int panelHeight = 250;

        // Draw panel background
        drawRoundedPanel(g2d, panelX, panelY, panelWidth, panelHeight, panelDark);

        // Draw panel title
        g2d.setColor(textLight);
        g2d.setFont(subtitleFont);
        g2d.drawString("Expense Breakdown", panelX + 15, panelY + 25);

        if (cachedExpenses.isEmpty()) {
            g2d.setColor(textMuted);
            g2d.setFont(legendFont);
            String noDataText = "No expense data available";
            int textWidth = g2d.getFontMetrics().stringWidth(noDataText);
            g2d.drawString(noDataText, panelX + (panelWidth - textWidth) / 2, panelY + panelHeight / 2);
            return;
        }

        double totalExpense = cachedExpenses.values().stream().mapToDouble(Double::doubleValue).sum();

        // Chart dimensions
        int chartDiameter = Math.min(120, panelHeight - 80);
        int chartX = panelX + 20;
        int chartY = panelY + 50;
        int legendX = chartX + chartDiameter + 20;
        int legendY = chartY;

        // Draw pie slices
        double startAngle = 0.0;
        int colorIndex = 0;

        // Sort categories by amount (largest first)
        List<String> sortedCategories = cachedExpenses.entrySet().stream()
                .sorted((e1, e2) -> Double.compare(e2.getValue(), e1.getValue()))
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        for (String category : sortedCategories) {
            double amount = cachedExpenses.get(category);
            double arcAngle = (amount / totalExpense) * 360.0;

            // Draw pie slice
            g2d.setColor(pieChartColors[colorIndex % pieChartColors.length]);
            g2d.fillArc(chartX, chartY, chartDiameter, chartDiameter, (int) startAngle, (int) Math.ceil(arcAngle));

            // Draw legend
            g2d.fillRect(legendX, legendY + (colorIndex * 20), 12, 12);
            
            g2d.setColor(textLight);
            g2d.setFont(legendFont);
            double percentage = (amount / totalExpense) * 100;
            String legendText = String.format("%s (%.1f%%)", category, percentage);
            g2d.drawString(legendText, legendX + 20, legendY + (colorIndex * 20) + 10);

            startAngle += arcAngle;
            colorIndex++;
        }

        // Draw total
        g2d.setColor(textLight);
        g2d.setFont(valueFont);
        String totalText = String.format("Total: %s", currencyFormat.format(totalExpense));
        g2d.drawString(totalText, chartX, chartY + chartDiameter + 20);
    }

    private void drawIncomeExpenseComparison(Graphics2D g2d) {
        int panelX = getWidth() / 2 + 10;
        int panelY = 70;
        int panelWidth = getWidth() / 2 - 40;
        int panelHeight = 250;

        // Draw panel background
        drawRoundedPanel(g2d, panelX, panelY, panelWidth, panelHeight, panelDark);

        // Draw panel title
        g2d.setColor(textLight);
        g2d.setFont(subtitleFont);
        g2d.drawString("Income vs Expenses", panelX + 15, panelY + 25);

        double maxAmount = Math.max(cachedTotalIncome, cachedTotalExpense);
        if (maxAmount == 0) {
            g2d.setColor(textMuted);
            g2d.setFont(legendFont);
            String noDataText = "No financial data available";
            int textWidth = g2d.getFontMetrics().stringWidth(noDataText);
            g2d.drawString(noDataText, panelX + (panelWidth - textWidth) / 2, panelY + panelHeight / 2);
            return;
        }

        int barWidth = panelWidth - 60;
        int barHeight = 25;
        int startX = panelX + 30;
        int startY = panelY + 60;
        int spacing = 15;

        // Draw income bar
        int incomeBarLength = (int) ((cachedTotalIncome / maxAmount) * barWidth);
        drawProgressBar(g2d, startX, startY, barWidth, barHeight, incomeBarLength, incomeColor, "Income: " + currencyFormat.format(cachedTotalIncome));

        // Draw expense bar
        int expenseBarLength = (int) ((cachedTotalExpense / maxAmount) * barWidth);
        drawProgressBar(g2d, startX, startY + barHeight + spacing, barWidth, barHeight, expenseBarLength, expenseColor, "Expenses: " + currencyFormat.format(cachedTotalExpense));
    }

    private void drawFinancialSummary(Graphics2D g2d) {
        int panelX = 30;
        int panelY = 340;
        int panelWidth = getWidth() - 60;
        int panelHeight = 120;

        // Draw panel background
        drawRoundedPanel(g2d, panelX, panelY, panelWidth, panelHeight, panelDark);

        // Draw panel title
        g2d.setColor(textLight);
        g2d.setFont(subtitleFont);
        g2d.drawString("Financial Summary", panelX + 15, panelY + 25);

        double netBalance = cachedTotalIncome - cachedTotalExpense;
        Color balanceColor = netBalance >= 0 ? incomeColor : expenseColor;

        int cardWidth = (panelWidth - 80) / 3;
        int cardSpacing = 20;

        // Income card
        drawSummaryCard(g2d, panelX + 20, panelY + 45, cardWidth, 60, incomeColor, "INCOME", cachedTotalIncome);

        // Expense card
        drawSummaryCard(g2d, panelX + 20 + cardWidth + cardSpacing, panelY + 45, cardWidth, 60, expenseColor, "EXPENSES", cachedTotalExpense);

        // Balance card
        drawSummaryCard(g2d, panelX + 20 + 2 * (cardWidth + cardSpacing), panelY + 45, cardWidth, 60, balanceColor, "BALANCE", netBalance);
    }

    private void drawProgressBar(Graphics2D g2d, int x, int y, int totalWidth, int height, int progressWidth, Color color, String label) {
        // Draw background
        g2d.setColor(new Color(60, 60, 70));
        g2d.fillRoundRect(x, y, totalWidth, height, 10, 10);

        // Draw progress
        g2d.setColor(color);
        g2d.fillRoundRect(x, y, progressWidth, height, 10, 10);

        // Draw border
        g2d.setColor(new Color(100, 100, 110));
        g2d.setStroke(new BasicStroke(1.5f));
        g2d.drawRoundRect(x, y, totalWidth, height, 10, 10);

        // Draw label
        g2d.setColor(textLight);
        g2d.setFont(valueFont);
        g2d.drawString(label, x + 10, y + height - 8);
    }

    private void drawSummaryCard(Graphics2D g2d, int x, int y, int width, int height, Color color, String title, double amount) {
        // Draw card background
        g2d.setColor(panelDark);
        g2d.fillRoundRect(x, y, width, height, 15, 15);

        // Draw accent line
        g2d.setColor(color);
        g2d.fillRoundRect(x, y, 5, height, 15, 15);

        // Draw title
        g2d.setColor(textMuted);
        g2d.setFont(legendFont);
        g2d.drawString(title, x + 15, y + 20);

        // Draw amount
        g2d.setColor(textLight);
        g2d.setFont(valueFont);
        String amountText = currencyFormat.format(Math.abs(amount));
        int amountWidth = g2d.getFontMetrics().stringWidth(amountText);
        g2d.drawString(amountText, x + width - amountWidth - 10, y + 45);

        // Draw border
        g2d.setColor(new Color(70, 70, 80));
        g2d.setStroke(new BasicStroke(1f));
        g2d.drawRoundRect(x, y, width, height, 15, 15);
    }

    private void drawRoundedPanel(Graphics2D g2d, int x, int y, int width, int height, Color color) {
        g2d.setColor(color);
        g2d.fillRoundRect(x, y, width, height, 20, 20);

        // Draw subtle shadow/border
        g2d.setColor(new Color(0, 0, 0, 30));
        g2d.setStroke(new BasicStroke(1f));
        g2d.drawRoundRect(x, y, width, height, 20, 20);
    }

    /**
     * Utility method to get transaction statistics
     */
    public Map<String, Double> getExpenseStatistics() {
        return new HashMap<>(cachedExpenses);
    }

    private void exportTransactionsToCSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Transactions as CSV");
        fileChooser.setSelectedFile(new File("transactions.csv"));

        int userSelection = fileChooser.showSaveDialog(this);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            
            // Fetch the latest, complete list of transactions from the DAO
            List<Transaction> allTransactions = TransactionDAO.getAllTransactions(userId);

            try (FileWriter writer = new FileWriter(fileToSave)) {
                // Write CSV header
                writer.append("ID,Date,Type,Amount,Category,Description\n");

                // Write transaction data
                for (Transaction t : allTransactions) {
                    writer.append(String.valueOf(t.getId()));
                    writer.append(',');
                    writer.append(t.getDate().toString());
                    writer.append(',');
                    writer.append(t.getType().name());
                    writer.append(',');
                    writer.append(String.valueOf(t.getAmount()));
                    writer.append(',');
                    writer.append("\"").append(t.getCategory().replace("\"", "\"\"")).append("\""); // Handle quotes in category
                    writer.append(',');
                    writer.append("\"").append(t.getDescription().replace("\"", "\"\"")).append("\""); // Handle quotes in description
                    writer.append('\n');
                }

                JOptionPane.showMessageDialog(this, "Transactions exported successfully to:\n" + fileToSave.getAbsolutePath(), "Export Successful", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "An error occurred while saving the file: " + e.getMessage(), "Export Error", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }
}