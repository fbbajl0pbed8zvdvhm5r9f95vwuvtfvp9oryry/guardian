package net.minecraft.world;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/**
 * Acts similar to {@link net.minecraft.world.PersistentStateManager} but does not save states.
 */
@Environment(EnvType.CLIENT)
public class TemporaryStateManager extends PersistentStateManager {
    public TemporaryStateManager() {
        super(null);
    }

    @Nullable
    @Override
    public PersistentState getOrCreate(Class<? extends PersistentState> clazz, String name) {
        return this.stateMap.get(name);
    }

    @Override
    public void replace(String name, PersistentState state) {
        this.stateMap.put(name, state);
    }

    @Override
    public void save() {
    }

    @Override
    public int getInt(String name) {
        return 0;
    }
}

