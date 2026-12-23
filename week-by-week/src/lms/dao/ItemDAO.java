package lms.dao;

import lms.exception.DataAccessException;
import lms.model.LibraryItem;
import lms.model.Book;
import lms.model.DVD;
import lms.model.Magazine;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ItemDAO{
    public void insert(LibraryItem item){
        String sql = """
                INSERT INTO items (id, type, title, detail)
                VALUES (?, ?, ?, ?)
                """;
        String type = item.getClass().getSimpleName();
        String detail = "";
        if(item instanceof Book book){
            detail = book.getAuthor();
        }else if (item instanceof DVD dvd){
            detail = String.valueOf(dvd.getDurationMinutes());
        }else if (item instanceof Magazine magazine){
            detail = String.valueOf(magazine.getIssueNumber());
        }
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)){
            statement.setString(1, item.getId());
            statement.setString(2, type);
            statement.setString(3, item.getTitle());
            statement.setString(4, detail);
            statement.executeUpdate();
        }catch (SQLException e) {
            throw new DataAccessException("Failed to insert library item", e);
        }
    }
    public List<LibraryItem> findAll(){
        List<LibraryItem> items = new ArrayList<>();
        String sql = "SELECT id, type, title, detail FROM items";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()){
            while (resultSet.next()){
                String id=resultSet.getString("id");
                String type=resultSet.getString("type");
                String title=resultSet.getString("title");
                String detail=resultSet.getString("detail");
                LibraryItem item;
                switch(type){
                    case "Book":
                        item = new Book(id, title, detail);
                        break;
                    case "DVD":
                        item = new DVD(id, title, Integer.parseInt(detail));
                        break;
                    case "Magazine":
                        item = new Magazine(id, title, Integer.parseInt(detail));
                        break;
                    default:
                        throw new SQLException("Unknown item type: " + type);
                }
                items.add(item);
            }
        }catch(SQLException | NumberFormatException e){
            throw new DataAccessException("Failed to retrieve library items",e);
        }
        return items;
    }
}
