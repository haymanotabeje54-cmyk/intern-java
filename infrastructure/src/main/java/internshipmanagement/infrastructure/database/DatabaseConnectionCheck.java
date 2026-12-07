package internshipmanagement.infrastructure.database;

import internshipmanagement.domain.*;
import internshipmanagement.application.*;
import internshipmanagement.infrastructure.*;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class DatabaseConnectionCheck {

    public static void main(String[] args) {

        System.out.println("Testing Java connection to MySQL...");

        try (Connection connection = DatabaseConnection.getConnection()) {

            System.out.println("SUCCESS: Java connected to MySQL!");

            try (Statement statement = connection.createStatement();
                 ResultSet result = statement.executeQuery(
                         "SELECT DATABASE(), VERSION()")) {

                if (result.next()) {
                    System.out.println(
                            "Database: " + result.getString(1)
                    );

                    System.out.println(
                            "MySQL Version: " + result.getString(2)
                    );
                }
            }

        } catch (Exception e) {
            System.out.println("DATABASE CONNECTION FAILED!");
            System.out.println("Reason: " + e.getMessage());
        }
    }
}