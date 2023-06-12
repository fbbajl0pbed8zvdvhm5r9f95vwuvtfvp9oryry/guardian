package net.minecraft.world.level.gameevent;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

public interface GameEventListener {
    /**
     * Gets the position of the listener itself.
     */
    PositionSource getListenerSource();

    /**
     * Gets the listening radius of the listener. Events within this radius will notify the listener when broadcasted.
     */
    int getListenerRadius();

    boolean handleGameEvent(ServerLevel level, GameEvent gameEvent, GameEvent.Context context, Vec3 pos);

    default GameEventListener.DeliveryMode getDeliveryMode() {
        return GameEventListener.DeliveryMode.UNSPECIFIED;
    }

    enum DeliveryMode {
        UNSPECIFIED,
        BY_DISTANCE;
    }

    interface Holder<T extends GameEventListener> {
        T getListener();
    }
}

