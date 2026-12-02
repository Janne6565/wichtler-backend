package com.janne6565.wichtler.model.exception;

import com.janne6565.wichtler.model.core.RollBlocker;
import java.util.HashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;

public class RollImpossibleException extends BaseException {

    public RollImpossibleException(RollBlocker blocker, String blockedMemberName) {
        super(HttpStatus.CONFLICT, "ROLL_IMPOSSIBLE", "No valid assignment exists: " + blocker, properties(blocker, blockedMemberName));
    }

    private static Map<String, Object> properties(RollBlocker blocker, String blockedMemberName) {
        Map<String, Object> properties = new HashMap<>();
        properties.put("blocker", blocker.name());
        if (blockedMemberName != null) {
            properties.put("blockedMemberName", blockedMemberName);
        }
        return properties;
    }
}
