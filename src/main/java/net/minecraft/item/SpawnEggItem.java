package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.LiquidBlock;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.Entities;
import net.minecraft.entity.Entities__SpawnEggData;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.locale.I18n;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.HitResult;
import net.minecraft.world.HitResult__Type;
import net.minecraft.world.World;

public class SpawnEggItem extends Item {
    @Environment(EnvType.CLIENT)
    private Sprite texture;

    public SpawnEggItem() {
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
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, BlockPos var4, Direction var5, float var6, float var7, float var8) {
        if (var3.isClient) {
            return true;
        }

        Block var9 = var3.getBlock(var4);
        var4 = var4.offset(var5);
        double var10 = 0.0;
        if (var5 == Direction.UP && var9 instanceof FenceBlock) {
            var10 = 0.5;
        }

        Entity var12 = spawnEntity(var3, var1.getMetadata(), var4.getX() + 0.5, var4.getY() + var10, var4.getZ() + 0.5);
        if (var12 != null) {
            if (var12 instanceof LivingEntity && var1.hasCustomHoverName()) {
                ((MobEntity)var12).setCustomName(var1.getHoverName());
            }

            if (!var2.abilities.creativeMode) {
                var1.size--;
            }
        }

        return true;
    }

    @Override
    public ItemStack startUsing(ItemStack var1, World var2, PlayerEntity var3) {
        if (var2.isClient) {
            return var1;
        }

        HitResult var4 = this.getUseTarget(var2, var3, true);
        if (var4 == null) {
            return var1;
        }

        if (var4.type == HitResult__Type.BLOCK) {
            BlockPos var5 = var4.getPos();
            if (!var2.canModify(var3, var5)) {
                return var1;
            }

            if (!var3.canUseItemOn(var5, var4.face, var1)) {
                return var1;
            }

            if (var2.getBlock(var5) instanceof LiquidBlock) {
                Entity var6 = spawnEntity(var2, var1.getMetadata(), var5.getX() + 0.5, var5.getY() + 0.5, var5.getZ() + 0.5);
                if (var6 != null) {
                    if (var6 instanceof LivingEntity && var1.hasCustomHoverName()) {
                        ((MobEntity)var6).setCustomName(var1.getHoverName());
                    }

                    if (!var3.abilities.creativeMode) {
                        var1.size--;
                    }

                    var3.incrementStat(Stats.ITEMS_USED[Item.getId(this)]);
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
                var10.initialize(var0.getLocalDifficulty(new BlockPos(var10)), null);
                var0.addEntity(var8);
                var10.playAmbientSound();
            }
        }

        return var8;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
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

