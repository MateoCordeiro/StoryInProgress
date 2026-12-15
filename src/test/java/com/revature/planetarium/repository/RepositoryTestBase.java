package com.revature.planetarium.repository;

import java.io.IOException;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

import com.revature.planetarium.utility.AppConfig;
import com.revature.planetarium.utility.test.Utility;

/**
 * Base class for repository (DAO) integration tests.
 *
 * Points the app at a throwaway SQLite file under target/ so tests never touch
 * a real database, and reloads the seed data (setup-reset.sql) before every test.
 */
public abstract class RepositoryTestBase {

    protected static final String TEST_DATABASE_URL = "jdbc:sqlite:target/planetarium-test.db";

    @BeforeAll
    static void configureTestDatabase() {
        AppConfig.DATABASE_URL = TEST_DATABASE_URL;
    }

    @BeforeEach
    void resetDatabase() throws IOException {
        Utility.resetTestDatabase();
    }
}
