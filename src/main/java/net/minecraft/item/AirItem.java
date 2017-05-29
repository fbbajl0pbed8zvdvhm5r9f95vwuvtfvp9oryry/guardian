package net.minecraft.item;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.world.World;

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
    public void addHoverText(ItemStack itemStack, @Nullable World world, List<String> list, TooltipFlag tooltipFlag) {
        super.addHoverText(itemStack, world, list, tooltipFlag);
        this.air.addHoverText(itemStack, world, list, tooltipFlag);
    }
}

