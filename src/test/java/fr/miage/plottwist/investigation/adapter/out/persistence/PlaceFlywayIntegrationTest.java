package fr.miage.plottwist.investigation.adapter.out.persistence;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:f2it;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=validate",
        "spring.flyway.enabled=true",
        "spring.flyway.locations=classpath:db/migration"
})
@TestPropertySource(properties = "spring.test.database.replace=NONE")
class PlaceFlywayIntegrationTest {

    @Autowired
    private PlaceRepository placeRepository;

    @Autowired
    private DoorwayRepository doorwayRepository;

    @Test
    void migrationsChargentLesCinqPiecesEtLesCinqPassages() {
        assertThat(placeRepository.count()).isEqualTo(5);
        assertThat(doorwayRepository.count()).isEqualTo(5);

        PlaceEntity scene = placeRepository.findById("r1").orElseThrow();
        assertThat(scene.getName()).isEqualTo("La scène");

        PlaceEntity foyer = placeRepository.findById("r5").orElseThrow();
        assertThat(foyer.getName()).isEqualTo("Le foyer");
        assertThat(foyer.getFloor()).isZero();

        assertThat(placeRepository.findById("cave")).isEmpty();
    }
}
