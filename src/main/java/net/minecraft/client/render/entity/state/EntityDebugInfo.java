package net.minecraft.client.render.entity.state;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public record EntityDebugInfo(
    boolean missing,
    double serverEntityX,
    double serverEntityY,
    double serverEntityZ,
    double deltaMovementX,
    double deltaMovementY,
    double deltaMovementZ,
    float eyeHeight,
    @Nullable EntityHitboxAndView hitboxes
) {
    public EntityDebugInfo(boolean missing) {
        this(missing, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0F, null);
    }
}

