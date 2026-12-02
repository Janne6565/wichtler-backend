package com.janne6565.wichtler.model;

import static org.assertj.core.api.Assertions.assertThat;

import com.janne6565.wichtler.model.action.CreateExclusionAction;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class RequestBindingTest {

    private final JsonMapper mapper = JsonMapper.builder().build();

    @Test
    void createExclusion_bindsBothIds() {
        CreateExclusionAction action = mapper.readValue("""
                {"memberAId":"413ca441-e306-47f0-be38-663b644bf588","memberBId":"99331f93-8efe-45c1-a77f-0d67bd1e35de"}""",
                CreateExclusionAction.class);

        assertThat(action.memberAId()).hasToString("413ca441-e306-47f0-be38-663b644bf588");
        assertThat(action.memberBId()).hasToString("99331f93-8efe-45c1-a77f-0d67bd1e35de");
    }
}
