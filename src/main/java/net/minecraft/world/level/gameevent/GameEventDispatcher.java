package net.minecraft.world.level.gameevent;

import javax.annotation.Nullable;
import net.minecraft.world.entity.Entity;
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

        public void post(GameEvent gameEvent, @Nullable Entity entity, Vec3 vec3) {
        }
    };

    boolean isEmpty();

    void register(GameEventListener var1);

    void unregister(GameEventListener var1);

    void post(GameEvent var1, @Nullable Entity var2, Vec3 var3);
}

