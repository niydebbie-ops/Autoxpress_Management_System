
package com.autoxpress;

import java.sql.Connection;
import java.sql.SQLException;

import static com.autoxpress.DatabaseConnection.getConnection;

public class Main {

    public static void main(String[] args) throws SQLException {

        Connection connection = getConnection();

        if (connection != null) {
            System.out.println("AutoXpress application is ready!");

            try {
                connection.close();
                System.out.println("Database connection closed.");

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
