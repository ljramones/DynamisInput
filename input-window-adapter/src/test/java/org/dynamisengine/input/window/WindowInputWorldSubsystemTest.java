package org.dynamisengine.input.window;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import org.dynamisengine.core.config.DynamisConfig;
import org.dynamisengine.core.lifecycle.DynamisSubsystem;
import org.dynamisengine.core.lifecycle.InitContext;
import org.dynamisengine.core.lifecycle.SubsystemHealth;
import org.dynamisengine.core.lifecycle.TickContext;
import org.dynamisengine.input.core.DefaultInputProcessor;
import org.dynamisengine.window.glfw.GlfwWindowSubsystem;
import org.junit.jupiter.api.Test;

class WindowInputWorldSubsystemTest {
    @Test
    void reportsHealthThroughCore() {
        var window = new GlfwWindowSubsystem("test", 640, 480);
        DynamisSubsystem input = new WindowInputWorldSubsystem(window, new DefaultInputProcessor(Map.of()));
        input.initialize(InitContext.of(DynamisConfig.empty()));
        input.tick(TickContext.of(7, 0.016, 0.112));
        assertEquals(SubsystemHealth.healthy("Input", 7), input.health());
        input.shutdown();
        assertEquals(SubsystemHealth.absent("Input"), input.health());
    }
}
