package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.class_171;
import net.minecraft.util.math.Box;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class PressurePlateBlock extends Block {
    private class_171 field_298;

    protected PressurePlateBlock(int var1, int var2, class_171 var3, Material var4) {
        super(var1, var2, var4);
        this.field_298 = var3;
        this.setItemGroup(ItemGroup.REDSTONE);
        this.setTickRandomly(true);
        float var5 = 0.0625F;
        this.setBoundingBox(var5, 0.0F, var5, 1.0F - var5, 0.03125F, 1.0F - var5);
    }

    @Override
    public int method_473() {
        return 20;
    }

    @Override
    public Box getBoundingBox(World var1, int var2, int var3, int var4) {
        return null;
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean method_446(BlockView var1, int var2, int var3, int var4) {
        return true;
    }

    @Override
    public boolean canPlaceBlockAt(World var1, int var2, int var3, int var4) {
        return var1.isTopSolid(var2, var3 - 1, var4) || FenceBlock.method_313(var1.getBlock(var2, var3 - 1, var4));
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, int var5) {
        boolean var6 = false;
        if (!var1.isTopSolid(var2, var3 - 1, var4) && !FenceBlock.method_313(var1.getBlock(var2, var3 - 1, var4))) {
            var6 = true;
        }

        if (var6) {
            this.canStayPlaced(var1, var2, var3, var4, var1.getBlockData(var2, var3, var4), 0);
            var1.method_3690(var2, var3, var4, 0);
        }
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        if (!var1.isClient) {
            if (var1.getBlockData(var2, var3, var4) != 0) {
                this.method_349(var1, var2, var3, var4);
            }
        }
    }

    @Override
    public void onEntityCollision(World var1, int var2, int var3, int var4, Entity var5) {
        if (!var1.isClient) {
            if (var1.getBlockData(var2, var3, var4) != 1) {
                this.method_349(var1, var2, var3, var4);
            }
        }
    }

    private void method_349(World var1, int var2, int var3, int var4) {
        boolean var5 = var1.getBlockData(var2, var3, var4) == 1;
        boolean var6 = false;
        float var7 = 0.125F;
        List var8 = null;
        if (this.field_298 == class_171.EVERYTHING) {
            var8 = var1.getEntitiesIn(null, Box.getLocalPool().getOrCreate(var2 + var7, var3, var4 + var7, var2 + 1 - var7, var3 + 0.25, var4 + 1 - var7));
        }

        if (this.field_298 == class_171.MOBS) {
            var8 = var1.getEntitiesInBox(
                MobEntity.class, Box.getLocalPool().getOrCreate(var2 + var7, var3, var4 + var7, var2 + 1 - var7, var3 + 0.25, var4 + 1 - var7)
            );
        }

        if (this.field_298 == class_171.PLAYERS) {
            var8 = var1.getEntitiesInBox(
                PlayerEntity.class, Box.getLocalPool().getOrCreate(var2 + var7, var3, var4 + var7, var2 + 1 - var7, var3 + 0.25, var4 + 1 - var7)
            );
        }

        if (!var8.isEmpty()) {
            for (Entity var10 : var8) {
                if (!var10.canAvoidTraps()) {
                    var6 = true;
                    break;
                }
            }
        }

        if (var6 && !var5) {
            var1.method_3672(var2, var3, var4, 1);
            var1.updateNeighbors(var2, var3, var4, this.id);
            var1.updateNeighbors(var2, var3 - 1, var4, this.id);
            var1.onRenderRegionUpdate(var2, var3, var4, var2, var3, var4);
            var1.playSound(var2 + 0.5, var3 + 0.1, var4 + 0.5, "random.click", 0.3F, 0.6F);
        }

        if (!var6 && var5) {
            var1.method_3672(var2, var3, var4, 0);
            var1.updateNeighbors(var2, var3, var4, this.id);
            var1.updateNeighbors(var2, var3 - 1, var4, this.id);
            var1.onRenderRegionUpdate(var2, var3, var4, var2, var3, var4);
            var1.playSound(var2 + 0.5, var3 + 0.1, var4 + 0.5, "random.click", 0.3F, 0.5F);
        }

        if (var6) {
            var1.method_3599(var2, var3, var4, this.id, this.method_473());
        }
    }

    @Override
    public void method_411(World var1, int var2, int var3, int var4, int var5, int var6) {
        if (var6 > 0) {
            var1.updateNeighbors(var2, var3, var4, this.id);
            var1.updateNeighbors(var2, var3 - 1, var4, this.id);
        }

        super.method_411(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public void onRender(BlockView var1, int var2, int var3, int var4) {
        boolean var5 = var1.getBlockData(var2, var3, var4) == 1;
        float var6 = 0.0625F;
        if (var5) {
            this.setBoundingBox(var6, 0.0F, var6, 1.0F - var6, 0.03125F, 1.0F - var6);
        } else {
            this.setBoundingBox(var6, 0.0F, var6, 1.0F - var6, 0.0625F, 1.0F - var6);
        }
    }

    @Override
    public boolean method_426(BlockView var1, int var2, int var3, int var4, int var5) {
        return var1.getBlockData(var2, var3, var4) > 0;
    }

    @Override
    public boolean method_444(BlockView var1, int var2, int var3, int var4, int var5) {
        return var1.getBlockData(var2, var3, var4) == 0 ? false : var5 == 1;
    }

    @Override
    public boolean emitsRedstonePower() {
        return true;
    }

    @Override
    public void setBlockItemBounds() {
        float var1 = 0.5F;
        float var2 = 0.125F;
        float var3 = 0.5F;
        this.setBoundingBox(0.5F - var1, 0.5F - var2, 0.5F - var3, 0.5F + var1, 0.5F + var2, 0.5F + var3);
    }

    @Override
    public int getPistonInteractionType() {
        return 1;
    }
}

