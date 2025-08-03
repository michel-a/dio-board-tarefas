package com.malves;

import com.malves.persistence.config.ConnectionConfig;
import com.malves.persistence.migration.MigrationStrategy;
import com.malves.ui.MainMenu;

import java.sql.Connection;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {
        try(Connection connection = ConnectionConfig.getConnection()) {
            new MigrationStrategy(connection).executeMigration();
            new MainMenu().execute();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}