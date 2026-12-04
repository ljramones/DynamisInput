package org.dynamisengine.input.runtime;

import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;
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

/**
 * DynamisSubsystem adapter for DynamisInput.
 *
 * <p>Bridges raw window events into the input processing pipeline
 * each tick: feeds events to the processor, produces input frame
 * snapshots, and tracks device state.
 *
 * <p>Requires a supplier of {@link WindowEvents} — typically from
 * the window subsystem's {@code lastEvents()} method.
 */
public final class InputWorldSubsystem implements DynamisSubsystem {

    private final Supplier<WindowEvents> eventSupplier;
    private final DefaultInputProcessor processor;
    private final InputDeviceManager deviceManager;
    private volatile boolean initialized = false;
    private volatile long lastTick = -1;
    private volatile InputFrame lastFrame;

    /**
     * @param eventSupplier provides window events each tick (e.g. windowSubsystem::lastEvents)
     * @param processor     the input processor for this application
     */
    public InputWorldSubsystem(Supplier<WindowEvents> eventSupplier,
                                DefaultInputProcessor processor) {
        this.eventSupplier = eventSupplier;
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
        WindowEvents events = eventSupplier.get();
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

    public InputFrame lastFrame() { return lastFrame; }
}
