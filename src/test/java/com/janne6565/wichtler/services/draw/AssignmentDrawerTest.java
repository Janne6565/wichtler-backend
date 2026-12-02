package com.janne6565.wichtler.services.draw;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.janne6565.wichtler.model.core.RollBlocker;
import com.janne6565.wichtler.services.draw.AssignmentDrawer.Pair;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

class AssignmentDrawerTest {

    private final AssignmentDrawer drawer = new AssignmentDrawer(new Random());

    @Test
    void check_fewerThanThree_isTooFew() {
        assertThat(drawer.check(List.of("a", "b"), Set.of()))
                .satisfies(f -> {
                    assertThat(f.possible()).isFalse();
                    assertThat(f.blocker()).isEqualTo(RollBlocker.TOO_FEW);
                });
    }

    @Test
    void check_memberExcludedFromEverybody_namesThatMember() {
        // Lena may draw neither Mira nor Ben.
        Set<Pair<String>> exclusions = Set.of(Pair.of("Mira", "Lena"), Pair.of("Lena", "Ben"));

        assertThat(drawer.check(List.of("Mira", "Lena", "Ben"), exclusions))
                .satisfies(f -> {
                    assertThat(f.blocker()).isEqualTo(RollBlocker.MEMBER_BLOCKED);
                    assertThat(f.blockedMember()).isEqualTo("Lena");
                });
    }

    @Test
    void check_everyoneHasSomeoneButNoDistribution_isNoDistribution() {
        // a, b, c may only give to d, and d is a single receiver.
        List<String> members = List.of("a", "b", "c", "d");
        Set<Pair<String>> exclusions = Set.of(Pair.of("a", "b"), Pair.of("a", "c"), Pair.of("b", "c"));

        assertThat(drawer.check(members, exclusions).blocker()).isEqualTo(RollBlocker.NO_DISTRIBUTION);
    }

    @Test
    void draw_impossible_throws() {
        assertThatThrownBy(() -> drawer.draw(List.of("a", "b"), Set.of()))
                .isInstanceOf(IllegalStateException.class);
    }

    @RepeatedTest(50)
    void draw_respectsRulesAndIsAPermutation() {
        List<String> members = List.of("Mira", "Lena", "Ben", "Aylin", "Tom", "Kalle", "Jonas");
        Set<Pair<String>> exclusions = Set.of(Pair.of("Lena", "Ben"), Pair.of("Aylin", "Tom"));

        Map<String, String> result = drawer.draw(members, exclusions);

        assertThat(result).hasSize(members.size());
        assertThat(new HashSet<>(result.values())).containsExactlyInAnyOrderElementsOf(members);
        result.forEach((giver, receiver) -> {
            assertThat(receiver).isNotEqualTo(giver);
            assertThat(exclusions).doesNotContain(Pair.of(giver, receiver));
        });
    }

    @RepeatedTest(20)
    void draw_withoutConstraints_isOneSingleCircle() {
        List<String> members = List.of("a", "b", "c", "d", "e", "f");

        Map<String, String> result = drawer.draw(members, Set.of());

        Set<String> seen = new HashSet<>();
        String current = "a";
        while (seen.add(current)) {
            current = result.get(current);
        }
        assertThat(seen).hasSize(members.size());
    }

    @Test
    void pair_isUnordered() {
        assertThat(Pair.of("a", "b")).isEqualTo(Pair.of("b", "a")).hasSameHashCodeAs(Pair.of("b", "a"));
    }
}
