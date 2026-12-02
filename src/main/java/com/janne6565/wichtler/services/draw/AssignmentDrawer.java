package com.janne6565.wichtler.services.draw;

import com.janne6565.wichtler.model.core.RollBlocker;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * Draws who gives to whom. Pure: no Spring, no database, randomness injected.
 *
 * <p>Rules: nobody draws themselves, and an excluded pair never draws each other in either
 * direction. Within those rules the drawer prefers, in order:
 * <ol>
 *   <li>one single circle through everybody, so no small group can work out the rest;</li>
 *   <li>otherwise any distribution without a pair that draws each other (A gives B, B gives A);</li>
 *   <li>otherwise any valid distribution at all.</li>
 * </ol>
 *
 * <p>Feasibility is a perfect bipartite matching (givers to receivers), so it is decided exactly
 * in polynomial time rather than by a search that could hang on an unlucky set of exclusions.
 */
public final class AssignmentDrawer {

    public static final int MIN_MEMBERS = 3;

    private static final int CYCLE_ATTEMPTS = 2_000;
    private static final int MATCHING_ATTEMPTS = 200;

    private final Random random;

    public AssignmentDrawer(Random random) {
        this.random = random;
    }

    /** Checks the rules without drawing. {@code blockedMember} is set only for MEMBER_BLOCKED. */
    public <T> Feasibility<T> check(List<T> members, Set<Pair<T>> exclusions) {
        if (members.size() < MIN_MEMBERS) {
            return Feasibility.blocked(RollBlocker.TOO_FEW, null);
        }
        Map<T, List<T>> allowed = allowedReceivers(members, exclusions);
        for (T member : members) {
            if (allowed.get(member).isEmpty()) {
                return Feasibility.blocked(RollBlocker.MEMBER_BLOCKED, member);
            }
        }
        if (perfectMatching(members, allowed) == null) {
            return Feasibility.blocked(RollBlocker.NO_DISTRIBUTION, null);
        }
        return Feasibility.ok();
    }

    /**
     * Draws a distribution, giver to receiver.
     *
     * @throws IllegalStateException if {@link #check} would report a blocker; call it first.
     */
    public <T> Map<T, T> draw(List<T> members, Set<Pair<T>> exclusions) {
        Feasibility<T> feasibility = check(members, exclusions);
        if (!feasibility.possible()) {
            throw new IllegalStateException("No valid distribution: " + feasibility.blocker());
        }
        Map<T, List<T>> allowed = allowedReceivers(members, exclusions);

        Map<T, T> cycle = singleCycle(members, allowed);
        if (cycle != null) {
            return cycle;
        }

        Map<T, T> fallback = null;
        for (int attempt = 0; attempt < MATCHING_ATTEMPTS; attempt++) {
            Map<T, T> matching = perfectMatching(members, shuffledCopy(allowed));
            if (matching == null) {
                continue;
            }
            if (!hasMutualPair(matching)) {
                return matching;
            }
            if (fallback == null) {
                fallback = matching;
            }
        }
        if (fallback == null) {
            // check() found a matching, so a deterministic one always exists.
            fallback = perfectMatching(members, allowed);
        }
        return fallback;
    }

    private <T> Map<T, List<T>> allowedReceivers(List<T> members, Set<Pair<T>> exclusions) {
        Map<T, List<T>> allowed = new HashMap<>();
        for (T giver : members) {
            List<T> receivers = new ArrayList<>();
            for (T receiver : members) {
                if (!giver.equals(receiver) && !exclusions.contains(Pair.of(giver, receiver))) {
                    receivers.add(receiver);
                }
            }
            allowed.put(giver, receivers);
        }
        return allowed;
    }

    private <T> Map<T, T> singleCycle(List<T> members, Map<T, List<T>> allowed) {
        Map<T, Set<T>> allowedSets = new HashMap<>();
        allowed.forEach((giver, receivers) -> allowedSets.put(giver, new HashSet<>(receivers)));
        List<T> order = new ArrayList<>(members);
        for (int attempt = 0; attempt < CYCLE_ATTEMPTS; attempt++) {
            Collections.shuffle(order, random);
            if (isValidCycle(order, allowedSets)) {
                Map<T, T> result = new HashMap<>();
                for (int i = 0; i < order.size(); i++) {
                    result.put(order.get(i), order.get((i + 1) % order.size()));
                }
                return result;
            }
        }
        return null;
    }

    private <T> boolean isValidCycle(List<T> order, Map<T, Set<T>> allowed) {
        for (int i = 0; i < order.size(); i++) {
            if (!allowed.get(order.get(i)).contains(order.get((i + 1) % order.size()))) {
                return false;
            }
        }
        return true;
    }

    private <T> Map<T, List<T>> shuffledCopy(Map<T, List<T>> allowed) {
        Map<T, List<T>> copy = new HashMap<>();
        allowed.forEach((giver, receivers) -> {
            List<T> shuffled = new ArrayList<>(receivers);
            Collections.shuffle(shuffled, random);
            copy.put(giver, shuffled);
        });
        return copy;
    }

    /** Kuhn's augmenting paths. Returns giver to receiver, or null if not everyone can be matched. */
    private <T> Map<T, T> perfectMatching(List<T> members, Map<T, List<T>> allowed) {
        List<T> givers = new ArrayList<>(members);
        Collections.shuffle(givers, random);
        Map<T, T> receiverToGiver = new HashMap<>();
        for (T giver : givers) {
            if (!augment(giver, allowed, receiverToGiver, new HashSet<>())) {
                return null;
            }
        }
        Map<T, T> result = new HashMap<>();
        receiverToGiver.forEach((receiver, giver) -> result.put(giver, receiver));
        return result;
    }

    private <T> boolean augment(T giver, Map<T, List<T>> allowed, Map<T, T> receiverToGiver, Set<T> visited) {
        for (T receiver : allowed.get(giver)) {
            if (!visited.add(receiver)) {
                continue;
            }
            T current = receiverToGiver.get(receiver);
            if (current == null || augment(current, allowed, receiverToGiver, visited)) {
                receiverToGiver.put(receiver, giver);
                return true;
            }
        }
        return false;
    }

    private <T> boolean hasMutualPair(Map<T, T> matching) {
        for (Map.Entry<T, T> entry : matching.entrySet()) {
            if (entry.getKey().equals(matching.get(entry.getValue()))) {
                return true;
            }
        }
        return false;
    }

    /** An unordered pair: {@code Pair.of(a, b).equals(Pair.of(b, a))}. */
    public record Pair<T>(T first, T second) {

        public static <T> Pair<T> of(T a, T b) {
            return new Pair<>(a, b);
        }

        @Override
        public boolean equals(Object other) {
            if (!(other instanceof Pair<?> pair)) {
                return false;
            }
            return (first.equals(pair.first) && second.equals(pair.second))
                    || (first.equals(pair.second) && second.equals(pair.first));
        }

        @Override
        public int hashCode() {
            return first.hashCode() ^ second.hashCode();
        }
    }

    public record Feasibility<T>(boolean possible, RollBlocker blocker, T blockedMember) {

        static <T> Feasibility<T> ok() {
            return new Feasibility<>(true, null, null);
        }

        static <T> Feasibility<T> blocked(RollBlocker blocker, T member) {
            return new Feasibility<>(false, blocker, member);
        }
    }
}
