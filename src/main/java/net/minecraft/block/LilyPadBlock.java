package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class LilyPadBlock extends PlantBlock {
    protected LilyPadBlock(int var1, int var2) {
        super(var1, var2);
        float var3 = 0.5F;
        float var4 = 0.015625F;
        this.setShape(0.5F - var3, 0.0F, 0.5F - var3, 0.5F + var3, var4, 0.5F + var3);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getRenderType() {
        return 23;
    }

    @Override
    public void addCollisions(World var1, int var2, int var3, int var4, Box var5, List var6, Entity var7) {
        if (var7 == null || !(var7 instanceof BoatEntity)) {
            super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
        }
    }

    @Override
    public Box getCollisionShape(World var1, int var2, int var3, int var4) {
        return Box.getPool().create(var2 + this.minX, var3 + this.minY, var4 + this.minZ, var2 + this.maxX, var3 + this.maxY, var4 + this.maxZ);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor() {
        return 2129968;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(int var1) {
        return 2129968;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(WorldView var1, int var2, int var3, int var4) {
        return 2129968;
    }

    @Override
    protected boolean canBePlacedOn(int var1) {
        return var1 == Block.WATER.id;
    }

    @Override
    public boolean canSurvive(World var1, int var2, int var3, int var4) {
        return var3 >= 0 && var3 < 256 ? var1.getMaterial(var2, var3 - 1, var4) == Material.WATER && var1.getBlockMetadata(var2, var3 - 1, var4) == 0 : false;
    }
}

