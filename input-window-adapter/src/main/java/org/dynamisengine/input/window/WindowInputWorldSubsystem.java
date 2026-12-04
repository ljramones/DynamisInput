package org.dynamisengine.input.window;

import java.util.Optional;
import java.util.Set;
import org.dynamisengine.core.lifecycle.DynamisInitException;
import org.dynamisengine.core.lifecycle.DynamisSubsystem;
import org.dynamisengine.core.lifecycle.DynamisTickException;
import org.dynamisengine.core.lifecycle.InitContext;
import org.dynamisengine.core.lifecycle.SubsystemHealth;
import org.dynamisengine.core.lifecycle.TickContext;
import org.dynamisengine.core.lifecycle.WorldTelemetrySnapshot;
import org.dynamisengine.input.api.frame.InputFrame;
import org.dynamisengine.input.core.DefaultInputProcessor;
import org.dynamisengine.input.core.InputDeviceManager;
import org.dynamisengine.window.api.InputEvent;
import org.dynamisengine.window.api.WindowEvents;
import org.dynamisengine.window.glfw.GlfwWindowSubsystem;

/**
 * Input subsystem that reads real events from a GlfwWindowSubsystem.
 *
 * <p>Depends on the Window subsystem (must tick after it to get fresh events).
 * Feeds real InputEvents into the InputProcessor each tick, producing an
 * InputFrame that games can consume.
 */
public final class WindowInputWorldSubsystem implements DynamisSubsystem {

    private final GlfwWindowSubsystem windowSubsystem;
    private final DefaultInputProcessor processor;
    private final InputDeviceManager deviceManager;
    private volatile boolean initialized = false;
    private volatile long lastTick = -1;
    private volatile InputFrame lastFrame;

    public WindowInputWorldSubsystem(GlfwWindowSubsystem windowSubsystem,
                                     DefaultInputProcessor processor) {
        this.windowSubsystem = windowSubsystem;
        this.processor = processor;
        this.deviceManager = new InputDeviceManager(4);
    }

    @Override public String subsystemName() { return WorldTelemetrySnapshot.INPUT; }
    @Override public Set<String> dependencies() { return Set.of("Window"); }

    @Override
    public void initialize(InitContext context) throws DynamisInitException {
        initialized = true;
    }

    @Override public void start() {}

    @Override
    public void tick(TickContext context) throws DynamisTickException {
        long tick = context.tickNumber();
        lastTick = tick;
        deviceManager.beginTick();

        WindowEvents events = windowSubsystem.lastEvents();
        for (InputEvent event : events.inputEvents()) {
            deviceManager.processEvent(event);
            processor.feed(event, tick);
        }

        lastFrame = processor.snapshot(tick);
    }

    @Override public void stop() {}
    @Override public void shutdown() { initialized = false; }

    @Override
    public SubsystemHealth health() {
        if (!initialized) return SubsystemHealth.absent(subsystemName());
        return SubsystemHealth.healthy(subsystemName(), lastTick);
    }

    @Override
    public Optional<Object> captureTelemetry() {
        if (initialized) {
            deviceManager.recordSnapshot();
            return Optional.of(deviceManager.captureTelemetry(0));
        }
        return Optional.empty();
    }

    /** The most recent input frame. */
    public InputFrame lastFrame() { return lastFrame; }

    /** The input processor for gesture evaluation. */
    public DefaultInputProcessor processor() { return processor; }
}
