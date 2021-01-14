package net.minecraft.gametest.framework;

import java.util.Iterator;
import java.util.List;

public class GameTestSequence {
    private final GameTestInfo parent;
    private final List<GameTestEvent> events;
    private long lastTick;

    public void tickAndContinue(long tick) {
        try {
            this.tick(tick);
        } catch (Exception var4) {
        }
    }

    public void tickAndFailIfNotComplete(long ticks) {
        try {
            this.tick(ticks);
        } catch (Exception exception) {
            this.parent.fail(exception);
        }
    }

    private void tick(long tick) {
        Iterator<GameTestEvent> iterator = this.events.iterator();

        while (iterator.hasNext()) {
            GameTestEvent gameTestEvent = iterator.next();
            gameTestEvent.assertion.run();
            iterator.remove();
            long l = tick - this.lastTick;
            long m = this.lastTick;
            this.lastTick = tick;
            if (gameTestEvent.expectedDelay != null && gameTestEvent.expectedDelay != l) {
                this.parent
                    .fail(
                        new GameTestAssertException(
                            "Succeeded in invalid tick: expected " + (m + gameTestEvent.expectedDelay) + ", but current tick is " + tick
                        )
                    );
                break;
            }
        }
    }
}

