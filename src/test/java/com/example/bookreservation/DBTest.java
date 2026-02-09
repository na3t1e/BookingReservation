package com.example.bookreservation;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.bookreservation.base.BaseIntegrationTest;
import java.sql.Connection;
import java.sql.SQLException;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

class DBTest extends BaseIntegrationTest {

  @Autowired private ApplicationContext applicationContext;

  @Autowired private DataSource dataSource;

  @Test
  void contextLoads() {
    assertNotNull(applicationContext);
  }

  @Test
  void databaseConnectionWorks() throws SQLException {
    assertNotNull(dataSource);

    try (Connection connection = dataSource.getConnection()) {
      assertTrue(connection.isValid(2));
    }
  }
}
