package net.minecraft.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4070;
import net.minecraft.world.dimension.DimensionType;

/**
 * Acts similar to {@link net.minecraft.world.PersistentStateManager} but does not save states.
 */
@Environment(EnvType.CLIENT)
public class TemporaryStateManager extends class_4070 {
    public TemporaryStateManager() {
        super(null);
    }

    @Override
    public int method_270(DimensionType dimensionType, String string) {
        return 0;
    }
}

