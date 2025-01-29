package net.minecraft.client.renderer.entity.state;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.entity.animal.CowVariant;

@Environment(EnvType.CLIENT)
public class CowRenderState extends LivingEntityRenderState {
    @Nullable
    public CowVariant variant;
}

