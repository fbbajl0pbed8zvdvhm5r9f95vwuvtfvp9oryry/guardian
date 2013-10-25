package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResultType;
import net.minecraft.world.World;

public class GlassBottleItem extends Item {
    public GlassBottleItem() {
        this.setItemGroup(ItemGroup.BREWING);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1) {
        return Items.POTION.getTexture(0);
    }

    @Override
    public ItemStack onStartUse(ItemStack var1, World var2, PlayerEntity var3) {
        BlockHitResult var4 = this.onHit(var2, var3, true);
        if (var4 == null) {
            return var1;
        }

        if (var4.hitResult == HitResultType.BLOCK) {
            int var5 = var4.x;
            int var6 = var4.y;
            int var7 = var4.z;
            if (!var2.method_3637(var3, var5, var6, var7)) {
                return var1;
            }

            if (!var3.method_4570(var5, var6, var7, var4.side, var1)) {
                return var1;
            }

            if (var2.getBlock(var5, var6, var7).getMaterial() == Material.WATER) {
                var1.count--;
                if (var1.count <= 0) {
                    return new ItemStack(Items.POTION);
                }

                if (!var3.inventory.insertStack(new ItemStack(Items.POTION))) {
                    var3.dropItem(new ItemStack(Items.POTION, 1, 0), false);
                }
            }
        }

        return var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
    }
}

