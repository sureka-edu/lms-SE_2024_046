package lms.dao;

import lms.exception.DataAccessException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LoanDAO{
    public record OpenLoan(String itemId, String memberId) {
    }
    public record LoanHistory(
            String borrowedAt,
            String itemTitle,
            String memberName,
            String returnedAt
    ) {
    }
    public void recordLoan(String itemId, String memberId) {
        String sql = """
                INSERT INTO loans (item_id, member_id)
                VALUES (?, ?)
                """;
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)){
            statement.setString(1, itemId);
            statement.setString(2, memberId);
            statement.executeUpdate();
        }catch (SQLException e) {
            throw new DataAccessException("Failed to record loan", e);
        }
    }
    public void recordReturn(String itemId) {
        String sql = """
                UPDATE loans
                SET returned_at = CURRENT_TIMESTAMP
                WHERE item_id = ?
                AND returned_at IS NULL
                """;
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)){
            statement.setString(1, itemId);
            int rowsUpdated = statement.executeUpdate();
            if(rowsUpdated == 0){
                throw new DataAccessException(
                        "No active loan found for item: " + itemId,
                        null
                );
            }
        }catch (SQLException e){
            throw new DataAccessException("Failed to record return", e);
        }
    }
    public List<OpenLoan> findOpenLoans(){
        List<OpenLoan> loans = new ArrayList<>();
        String sql = """
                SELECT item_id, member_id
                FROM loans
                WHERE returned_at IS NULL
                """;
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while(resultSet.next()){
                loans.add(new OpenLoan(
                        resultSet.getString("item_id"),
                        resultSet.getString("member_id")
                ));
            }
        }catch (SQLException e) {
            throw new DataAccessException("Failed to retrieve open loans", e);
        }
        return loans;
    }
    public List<LoanHistory> history() {
        List<LoanHistory> history = new ArrayList<>();
        String sql = """
                SELECT
                    loans.borrowed_at,
                    items.title,
                    members.name,
                    loans.returned_at
                FROM loans
                JOIN items ON loans.item_id = items.id
                JOIN members ON loans.member_id = members.id
                ORDER BY loans.borrowed_at DESC
                """;
        try(Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery()){
            while (resultSet.next()){
                history.add(new LoanHistory(
                        resultSet.getString("borrowed_at"),
                        resultSet.getString("title"),
                        resultSet.getString("name"),
                        resultSet.getString("returned_at")
                ));
            }
        }catch (SQLException e){
            throw new DataAccessException("Failed to retrieve loan history",e);
        }
        return history;
    }
    public int countOverdue(int days){
        String sql = """
            SELECT COUNT(*)
            FROM loans
            WHERE returned_at IS NULL
            AND borrowed_at < datetime('now', ?)
            """;
        try(Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)){
            statement.setString(1, "-" + days + " days");
            try(ResultSet resultSet=statement.executeQuery()){
                if (resultSet.next()){
                    return resultSet.getInt(1);
                }
            }
        }catch(SQLException e){
            throw new DataAccessException("Failed to count overdue loans", e);
        }
        return 0;
    }
}
