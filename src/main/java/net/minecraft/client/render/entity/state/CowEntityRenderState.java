package net.minecraft.client.render.entity.state;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.passive.CowVariant;

@Environment(EnvType.CLIENT)
public class CowEntityRenderState extends LivingEntityRenderState {
    @Nullable
    public CowVariant variant;
}

