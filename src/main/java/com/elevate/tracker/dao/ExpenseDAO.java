package com.elevate.tracker.dao;

import com.elevate.tracker.database.DatabaseManager;
import com.elevate.tracker.model.Expense;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ExpenseDAO {

    public static class CategorySummary {
        private String categoryName;
        private String categoryColor;
        private double totalAmount;

        public CategorySummary(String categoryName, String categoryColor, double totalAmount) {
            this.categoryName = categoryName;
            this.categoryColor = categoryColor;
            this.totalAmount = totalAmount;
        }

        public String getCategoryName() { return categoryName; }
        public String getCategoryColor() { return categoryColor; }
        public double getTotalAmount() { return totalAmount; }
    }

    public static class MonthlySummary {
        private String month;
        private double totalAmount;

        public MonthlySummary(String month, double totalAmount) {
            this.month = month;
            this.totalAmount = totalAmount;
        }

        public String getMonth() { return month; }
        public double getTotalAmount() { return totalAmount; }
    }

    public List<Expense> getAllExpenses() {
        return getExpensesByFilter(null, null, null);
    }

    public List<Expense> getExpensesByFilter(Integer categoryId, String yearMonth, String searchKeyword) {
        List<Expense> expenses = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT e.id, e.category_id, e.amount, e.date, e.description, c.name AS category_name, c.color AS category_color " +
                "FROM expenses e " +
                "JOIN categories c ON e.category_id = c.id " +
                "WHERE 1=1"
        );

        List<Object> params = new ArrayList<>();

        if (categoryId != null && categoryId > 0) {
            sql.append(" AND e.category_id = ?");
            params.add(categoryId);
        }
        if (yearMonth != null && !yearMonth.isEmpty()) {
            sql.append(" AND strftime('%Y-%m', e.date) = ?");
            params.add(yearMonth);
        }
        if (searchKeyword != null && !searchKeyword.trim().isEmpty()) {
            sql.append(" AND (e.description LIKE ? OR c.name LIKE ?)");
            String wildcardPattern = "%" + searchKeyword.trim() + "%";
            params.add(wildcardPattern);
            params.add(wildcardPattern);
        }

        sql.append(" ORDER BY e.date DESC, e.id DESC;");

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
            
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Expense exp = new Expense(
                            rs.getInt("id"),
                            rs.getInt("category_id"),
                            rs.getDouble("amount"),
                            rs.getString("date"),
                            rs.getString("description")
                    );
                    exp.setCategoryName(rs.getString("category_name"));
                    exp.setCategoryColor(rs.getString("category_color"));
                    expenses.add(exp);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return expenses;
    }

    public boolean insertExpense(Expense expense) {
        String sql = "INSERT INTO expenses (category_id, amount, date, description) VALUES (?, ?, ?, ?);";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, expense.getCategoryId());
            pstmt.setDouble(2, expense.getAmount());
            pstmt.setString(3, expense.getDate());
            pstmt.setString(4, expense.getDescription());
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        expense.setId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateExpense(Expense expense) {
        String sql = "UPDATE expenses SET category_id = ?, amount = ?, date = ?, description = ? WHERE id = ?;";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, expense.getCategoryId());
            pstmt.setDouble(2, expense.getAmount());
            pstmt.setString(3, expense.getDate());
            pstmt.setString(4, expense.getDescription());
            pstmt.setInt(5, expense.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteExpense(int expenseId) {
        String sql = "DELETE FROM expenses WHERE id = ?;";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, expenseId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<CategorySummary> getMonthlyCategorySummary(String yearMonth) {
        List<CategorySummary> summary = new ArrayList<>();
        String sql = "SELECT c.name AS category_name, c.color AS category_color, SUM(e.amount) AS total_amount " +
                "FROM expenses e " +
                "JOIN categories c ON e.category_id = c.id " +
                "WHERE strftime('%Y-%m', e.date) = ? " +
                "GROUP BY c.id " +
                "ORDER BY total_amount DESC;";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, yearMonth);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    summary.add(new CategorySummary(
                            rs.getString("category_name"),
                            rs.getString("category_color"),
                            rs.getDouble("total_amount")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return summary;
    }

    public List<MonthlySummary> getLast6MonthsSummary() {
        List<MonthlySummary> summary = new ArrayList<>();
        String sql = "SELECT strftime('%Y-%m', date) AS month, SUM(amount) AS total_amount " +
                "FROM expenses " +
                "GROUP BY month " +
                "ORDER BY month DESC " +
                "LIMIT 6;";
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                summary.add(new MonthlySummary(
                        rs.getString("month"),
                        rs.getDouble("total_amount")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        List<MonthlySummary> chronological = new ArrayList<>();
        for (int i = summary.size() - 1; i >= 0; i--) {
            chronological.add(summary.get(i));
        }
        return chronological;
    }
}
