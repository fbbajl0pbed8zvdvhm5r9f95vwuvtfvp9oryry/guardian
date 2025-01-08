package net.minecraft.client.render.entity.state;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.passive.PigVariant;

@Environment(EnvType.CLIENT)
public class PigEntityRenderState extends LivingEntityRenderState implements SaddleableRenderState {
    public boolean saddled;
    @Nullable
    public PigVariant variant;

    @Override
    public boolean isSaddled() {
        return this.saddled;
    }
}

