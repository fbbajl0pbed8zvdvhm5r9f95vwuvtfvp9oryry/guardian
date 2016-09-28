package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.entity.living.player.PlayerEntity;

public class AirItem extends Item {
    private final Block air;

    public AirItem(Block block) {
        this.air = block;
    }

    @Override
    public String getTranslationKey(ItemStack itemStack) {
        return this.air.getTranslationKey();
    }

    @Override
    public String getTranslationKey() {
        return this.air.getTranslationKey();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addHoverText(ItemStack itemStack, PlayerEntity playerEntity, List<String> list, boolean bl) {
        super.addHoverText(itemStack, playerEntity, list, bl);
        this.air.addHoverText(itemStack, playerEntity, list, bl);
    }
}

