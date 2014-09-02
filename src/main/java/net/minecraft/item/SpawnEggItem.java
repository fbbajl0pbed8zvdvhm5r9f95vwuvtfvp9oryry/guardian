package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AbstractFluidBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.entity.SpawnerBlockEntityBehavior;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.class_868;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.stat.Stats;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResultType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class SpawnEggItem extends Item {
    public SpawnEggItem() {
        this.setUnbreakable(true);
        this.setItemGroup(ItemGroup.MISC);
    }

    @Override
    public String getDisplayName(ItemStack var1) {
        String var2 = ("" + CommonI18n.translate(this.getTranslationKey() + ".name")).trim();
        String var3 = EntityType.getEntityName(var1.getData());
        if (var3 != null) {
            var2 = var2 + " " + CommonI18n.translate("entity." + var3 + ".name");
        }

        return var2;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getDisplayColor(ItemStack var1, int var2) {
        class_868 var3 = (class_868)EntityType.SPAWN_EGGS.get(var1.getData());
        if (var3 != null) {
            return var2 == 0 ? var3.field_3274 : var3.field_3275;
        } else {
            return 16777215;
        }
    }

    @Override
    public boolean use(ItemStack var1, PlayerEntity var2, World var3, BlockPos var4, Direction var5, float var6, float var7, float var8) {
        if (var3.isClient) {
            return true;
        }

        if (!var2.canModify(var4.offset(var5), var5, var1)) {
            return false;
        }

        BlockState var9 = var3.getBlockState(var4);
        if (var9.getBlock() == Blocks.SPAWNER) {
            BlockEntity var10 = var3.getBlockEntity(var4);
            if (var10 instanceof MobSpawnerBlockEntity) {
                SpawnerBlockEntityBehavior var11 = ((MobSpawnerBlockEntity)var10).getLogic();
                var11.setEntityId(EntityType.getEntityName(var1.getData()));
                var10.markDirty();
                var3.onBlockUpdate(var4);
                if (!var2.abilities.creativeMode) {
                    var1.count--;
                }

                return true;
            }
        }

        var4 = var4.offset(var5);
        double var14 = 0.0;
        if (var5 == Direction.UP && var9 instanceof FenceBlock) {
            var14 = 0.5;
        }

        Entity var12 = spawnEntity(var3, var1.getData(), var4.getX() + 0.5, var4.getY() + var14, var4.getZ() + 0.5);
        if (var12 != null) {
            if (var12 instanceof LivingEntity && var1.hasCustomName()) {
                var12.setCustomName(var1.getCustomName());
            }

            if (!var2.abilities.creativeMode) {
                var1.count--;
            }
        }

        return true;
    }

    @Override
    public ItemStack onStartUse(ItemStack var1, World var2, PlayerEntity var3) {
        if (var2.isClient) {
            return var1;
        }

        BlockHitResult var4 = this.onHit(var2, var3, true);
        if (var4 == null) {
            return var1;
        }

        if (var4.hitResult == HitResultType.BLOCK) {
            BlockPos var5 = var4.getBlockPos();
            if (!var2.canPlayerModifyAt(var3, var5)) {
                return var1;
            }

            if (!var3.canModify(var5, var4.direction, var1)) {
                return var1;
            }

            if (var2.getBlockState(var5).getBlock() instanceof AbstractFluidBlock) {
                Entity var6 = spawnEntity(var2, var1.getData(), var5.getX() + 0.5, var5.getY() + 0.5, var5.getZ() + 0.5);
                if (var6 != null) {
                    if (var6 instanceof LivingEntity && var1.hasCustomName()) {
                        ((MobEntity)var6).setCustomName(var1.getCustomName());
                    }

                    if (!var3.abilities.creativeMode) {
                        var1.count--;
                    }

                    var3.incrementStat(Stats.USED[Item.getRawId(this)]);
                }
            }
        }

        return var1;
    }

    public static Entity spawnEntity(World var0, int var1, double var2, double var4, double var6) {
        if (!EntityType.SPAWN_EGGS.containsKey(var1)) {
            return null;
        }

        Entity var8 = null;

        for (int var9 = 0; var9 < 1; var9++) {
            var8 = EntityType.createInstanceFromRawId(var1, var0);
            if (var8 instanceof LivingEntity) {
                MobEntity var10 = (MobEntity)var8;
                var8.refreshPositionAndAngles(var2, var4, var6, MathHelper.wrapDegrees(var0.random.nextFloat() * 360.0F), 0.0F);
                var10.headYaw = var10.yaw;
                var10.bodyYaw = var10.yaw;
                var10.initialize(var0.getLocalDifficulty(new BlockPos(var10)), null);
                var0.spawnEntity(var8);
                var10.playAmbientSound();
            }
        }

        return var8;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        for (class_868 var5 : EntityType.SPAWN_EGGS.values()) {
            var3.add(new ItemStack(var1, 1, var5.field_3273));
        }
    }
}

