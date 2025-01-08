package net.minecraft.client.renderer.entity.state;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.entity.animal.PigVariant;

@Environment(EnvType.CLIENT)
public class PigRenderState extends LivingEntityRenderState implements SaddleableRenderState {
    public boolean isSaddled;
    @Nullable
    public PigVariant variant;

    @Override
    public boolean isSaddled() {
        return this.isSaddled;
    }
}

