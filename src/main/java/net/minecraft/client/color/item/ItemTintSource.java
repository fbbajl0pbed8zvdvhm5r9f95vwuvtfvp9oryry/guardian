package net.minecraft.client.color.item;

import com.mojang.serialization.MapCodec;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.item.ItemStack;

@Environment(EnvType.CLIENT)
public interface ItemTintSource {
    int calculate(ItemStack itemStack);

    MapCodec<? extends ItemTintSource> type();
}

