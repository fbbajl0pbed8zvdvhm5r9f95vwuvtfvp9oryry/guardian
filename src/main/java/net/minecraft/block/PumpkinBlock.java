package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.passive.SnowGolemEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class PumpkinBlock extends FacingBlock {
    private boolean field_303;

    protected PumpkinBlock(int var1, int var2, boolean var3) {
        super(var1, Material.PUMPKIN);
        this.field_439 = var2;
        this.setTickRandomly(true);
        this.field_303 = var3;
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public int method_396(int var1, int var2) {
        if (var1 == 1) {
            return this.field_439;
        }

        if (var1 == 0) {
            return this.field_439;
        }

        int var3 = this.field_439 + 1 + 16;
        if (this.field_303) {
            var3++;
        }

        if (var2 == 2 && var1 == 2) {
            return var3;
        } else if (var2 == 3 && var1 == 5) {
            return var3;
        } else if (var2 == 0 && var1 == 3) {
            return var3;
        } else {
            return var2 == 1 && var1 == 4 ? var3 : this.field_439 + 16;
        }
    }

    @Override
    public int method_395(int var1) {
        if (var1 == 1) {
            return this.field_439;
        } else if (var1 == 0) {
            return this.field_439;
        } else {
            return var1 == 3 ? this.field_439 + 1 + 16 : this.field_439 + 16;
        }
    }

    @Override
    public void breakNaturally(World var1, int var2, int var3, int var4) {
        super.breakNaturally(var1, var2, var3, var4);
        if (var1.getBlock(var2, var3 - 1, var4) == Block.SNOW_BLOCK.id && var1.getBlock(var2, var3 - 2, var4) == Block.SNOW_BLOCK.id) {
            if (!var1.isClient) {
                var1.method_3652(var2, var3, var4, 0);
                var1.method_3652(var2, var3 - 1, var4, 0);
                var1.method_3652(var2, var3 - 2, var4, 0);
                SnowGolemEntity var9 = new SnowGolemEntity(var1);
                var9.refreshPositionAndAngles(var2 + 0.5, var3 - 1.95, var4 + 0.5, 0.0F, 0.0F);
                var1.spawnEntity(var9);
                var1.method_3697(var2, var3, var4, 0);
                var1.method_3697(var2, var3 - 1, var4, 0);
                var1.method_3697(var2, var3 - 2, var4, 0);
            }

            for (int var10 = 0; var10 < 120; var10++) {
                var1.spawnParticle(
                    "snowshovel", var2 + var1.random.nextDouble(), var3 - 2 + var1.random.nextDouble() * 2.5, var4 + var1.random.nextDouble(), 0.0, 0.0, 0.0
                );
            }
        } else if (var1.getBlock(var2, var3 - 1, var4) == Block.IRON_BLOCK.id && var1.getBlock(var2, var3 - 2, var4) == Block.IRON_BLOCK.id) {
            boolean var5 = var1.getBlock(var2 - 1, var3 - 1, var4) == Block.IRON_BLOCK.id && var1.getBlock(var2 + 1, var3 - 1, var4) == Block.IRON_BLOCK.id;
            boolean var6 = var1.getBlock(var2, var3 - 1, var4 - 1) == Block.IRON_BLOCK.id && var1.getBlock(var2, var3 - 1, var4 + 1) == Block.IRON_BLOCK.id;
            if (var5 || var6) {
                var1.method_3652(var2, var3, var4, 0);
                var1.method_3652(var2, var3 - 1, var4, 0);
                var1.method_3652(var2, var3 - 2, var4, 0);
                if (var5) {
                    var1.method_3652(var2 - 1, var3 - 1, var4, 0);
                    var1.method_3652(var2 + 1, var3 - 1, var4, 0);
                } else {
                    var1.method_3652(var2, var3 - 1, var4 - 1, 0);
                    var1.method_3652(var2, var3 - 1, var4 + 1, 0);
                }

                IronGolemEntity var7 = new IronGolemEntity(var1);
                var7.setPlayerCreated(true);
                var7.refreshPositionAndAngles(var2 + 0.5, var3 - 1.95, var4 + 0.5, 0.0F, 0.0F);
                var1.spawnEntity(var7);

                for (int var8 = 0; var8 < 120; var8++) {
                    var1.spawnParticle(
                        "snowballpoof",
                        var2 + var1.random.nextDouble(),
                        var3 - 2 + var1.random.nextDouble() * 3.9,
                        var4 + var1.random.nextDouble(),
                        0.0,
                        0.0,
                        0.0
                    );
                }

                var1.method_3697(var2, var3, var4, 0);
                var1.method_3697(var2, var3 - 1, var4, 0);
                var1.method_3697(var2, var3 - 2, var4, 0);
                if (var5) {
                    var1.method_3697(var2 - 1, var3 - 1, var4, 0);
                    var1.method_3697(var2 + 1, var3 - 1, var4, 0);
                } else {
                    var1.method_3697(var2, var3 - 1, var4 - 1, 0);
                    var1.method_3697(var2, var3 - 1, var4 + 1, 0);
                }
            }
        }
    }

    @Override
    public boolean canPlaceBlockAt(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlock(var2, var3, var4);
        return (var5 == 0 || Block.BLOCKS[var5].material.isReplaceable()) && var1.isTopSolid(var2, var3 - 1, var4);
    }

    @Override
    public void method_419(World var1, int var2, int var3, int var4, MobEntity var5) {
        int var6 = MathHelper.floor(var5.yaw * 4.0F / 360.0F + 2.5) & 3;
        var1.method_3672(var2, var3, var4, var6);
    }
}

