package net.minecraft.client.render.entity.state;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.passive.ChickenVariant;

@Environment(EnvType.CLIENT)
public class ChickenEntityRenderState extends LivingEntityRenderState {
    public float flapProgress;
    public float maxWingDeviation;
    @Nullable
    public ChickenVariant variant;
}

