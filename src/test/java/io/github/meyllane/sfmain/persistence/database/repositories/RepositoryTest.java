package io.github.meyllane.sfmain.persistence.database.repositories;

import io.github.meyllane.sfmain.SFMain;
import io.github.meyllane.sfmain.application.loaders.DatabaseFactory;
import io.github.meyllane.sfmain.application.models.Profile;
import io.github.meyllane.sfmain.persistence.database.entities.ProfileEntity;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RepositoryTest {
    SessionFactory sessionFactory = DatabaseFactory.create(
            "jdbc:h2:mem:test;MODE=MySQL;DB_CLOSE_DELAY=-1",
            "root",
            "",
            SFMain.class.getClassLoader()
    );

    @Test
    @DisplayName("random")
    void test(){
        assertEquals(1, 1);
    }
}