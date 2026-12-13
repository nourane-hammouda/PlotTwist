package fr.miage.plottwist.investigation.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class AllenRelationTest {

    private static final Instant T0 = Instant.parse("2026-03-14T21:00:00Z");
    private static final TimeInterval B = iv(30, 60);

    private static TimeInterval iv(int startMinute, int endMinute) {
        return new TimeInterval(T0.plusSeconds(startMinute * 60L), T0.plusSeconds(endMinute * 60L));
    }

    /** Chaque ligne : relation attendue, et un intervalle a comparé à B = [30, 60]. */
    static Stream<Arguments> cases() {
        return Stream.of(
                Arguments.of(AllenRelation.BEFORE, 0, 20),
                Arguments.of(AllenRelation.MEETS, 0, 30),
                Arguments.of(AllenRelation.OVERLAPS, 0, 45),
                Arguments.of(AllenRelation.STARTS, 30, 45),
                Arguments.of(AllenRelation.DURING, 35, 50),
                Arguments.of(AllenRelation.FINISHES, 40, 60),
                Arguments.of(AllenRelation.EQUALS, 30, 60),
                Arguments.of(AllenRelation.AFTER, 70, 90),
                Arguments.of(AllenRelation.MET_BY, 60, 90),
                Arguments.of(AllenRelation.OVERLAPPED_BY, 45, 90),
                Arguments.of(AllenRelation.STARTED_BY, 30, 90),
                Arguments.of(AllenRelation.CONTAINS, 20, 70),
                Arguments.of(AllenRelation.FINISHED_BY, 20, 60));
    }

    @ParameterizedTest(name = "[{1},{2}] par rapport à [30,60] = {0}")
    @MethodSource("cases")
    void computesEachOfTheThirteenRelations(AllenRelation expected, int start, int end) {
        assertThat(AllenRelation.between(iv(start, end), B)).isEqualTo(expected);
    }

    @ParameterizedTest
    @MethodSource("cases")
    void swappingTheIntervalsGivesTheInverseRelation(AllenRelation expected, int start, int end) {
        assertThat(AllenRelation.between(B, iv(start, end))).isEqualTo(expected.inverse());
    }

    @Test
    void onlyBeforeMeetsAfterAndMetByShareNoTime() {
        assertThat(AllenRelation.values())
                .filteredOn(relation -> !relation.sharesTime())
                .containsExactlyInAnyOrder(
                        AllenRelation.BEFORE, AllenRelation.MEETS,
                        AllenRelation.AFTER, AllenRelation.MET_BY);
    }

    @Test
    void anIntervalMustStartBeforeItEnds() {
        assertThatThrownBy(() -> iv(30, 30)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> iv(40, 30)).isInstanceOf(IllegalArgumentException.class);
    }
}
