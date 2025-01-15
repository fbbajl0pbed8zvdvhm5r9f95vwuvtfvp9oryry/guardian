package net.minecraft.client.render.entity.state;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.passive.PigVariant;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
public class PigEntityRenderState extends LivingEntityRenderState {
    public ItemStack saddleStack = ItemStack.EMPTY;
    @Nullable
    public PigVariant variant;
}

