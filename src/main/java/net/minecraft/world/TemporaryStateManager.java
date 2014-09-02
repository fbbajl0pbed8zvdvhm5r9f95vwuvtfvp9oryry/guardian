package net.minecraft.world;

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

    @Override
    public PersistentState getOrCreate(Class var1, String var2) {
        return (PersistentState)this.stateMap.get(var2);
    }

    @Override
    public void replace(String var1, PersistentState var2) {
        this.stateMap.put(var1, var2);
    }

    @Override
    public void save() {
    }

    @Override
    public int getInt(String var1) {
        return 0;
    }
}

