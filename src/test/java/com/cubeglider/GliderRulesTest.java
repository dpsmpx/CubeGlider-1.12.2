package com.cubeglider;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class GliderRulesTest {
    @Test public void staminaDrainAndRecoveryAreBounded() {
        assertEquals(99.6F, GliderRules.nextStamina(100F, true, false, false), 0.001F);
        assertEquals(0F, GliderRules.nextStamina(0.1F, true, false, false), 0F);
        assertEquals(100F, GliderRules.nextStamina(99.9F, false, true, false), 0F);
        assertEquals(50.2F, GliderRules.nextStamina(50F, false, false, false), 0.001F);
    }
    @Test public void creativeStaminaIsFull() {
        assertEquals(GliderConfig.maxStamina, GliderRules.nextStamina(0F, true, false, true), 0F);
    }
}
