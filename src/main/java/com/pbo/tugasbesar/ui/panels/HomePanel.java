package com.pbo.tugasbesar.ui.panels;

import com.pbo.tugasbesar.dtos.menu.MenuDto;
import com.pbo.tugasbesar.dtos.transaction.TransactionDto;
import com.pbo.tugasbesar.dtos.transaction.TransactionItemDto;
import com.pbo.tugasbesar.dtos.user.UserDto;
import com.pbo.tugasbesar.services.MenuService;
import com.pbo.tugasbesar.services.TransactionService;
import com.pbo.tugasbesar.services.UserService;
import org.knowm.xchart.*;
import org.knowm.xchart.style.Styler;
import org.springframework.stereotype.Component;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Component
public class HomePanel extends JPanel {
    private TransactionService transactionService;
    private MenuService menuService;
    private UserService userService;

    // Statistics panels
    private JPanel statsPanel;
    private JLabel todaySalesLabel;
    private JLabel totalTransactionsLabel;
    private JLabel totalMenusLabel;
    private JLabel totalUsersLabel;
    private JLabel avgTransactionLabel;
    private JLabel topSellingMenuLabel;

    // Chart panel
    private JPanel chartPanel;
    private CategoryChart monthlyChart;

    // Refresh timer
    private Timer refreshTimer;

    public HomePanel(TransactionService transactionService, MenuService menuService, UserService userService) {
        this.transactionService = transactionService;
        this.menuService = menuService;
        this.userService = userService;

        initializeComponents();
        loadStatistics();
        setupRefreshTimer();
    }

    private void initializeComponents() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // Main content
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Statistics cards
        statsPanel = createStatsPanel();
        mainPanel.add(statsPanel, BorderLayout.NORTH);

        // Chart panel
        chartPanel = createChartPanel();
        mainPanel.add(chartPanel, BorderLayout.CENTER);

        add(mainPanel, BorderLayout.CENTER);
    }

    private JPanel createStatsPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 3, 15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        // Today's sales card
        JPanel todaySalesCard = createStatCard("Penjualan Hari Ini", "Rp 0", new Color(46, 204, 113));
        todaySalesLabel = (JLabel) ((JPanel) todaySalesCard.getComponent(1)).getComponent(0);
        panel.add(todaySalesCard);

        // Total transactions card
        JPanel totalTransactionsCard = createStatCard("Total Transaksi", "0", new Color(52, 152, 219));
        totalTransactionsLabel = (JLabel) ((JPanel) totalTransactionsCard.getComponent(1)).getComponent(0);
        panel.add(totalTransactionsCard);

        // Total menus card
        JPanel totalMenusCard = createStatCard("Total Menu", "0", new Color(155, 89, 182));
        totalMenusLabel = (JLabel) ((JPanel) totalMenusCard.getComponent(1)).getComponent(0);
        panel.add(totalMenusCard);

        // Total users card
        JPanel totalUsersCard = createStatCard("Total Pengguna", "0", new Color(230, 126, 34));
        totalUsersLabel = (JLabel) ((JPanel) totalUsersCard.getComponent(1)).getComponent(0);
        panel.add(totalUsersCard);

        // Average transaction card
        JPanel avgTransactionCard = createStatCard("Rata-rata Transaksi", "Rp 0", new Color(231, 76, 60));
        avgTransactionLabel = (JLabel) ((JPanel) avgTransactionCard.getComponent(1)).getComponent(0);
        panel.add(avgTransactionCard);

        // Top selling menu card
        JPanel topSellingCard = createStatCard("Menu Terlaris", "-", new Color(241, 196, 15));
        topSellingMenuLabel = (JLabel) ((JPanel) topSellingCard.getComponent(1)).getComponent(0);
        panel.add(topSellingCard);

        return panel;
    }

    private JPanel createStatCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color, 2, true),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        card.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        titleLabel.setForeground(Color.GRAY);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 20));
        valueLabel.setForeground(color);

        JPanel valuePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 5));
        valuePanel.setOpaque(false);
        valuePanel.add(valueLabel);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valuePanel, BorderLayout.CENTER);

        return card;
    }

    private JPanel createChartPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                "Statistik Penjualan Bulanan " + LocalDate.now().getYear(),
                0, 0, new Font("Arial", Font.BOLD, 14)
        ));

        // Create initial empty chart
        monthlyChart = createMonthlyChart();
        XChartPanel<CategoryChart> chartPanel = new XChartPanel<>(monthlyChart);
        panel.add(chartPanel, BorderLayout.CENTER);

        return panel;
    }

    private CategoryChart createMonthlyChart() {
        CategoryChart chart = new CategoryChartBuilder()
                .width(800)
                .height(400)
                .title("Penjualan Bulanan")
                .xAxisTitle("Bulan")
                .yAxisTitle("Total Penjualan (Rp)")
                .build();

        // Customize chart style
        chart.getStyler().setLegendPosition(Styler.LegendPosition.InsideNE);
//        chart.getStyler().setAnnotation(true);
        chart.getStyler().setChartTitleVisible(false);
        chart.getStyler().setChartBackgroundColor(Color.WHITE);
        chart.getStyler().setPlotBackgroundColor(Color.WHITE);
        chart.getStyler().setPlotBorderVisible(false);
        chart.getStyler().setAxisTitlesVisible(true);

        // Add initial empty data
        List<String> months = Arrays.asList("Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
                "Jul", "Agt", "Sep", "Okt", "Nov", "Des");
        List<Double> sales = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            sales.add(0.0);
        }

        chart.addSeries("Penjualan", months, sales);

        return chart;
    }

    private void loadStatistics() {
        SwingUtilities.invokeLater(() -> {
            try {
                updateTodayStatistics();
                updateGeneralStatistics();
                updateMonthlyChart();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "Error loading statistics: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private void updateTodayStatistics() throws Exception {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.atTime(23, 59, 59);

        List<TransactionDto> todayTransactions = transactionService.getTransactionsByDateRange(startOfDay, endOfDay);

        double todaySales = todayTransactions.stream()
                .mapToDouble(TransactionDto::getTotalAmount)
                .sum();

        todaySalesLabel.setText(String.format("Rp %.2f", todaySales));
    }

    private void updateGeneralStatistics() throws Exception {
        // Total transactions
        List<TransactionDto> allTransactions = transactionService.getAllTransactions();
        totalTransactionsLabel.setText(String.valueOf(allTransactions.size()));

        // Total menus
        List<MenuDto> allMenus = menuService.getAllMenus();
        totalMenusLabel.setText(String.valueOf(allMenus.size()));

        // Total users
        List<UserDto> allUsers = userService.getAllUsers();
        totalUsersLabel.setText(String.valueOf(allUsers.size()));

        // Average transaction
        double avgTransaction = allTransactions.stream()
                .mapToDouble(TransactionDto::getTotalAmount)
                .average()
                .orElse(0.0);
        avgTransactionLabel.setText(String.format("Rp %.2f", avgTransaction));

        // Top selling menu
        String topSellingMenu = getTopSellingMenu();
        topSellingMenuLabel.setText(topSellingMenu);
    }

    private String getTopSellingMenu() throws Exception {
        try {
            List<TransactionItemDto> allItems = transactionService.getAllTransactionItems();

            Map<String, Integer> menuSales = allItems.stream()
                    .collect(Collectors.groupingBy(
                            item -> item.getMenu().getName(),
                            Collectors.summingInt(TransactionItemDto::getQuantity)
                    ));

            return menuSales.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse("Tidak ada data");
        } catch (Exception e) {
            return "Error loading";
        }
    }

    private void updateMonthlyChart() throws Exception {
        int currentYear = LocalDate.now().getYear();
        List<TransactionDto> yearTransactions = transactionService.getTransactionsByYear(currentYear);

        // Group transactions by month
        Map<Integer, Double> monthlySales = yearTransactions.stream()
                .collect(Collectors.groupingBy(
                        transaction -> transaction.getCreatedAt().getMonthValue(),
                        Collectors.summingDouble(TransactionDto::getTotalAmount)
                ));

        // Prepare data for chart
        List<String> months = List.of(
                "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
                "Jul", "Agt", "Sep", "Okt", "Nov", "Des"
        );

        List<Double> sales = IntStream.rangeClosed(1, 12)
                .mapToDouble(month -> monthlySales.getOrDefault(month, 0.0))
                .boxed()
                .collect(Collectors.toList());

        // Update chart
        monthlyChart.updateCategorySeries("Penjualan", months, sales, null);

        // Refresh chart panel
        chartPanel.revalidate();
        chartPanel.repaint();
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        refreshData();
    }

    private void setupRefreshTimer() {
        refreshTimer = new Timer(300000, new ActionListener() { // Refresh every 5 minutes
            @Override
            public void actionPerformed(ActionEvent e) {
                loadStatistics();
            }
        });
        refreshTimer.start();
    }

    public void refreshData() {
        loadStatistics();
    }

    public void stopRefreshTimer() {
        if (refreshTimer != null) {
            refreshTimer.stop();
        }
    }
}