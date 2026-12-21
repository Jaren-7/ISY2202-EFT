package com.isy2202.duocplay.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.jdbi.v3.core.Jdbi;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

class JdbiConfigTest {

    @Test
    void creaJdbiConElDataSource() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource("jdbc:h2:mem:jdbi_config;MODE=Oracle");

        Jdbi jdbi = new JdbiConfig().jdbi(dataSource);

        int resultado = jdbi.withHandle(handle -> handle.createQuery("SELECT 1 FROM DUAL").mapTo(int.class).one());
        assertEquals(1, resultado);
    }
}
