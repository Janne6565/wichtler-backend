package com.janne6565.wichtler.services.core;

import com.janne6565.wichtler.configuration.WichtlerProperties;
import com.janne6565.wichtler.repository.WichtelSessionRepository;
import java.security.SecureRandom;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Component;

/** Codes made of words: invite codes like "frosty-otter" and one-time passwords like "zimt-lampe-58". */
@Component
public class WordCodeGenerator {

    private static final int INVITE_ATTEMPTS = 50;

    private final SecureRandom random = new SecureRandom();
    private final List<String> adjectives;
    private final List<String> nouns;
    private final List<String> passwordWords;
    private final WichtelSessionRepository sessionRepository;

    public WordCodeGenerator(WichtlerProperties properties, WichtelSessionRepository sessionRepository) {
        this.adjectives = normalise(properties.inviteWords().adjectives());
        this.nouns = normalise(properties.inviteWords().nouns());
        this.passwordWords = normalise(properties.oneTimePasswordWords());
        this.sessionRepository = sessionRepository;
    }

    /** A code no session has used yet. Falls back to a numeric suffix once the pairs run thin. */
    public String newInviteCode() {
        for (int attempt = 0; attempt < INVITE_ATTEMPTS; attempt++) {
            String code = pick(adjectives) + "-" + pick(nouns);
            if (!sessionRepository.existsByInviteCode(code)) {
                return code;
            }
        }
        String code;
        do {
            code = pick(adjectives) + "-" + pick(nouns) + "-" + (10 + random.nextInt(90));
        } while (sessionRepository.existsByInviteCode(code));
        return code;
    }

    public String newOneTimePassword() {
        String first = pick(passwordWords);
        String second;
        do {
            second = pick(passwordWords);
        } while (second.equals(first));
        return first + "-" + second + "-" + (10 + random.nextInt(90));
    }

    /** Codes are matched case-insensitively and with surrounding whitespace ignored. */
    public static String normaliseCode(String code) {
        return code == null ? "" : code.strip().toLowerCase(Locale.ROOT);
    }

    private String pick(List<String> words) {
        return words.get(random.nextInt(words.size()));
    }

    private static List<String> normalise(List<String> words) {
        return words.stream().map(w -> w.strip().toLowerCase(Locale.ROOT)).filter(w -> !w.isEmpty()).distinct().toList();
    }
}
