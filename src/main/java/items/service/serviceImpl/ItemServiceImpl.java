
package items.service.serviceImpl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import javax.sql.DataSource;

import items.model.Item;
import items.service.ItemService;

/**
 * Provides database operations for Item entities.
 *
 * This class implements the ItemService interface
 * and uses JDBC with a DataSource to access the database.
 *
 */
public class ItemServiceImpl implements ItemService {

    private static final String SELECT_ALL_ITEMS =
            "SELECT ID, NAME, PRICE, TOTAL_NUMBER FROM ITEM";

    private static final String SELECT_ITEM_BY_ID =
            "SELECT ID, NAME, PRICE, TOTAL_NUMBER FROM ITEM WHERE ID = ?";

    private static final String INSERT_ITEM =
            "INSERT INTO ITEM (NAME, PRICE, TOTAL_NUMBER) VALUES (?, ?, ?)";

    private static final String UPDATE_ITEM =
            "UPDATE ITEM SET NAME = ?, PRICE = ?, TOTAL_NUMBER = ? WHERE ID = ?";

    private static final String DELETE_ITEM =
            "DELETE FROM ITEM WHERE ID = ?";

    private final DataSource dataSource;

    /**
     * Creates an ItemServiceImpl using the provided DataSource.
     *
     * @param dataSource database connection provider
     * @throws IllegalArgumentException if dataSource is null
     */
    public ItemServiceImpl(DataSource dataSource) {

        if (Objects.isNull(dataSource)) {
            throw new IllegalArgumentException("Missing DataSource");
        }

        this.dataSource = dataSource;
    }

    /**
     * Retrieves all items from the database.
     *
     * @return list of items
     * @throws RuntimeException if a database error occurs
     */
    @Override
    public List<Item> getItems() {

        List<Item> items = new ArrayList<>();

        try (
            Connection connection = dataSource.getConnection();
            PreparedStatement statement =
                    connection.prepareStatement(SELECT_ALL_ITEMS);
            ResultSet resultSet = statement.executeQuery()
        ) {

            while (resultSet.next()) {

                Item item = mapItem(resultSet);
                items.add(item);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to retrieve items", e);
        }

        return items;
    }

    /**
     * Retrieves an item using its ID.
     *
     * @param itemId item identifier
     * @return matching item, or null if it does not exist
     * @throws RuntimeException if a database error occurs
     */
    @Override
    public Item getItem(Long itemId) {

        if (Objects.isNull(itemId)) {
            return null;
        }

        try (
            Connection connection = dataSource.getConnection();
            PreparedStatement statement =
                    connection.prepareStatement(SELECT_ITEM_BY_ID)
        ) {

            statement.setLong(1, itemId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return mapItem(resultSet);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to retrieve item", e);
        }

        return null;
    }

    /**
     * Inserts a new item into the database.
     *
     * @param item item to insert
     * @return true if the item was inserted successfully
     * @throws RuntimeException if a database error occurs
     */
    @Override
    public boolean addtem(Item item) {

        if (Objects.isNull(item)) {
            return false;
        }

        try (
            Connection connection = dataSource.getConnection();
            PreparedStatement statement =
                    connection.prepareStatement(INSERT_ITEM)
        ) {

            statement.setString(1, item.getName());
            statement.setDouble(2, item.getPrice());
            statement.setInt(3, item.getTotalNumber());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to insert item", e);
        }
    }

    /**
     * Updates an existing item in the database.
     *
     * @param item item containing updated information
     * @return true if the item was updated successfully
     * @throws RuntimeException if a database error occurs
     */
    @Override
    public boolean updatetem(Item item) {

        if (Objects.isNull(item) || Objects.isNull(item.getId())) {
            return false;
        }

        try (
            Connection connection = dataSource.getConnection();
            PreparedStatement statement =
                    connection.prepareStatement(UPDATE_ITEM)
        ) {

            statement.setString(1, item.getName());
            statement.setDouble(2, item.getPrice());
            statement.setInt(3, item.getTotalNumber());
            statement.setLong(4, item.getId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to update item", e);
        }
    }

    /**
     * Deletes an item using its ID.
     *
     * @param itemId identifier of the item to delete
     * @return true if the item was deleted successfully
     * @throws RuntimeException if a database error occurs
     */
    @Override
    public boolean deleteItem(Long itemId) {

        if (Objects.isNull(itemId)) {
            return false;
        }

        try (
            Connection connection = dataSource.getConnection();
            PreparedStatement statement =
                    connection.prepareStatement(DELETE_ITEM)
        ) {

            statement.setLong(1, itemId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete item", e);
        }
    }

    /**
     * Maps the current ResultSet row to an Item object.
     *
     * @param resultSet result set positioned at a valid row
     * @return mapped item
     * @throws SQLException if a database access error occurs
     */
    private Item mapItem(ResultSet resultSet) throws SQLException {
 
        Item item = new Item();

        item.setId(resultSet.getLong("ID"));
        item.setName(resultSet.getString("NAME"));
        item.setPrice(resultSet.getDouble("PRICE"));
        item.setTotalNumber(resultSet.getInt("TOTAL_NUMBER"));

        return item;
    }
}
