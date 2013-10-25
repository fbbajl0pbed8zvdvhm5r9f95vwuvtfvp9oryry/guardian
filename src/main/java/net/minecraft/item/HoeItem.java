package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.world.World;

public class HoeItem extends Item {
    protected ToolMaterial material;

    public HoeItem(ToolMaterial var1) {
        this.material = var1;
        this.maxCount = 1;
        this.setMaxDamage(var1.method_3399());
        this.setItemGroup(ItemGroup.TOOLS);
    }

    @Override
    public boolean method_3355(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        if (!var2.method_4570(var4, var5, var6, var7, var1)) {
            return false;
        }

        Block var11 = var3.getBlock(var4, var5, var6);
        if (var7 != 0 && var3.getBlock(var4, var5 + 1, var6).getMaterial() == Material.AIR && (var11 == Blocks.GRASS || var11 == Blocks.DIRT)) {
            Block var12 = Blocks.FARMLAND;
            var3.playSound(
                var4 + 0.5F,
                var5 + 0.5F,
                var6 + 0.5F,
                var12.soundGroup.getStepId(),
                (var12.soundGroup.getVolume() + 1.0F) / 2.0F,
                var12.soundGroup.getPitch() * 0.8F
            );
            if (var3.isClient) {
                return true;
            }

            var3.method_4719(var4, var5, var6, var12);
            var1.damage(1, var2);
            return true;
        } else {
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isHandheld() {
        return true;
    }

    public String getAsString() {
        return this.material.toString();
    }
}

