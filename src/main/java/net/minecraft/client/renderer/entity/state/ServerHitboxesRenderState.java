package net.minecraft.client.renderer.entity.state;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public record ServerHitboxesRenderState(
    boolean missing,
    double serverEntityX,
    double serverEntityY,
    double serverEntityZ,
    double deltaMovementX,
    double deltaMovementY,
    double deltaMovementZ,
    float eyeHeight,
    @Nullable HitboxesRenderState hitboxes
) {
    public ServerHitboxesRenderState(boolean missing) {
        this(missing, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0F, null);
    }
}

