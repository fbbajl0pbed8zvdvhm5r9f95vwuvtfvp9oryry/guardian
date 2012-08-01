package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;

public class MobSpawnerBlock extends BlockWithEntity {
    protected MobSpawnerBlock(int var1, int var2) {
        super(var1, var2, Material.STONE);
    }

    @Override
    public BlockEntity method_309(World var1) {
        return new MobSpawnerBlockEntity();
    }

    @Override
    public int method_398(int var1, Random var2, int var3) {
        return 0;
    }

    @Override
    public int getDropCount(Random var1) {
        return 0;
    }

    @Override
    public void method_410(World var1, int var2, int var3, int var4, int var5, float var6, int var7) {
        super.method_410(var1, var2, var3, var4, var5, var6, var7);
        int var8 = 15 + var1.random.nextInt(15) + var1.random.nextInt(15);
        this.method_461(var1, var2, var3, var4, var8);
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_407(World var1, int var2, int var3, int var4) {
        return 0;
    }
}

