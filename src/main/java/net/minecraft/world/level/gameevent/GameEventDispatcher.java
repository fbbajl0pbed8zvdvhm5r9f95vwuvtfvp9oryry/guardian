package net.minecraft.world.level.gameevent;

import net.minecraft.world.phys.Vec3;

public interface GameEventDispatcher {
    GameEventDispatcher NOOP = new GameEventDispatcher() {
        public boolean isEmpty() {
            return true;
        }

        public void register(GameEventListener gameEventListener) {
        }

        public void unregister(GameEventListener gameEventListener) {
        }

        public void post(GameEvent gameEvent, Vec3 vec3, GameEvent.Context context) {
        }
    };

    boolean isEmpty();

    void register(GameEventListener var1);

    void unregister(GameEventListener var1);

    void post(GameEvent var1, Vec3 var2, GameEvent.Context var3);
}

