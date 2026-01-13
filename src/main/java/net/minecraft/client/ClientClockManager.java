package net.minecraft.client;

import java.util.HashMap;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.Holder;
import net.minecraft.world.clock.ClockManager;
import net.minecraft.world.clock.ClockState;
import net.minecraft.world.clock.WorldClock;

@Environment(EnvType.CLIENT)
public class ClientClockManager implements ClockManager {
    private final Map<Holder<WorldClock>, ClientClockManager.ClockInstance> clocks = new HashMap<>();
    private long lastTickGameTime;

    private ClientClockManager.ClockInstance getInstance(final Holder<WorldClock> definition) {
        return this.clocks.computeIfAbsent(definition, d -> new ClientClockManager.ClockInstance());
    }

    public void tick(final long gameTime) {
        int gameTimeDelta = Math.toIntExact(gameTime - this.lastTickGameTime);
        this.lastTickGameTime = gameTime;

        for (ClientClockManager.ClockInstance instance : this.clocks.values()) {
            if (!instance.paused) {
                instance.totalTicks += gameTimeDelta;
            }
        }
    }

    public void handleUpdates(final long gameTime, final Map<Holder<WorldClock>, ClockState> updates) {
        this.tick(gameTime);
        updates.forEach((definition, state) -> {
            ClientClockManager.ClockInstance clock = this.getInstance((Holder<WorldClock>)definition);
            clock.totalTicks = state.totalTicks();
            clock.paused = state.paused();
        });
    }

    @Override
    public long getTotalTicks(final Holder<WorldClock> definition) {
        return this.getInstance(definition).totalTicks;
    }

    @Environment(EnvType.CLIENT)
    private static class ClockInstance {
        private long totalTicks;
        private boolean paused;
    }
}

