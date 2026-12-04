package org.dynamisengine.input.runtime;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import org.dynamisengine.core.config.DynamisConfig;
import org.dynamisengine.core.lifecycle.DynamisSubsystem;
import org.dynamisengine.core.lifecycle.InitContext;
import org.dynamisengine.core.lifecycle.SubsystemHealth;
import org.dynamisengine.core.lifecycle.TickContext;
import org.dynamisengine.input.core.DefaultInputProcessor;
import org.dynamisengine.window.api.WindowEvents;
import org.junit.jupiter.api.Test;

class InputWorldSubsystemTest {
    @Test
    void reportsHealthThroughCore() {
        var input = new InputWorldSubsystem(WindowEvents::empty, new DefaultInputProcessor(Map.of()));
        DynamisSubsystem subsystem = input;
        subsystem.initialize(InitContext.of(DynamisConfig.empty()));
        subsystem.tick(TickContext.of(4, 0.016, 0.064));
        assertEquals(SubsystemHealth.healthy("Input", 4), subsystem.health());
        subsystem.shutdown();
        assertEquals(SubsystemHealth.absent("Input"), subsystem.health());
    }
}
