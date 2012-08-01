package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class EndPortalFrameBlock extends Block {
    public EndPortalFrameBlock(int var1) {
        super(var1, 159, Material.GLASS);
    }

    @Override
    public int method_396(int var1, int var2) {
        if (var1 == 1) {
            return this.field_439 - 1;
        } else {
            return var1 == 0 ? this.field_439 + 16 : this.field_439;
        }
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public int getBlockType() {
        return 26;
    }

    @Override
    public void setBlockItemBounds() {
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.8125F, 1.0F);
    }

    @Override
    public void appendCollisionBoxes(World var1, int var2, int var3, int var4, Box var5, List var6, Entity var7) {
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.8125F, 1.0F);
        super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
        int var8 = var1.getBlockData(var2, var3, var4);
        if (method_389(var8)) {
            this.setBoundingBox(0.3125F, 0.8125F, 0.3125F, 0.6875F, 1.0F, 0.6875F);
            super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
        }

        this.setBlockItemBounds();
    }

    public static boolean method_389(int var0) {
        return (var0 & 4) != 0;
    }

    @Override
    public int method_398(int var1, Random var2, int var3) {
        return 0;
    }

    @Override
    public void method_419(World var1, int var2, int var3, int var4, MobEntity var5) {
        int var6 = ((MathHelper.floor(var5.yaw * 4.0F / 360.0F + 0.5) & 3) + 2) % 4;
        var1.method_3672(var2, var3, var4, var6);
    }
}

