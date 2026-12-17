package com.sumaya.expensetracker.ui;

import com.sumaya.expensetracker.model.Category;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Spending summary: headline figures plus a breakdown bar for each category. */
class SummaryPanel extends JPanel {

    private final JLabel titleLabel = new JLabel();
    private final JLabel totalValue = statValue();
    private final JLabel countValue = statValue();
    private final JLabel averageValue = statValue();
    private final JLabel topValue = statValue();
    private final BreakdownChart chart = new BreakdownChart();

    SummaryPanel() {
        super(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 18f));

        JPanel stats = new JPanel(new GridLayout(1, 4, 12, 0));
        stats.add(statCard("Total spent", totalValue));
        stats.add(statCard("Expenses", countValue));
        stats.add(statCard("Average per expense", averageValue));
        stats.add(statCard("Biggest category", topValue));

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.add(titleLabel, BorderLayout.NORTH);
        top.add(stats, BorderLayout.CENTER);

        JLabel chartTitle = new JLabel("Spending by category");
        chartTitle.setFont(chartTitle.getFont().deriveFont(Font.BOLD, 14f));
        JPanel chartBox = new JPanel(new BorderLayout(0, 8));
        chartBox.add(chartTitle, BorderLayout.NORTH);
        chartBox.add(new JScrollPane(chart), BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(chartBox, BorderLayout.CENTER);
    }

    void update(YearMonth month, Map<Category, BigDecimal> totals, int count) {
        titleLabel.setText("Summary — " + Formats.month(month));

        BigDecimal total = totals.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        totalValue.setText(Formats.money(total));
        countValue.setText(String.valueOf(count));
        averageValue.setText(count == 0 ? "—"
                : Formats.money(total.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP)));
        topValue.setText(totals.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(e -> e.getKey().getLabel())
                .orElse("—"));

        List<Map.Entry<Category, BigDecimal>> rows = new ArrayList<>(totals.entrySet());
        rows.sort(Map.Entry.<Category, BigDecimal>comparingByValue().reversed());
        chart.setData(rows, total);
    }

    private static JLabel statValue() {
        JLabel l = new JLabel("—");
        l.setFont(l.getFont().deriveFont(Font.BOLD, 17f));
        return l;
    }

    private static JPanel statCard(String caption, JLabel value) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xDDDDDD)),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        card.setBackground(Color.WHITE);
        JLabel cap = new JLabel(caption);
        cap.setForeground(new Color(0x666666));
        card.add(cap, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    /** Custom-painted horizontal bar chart: one row per category, longest first. */
    private static class BreakdownChart extends JPanel {
        private static final int ROW_HEIGHT = 34;
        private static final int LABEL_WIDTH = 140;
        private static final int VALUE_WIDTH = 170;

        private List<Map.Entry<Category, BigDecimal>> rows = List.of();
        private BigDecimal total = BigDecimal.ZERO;

        BreakdownChart() {
            setBackground(Color.WHITE);
        }

        void setData(List<Map.Entry<Category, BigDecimal>> rows, BigDecimal total) {
            this.rows = rows;
            this.total = total;
            revalidate();
            repaint();
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(500, Math.max(120, rows.size() * ROW_HEIGHT + 20));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            if (rows.isEmpty()) {
                g2.setColor(Color.GRAY);
                g2.drawString("No expenses recorded for this period yet.", 16, 30);
                g2.dispose();
                return;
            }

            BigDecimal max = rows.get(0).getValue();
            int barMax = Math.max(40, getWidth() - LABEL_WIDTH - VALUE_WIDTH - 32);
            FontMetrics fm = g2.getFontMetrics();
            int y = 10;
            for (Map.Entry<Category, BigDecimal> row : rows) {
                int textY = y + (ROW_HEIGHT + fm.getAscent()) / 2 - 3;
                g2.setColor(Color.DARK_GRAY);
                g2.drawString(row.getKey().getLabel(), 16, textY);

                int barWidth = Math.max(3, row.getValue().multiply(BigDecimal.valueOf(barMax))
                        .divide(max, 0, RoundingMode.HALF_UP).intValue());
                g2.setColor(row.getKey().getColor());
                g2.fillRoundRect(16 + LABEL_WIDTH, y + 7, barWidth, ROW_HEIGHT - 14, 6, 6);

                String pct = row.getValue().multiply(BigDecimal.valueOf(100))
                        .divide(total, 1, RoundingMode.HALF_UP) + "%";
                g2.setColor(Color.DARK_GRAY);
                g2.drawString(Formats.money(row.getValue()) + "  (" + pct + ")",
                        16 + LABEL_WIDTH + barWidth + 10, textY);
                y += ROW_HEIGHT;
            }
            g2.dispose();
        }
    }
}
