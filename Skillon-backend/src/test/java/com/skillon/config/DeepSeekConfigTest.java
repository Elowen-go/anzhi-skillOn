package com.skillon.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeepSeekConfigTest {

    @Test
    void shouldTreatBlankAndPlaceholderKeysAsUnconfigured() {
        DeepSeekConfig config = new DeepSeekConfig();

        assertFalse(config.isConfigured());

        config.setApiKey("your-deepseek-api-key-here");
        assertFalse(config.isConfigured());

        config.setApiKey("your_api_key_here");
        assertFalse(config.isConfigured());
    }

    @Test
    void shouldAcceptARealKeyWithSurroundingWhitespace() {
        DeepSeekConfig config = new DeepSeekConfig();
        config.setApiKey("  sk-test-key  ");

        assertTrue(config.isConfigured());
    }
}
