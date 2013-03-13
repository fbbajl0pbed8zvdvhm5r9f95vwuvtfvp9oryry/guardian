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
    public GlassBottleItem(int var1) {
        super(var1);
        this.setItemGroup(ItemGroup.BREWING);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1) {
        return Item.POTION.getTexture(0);
    }

    @Override
    public ItemStack onStartUse(ItemStack var1, World var2, PlayerEntity var3) {
        BlockHitResult var4 = this.onHit(var2, var3, true);
        if (var4 == null) {
            return var1;
        }

        if (var4.hitResult == HitResultType.TILE) {
            int var5 = var4.x;
            int var6 = var4.y;
            int var7 = var4.z;
            if (!var2.method_3637(var3, var5, var6, var7)) {
                return var1;
            }

            if (!var3.method_4570(var5, var6, var7, var4.side, var1)) {
                return var1;
            }

            if (var2.getMaterial(var5, var6, var7) == Material.WATER) {
                var1.count--;
                if (var1.count <= 0) {
                    return new ItemStack(Item.POTION);
                }

                if (!var3.inventory.insertStack(new ItemStack(Item.POTION))) {
                    var3.dropStack(new ItemStack(Item.POTION.id, 1, 0));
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

