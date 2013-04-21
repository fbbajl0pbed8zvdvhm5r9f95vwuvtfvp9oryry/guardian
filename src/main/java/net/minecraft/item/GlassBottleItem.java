package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.world.HitResult;
import net.minecraft.world.HitResult__Type;
import net.minecraft.world.World;

public class GlassBottleItem extends Item {
    public GlassBottleItem(int var1) {
        super(var1);
        this.setCreativeModeTab(CreativeModeTab.BREWING);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1) {
        return Item.POTION.getSprite(0);
    }

    @Override
    public ItemStack startUsing(ItemStack var1, World var2, PlayerEntity var3) {
        HitResult var4 = this.getUseTarget(var2, var3, true);
        if (var4 == null) {
            return var1;
        }

        if (var4.type == HitResult__Type.BLOCK) {
            int var5 = var4.x;
            int var6 = var4.y;
            int var7 = var4.z;
            if (!var2.canModify(var3, var5, var6, var7)) {
                return var1;
            }

            if (!var3.canUseItemOn(var5, var6, var7, var4.face, var1)) {
                return var1;
            }

            if (var2.getMaterial(var5, var6, var7) == Material.WATER) {
                var1.size--;
                if (var1.size <= 0) {
                    return new ItemStack(Item.POTION);
                }

                if (!var3.inventory.addItem(new ItemStack(Item.POTION))) {
                    var3.dropItem(new ItemStack(Item.POTION.id, 1, 0));
                }
            }
        }

        return var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
    }
}

