package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.Entities;
import net.minecraft.entity.Entities__SpawnEggData;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.locale.I18n;
import net.minecraft.util.math.Directions;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.HitResult;
import net.minecraft.world.HitResult__Type;
import net.minecraft.world.World;

public class SpawnEggItem extends Item {
    @Environment(EnvType.CLIENT)
    private Sprite texture;

    public SpawnEggItem(int var1) {
        super(var1);
        this.setHasCustomData(true);
        this.setCreativeModeTab(CreativeModeTab.MISC);
    }

    @Override
    public String getName(ItemStack var1) {
        String var2 = ("" + I18n.translate(this.getTranslationKey() + ".name")).trim();
        String var3 = Entities.getKey(var1.getMetadata());
        if (var3 != null) {
            var2 = var2 + " " + I18n.translate("entity." + var3 + ".name");
        }

        return var2;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getDisplayColor(ItemStack var1, int var2) {
        Entities__SpawnEggData var3 = (Entities__SpawnEggData)Entities.SPAWN_EGG_DATA.get(var1.getMetadata());
        if (var3 != null) {
            return var2 == 0 ? var3.baseColor : var3.spotsColor;
        } else {
            return 16777215;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isLayered() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        return var2 > 0 ? this.texture : super.getSprite(var1, var2);
    }

    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        if (var3.isMultiplayer) {
            return true;
        }

        int var11 = var3.getBlock(var4, var5, var6);
        var4 += Directions.X_OFFSET[var7];
        var5 += Directions.Y_OFFSET[var7];
        var6 += Directions.Z_OFFSET[var7];
        double var12 = 0.0;
        if (var7 == 1 && Block.BY_ID[var11] != null && Block.BY_ID[var11].getRenderType() == 11) {
            var12 = 0.5;
        }

        Entity var14 = spawnEntity(var3, var1.getMetadata(), var4 + 0.5, var5 + var12, var6 + 0.5);
        if (var14 != null) {
            if (var14 instanceof LivingEntity && var1.hasCustomHoverName()) {
                ((MobEntity)var14).setCustomName(var1.getHoverName());
            }

            if (!var2.abilities.creativeMode) {
                var1.size--;
            }
        }

        return true;
    }

    @Override
    public ItemStack startUsing(ItemStack var1, World var2, PlayerEntity var3) {
        if (var2.isMultiplayer) {
            return var1;
        }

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
                Entity var8 = spawnEntity(var2, var1.getMetadata(), var5, var6, var7);
                if (var8 != null) {
                    if (var8 instanceof LivingEntity && var1.hasCustomHoverName()) {
                        ((MobEntity)var8).setCustomName(var1.getHoverName());
                    }

                    if (!var3.abilities.creativeMode) {
                        var1.size--;
                    }
                }
            }
        }

        return var1;
    }

    public static Entity spawnEntity(World var0, int var1, double var2, double var4, double var6) {
        if (!Entities.SPAWN_EGG_DATA.containsKey(var1)) {
            return null;
        }

        Entity var8 = null;

        for (int var9 = 0; var9 < 1; var9++) {
            var8 = Entities.create(var1, var0);
            if (var8 != null && var8 instanceof LivingEntity) {
                MobEntity var10 = (MobEntity)var8;
                var8.setPositionAndAngles(var2, var4, var6, MathHelper.wrapDegrees(var0.random.nextFloat() * 360.0F), 0.0F);
                var10.headYaw = var10.yaw;
                var10.bodyYaw = var10.yaw;
                var10.initialize(null);
                var0.addEntity(var8);
                var10.playAmbientSound();
            }
        }

        return var8;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(int var1, CreativeModeTab var2, List var3) {
        for (Entities__SpawnEggData var5 : Entities.SPAWN_EGG_DATA.values()) {
            var3.add(new ItemStack(var1, 1, var5.id));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        super.registerSprites(var1);
        this.texture = var1.registerSprite(this.getSpriteName() + "_overlay");
    }
}

