package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.util.math.Box;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class DetectorRailBlock extends RailBlock {
    public DetectorRailBlock(int var1, int var2) {
        super(var1, var2, true);
        this.setTickRandomly(true);
    }

    @Override
    public int method_473() {
        return 20;
    }

    @Override
    public boolean emitsRedstonePower() {
        return true;
    }

    @Override
    public void onEntityCollision(World var1, int var2, int var3, int var4, Entity var5) {
        if (!var1.isClient) {
            int var6 = var1.getBlockData(var2, var3, var4);
            if ((var6 & 8) == 0) {
                this.method_295(var1, var2, var3, var4, var6);
            }
        }
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        if (!var1.isClient) {
            int var6 = var1.getBlockData(var2, var3, var4);
            if ((var6 & 8) != 0) {
                this.method_295(var1, var2, var3, var4, var6);
            }
        }
    }

    @Override
    public boolean method_426(BlockView var1, int var2, int var3, int var4, int var5) {
        return (var1.getBlockData(var2, var3, var4) & 8) != 0;
    }

    @Override
    public boolean method_444(BlockView var1, int var2, int var3, int var4, int var5) {
        return (var1.getBlockData(var2, var3, var4) & 8) == 0 ? false : var5 == 1;
    }

    private void method_295(World var1, int var2, int var3, int var4, int var5) {
        boolean var6 = (var5 & 8) != 0;
        boolean var7 = false;
        float var8 = 0.125F;
        List var9 = var1.getEntitiesInBox(
            AbstractMinecartEntity.class, Box.getLocalPool().getOrCreate(var2 + var8, var3, var4 + var8, var2 + 1 - var8, var3 + 1 - var8, var4 + 1 - var8)
        );
        if (!var9.isEmpty()) {
            var7 = true;
        }

        if (var7 && !var6) {
            var1.method_3672(var2, var3, var4, var5 | 8);
            var1.updateNeighbors(var2, var3, var4, this.id);
            var1.updateNeighbors(var2, var3 - 1, var4, this.id);
            var1.onRenderRegionUpdate(var2, var3, var4, var2, var3, var4);
        }

        if (!var7 && var6) {
            var1.method_3672(var2, var3, var4, var5 & 7);
            var1.updateNeighbors(var2, var3, var4, this.id);
            var1.updateNeighbors(var2, var3 - 1, var4, this.id);
            var1.onRenderRegionUpdate(var2, var3, var4, var2, var3, var4);
        }

        if (var7) {
            var1.method_3599(var2, var3, var4, this.id, this.method_473());
        }
    }
}

