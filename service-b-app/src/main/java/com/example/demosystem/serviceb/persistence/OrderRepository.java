package com.example.demosystem.serviceb.persistence;

import com.example.demosystem.serviceb.service.CreateOrderCommand;
import com.example.demosystem.serviceb.service.Order;
import jakarta.enterprise.context.ApplicationScoped;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class OrderRepository {

    private static final String INSERT_SQL = """
            insert into orders (customer_name, product_name, quantity, created_at)
            values (?, ?, ?, current_timestamp)
            """;
    private static final String LIST_SQL = """
            select id, customer_name, product_name, quantity, created_at
            from orders
            order by id
            """;
    private static final String DELETE_SQL = "delete from orders where id = ?";

    private final DataSource dataSource;

    public OrderRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public Order create(CreateOrderCommand command) throws SQLException {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, command.customerName().trim());
            statement.setString(2, command.productName().trim());
            statement.setInt(3, command.quantity());
            statement.executeUpdate();

            try (ResultSet resultSet = statement.getGeneratedKeys()) {
                resultSet.next();
                long id = resultSet.getLong(1);
                return findById(connection, id);
            }
        }
    }

    public List<Order> listAll() throws SQLException {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(LIST_SQL);
             ResultSet resultSet = statement.executeQuery()) {
            List<Order> orders = new ArrayList<>();
            while (resultSet.next()) {
                orders.add(map(resultSet));
            }
            return orders;
        }
    }

    public boolean deleteById(long id) throws SQLException {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_SQL)) {
            statement.setLong(1, id);
            return statement.executeUpdate() > 0;
        }
    }

    private Order findById(Connection connection, long id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "select id, customer_name, product_name, quantity, created_at from orders where id = ?")) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return map(resultSet);
            }
        }
    }

    private Order map(ResultSet resultSet) throws SQLException {
        return new Order(
                resultSet.getLong("id"),
                resultSet.getString("customer_name"),
                resultSet.getString("product_name"),
                resultSet.getInt("quantity"),
                resultSet.getObject("created_at", OffsetDateTime.class)
        );
    }
}
