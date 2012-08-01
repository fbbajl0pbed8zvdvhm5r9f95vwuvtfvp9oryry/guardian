package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class AprilFoolsChestBlock extends Block {
    protected AprilFoolsChestBlock(int var1) {
        super(var1, Material.WOOD);
        this.sprite = 26;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getSprite(WorldView var1, int var2, int var3, int var4, int var5) {
        if (var5 == 1) {
            return this.sprite - 1;
        }

        if (var5 == 0) {
            return this.sprite - 1;
        }

        int var6 = var1.getBlock(var2, var3, var4 - 1);
        int var7 = var1.getBlock(var2, var3, var4 + 1);
        int var8 = var1.getBlock(var2 - 1, var3, var4);
        int var9 = var1.getBlock(var2 + 1, var3, var4);
        byte var10 = 3;
        if (Block.IS_SOLID_RENDER[var6] && !Block.IS_SOLID_RENDER[var7]) {
            var10 = 3;
        }

        if (Block.IS_SOLID_RENDER[var7] && !Block.IS_SOLID_RENDER[var6]) {
            var10 = 2;
        }

        if (Block.IS_SOLID_RENDER[var8] && !Block.IS_SOLID_RENDER[var9]) {
            var10 = 5;
        }

        if (Block.IS_SOLID_RENDER[var9] && !Block.IS_SOLID_RENDER[var8]) {
            var10 = 4;
        }

        return var5 == var10 ? this.sprite + 1 : this.sprite;
    }

    @Override
    public int getSprite(int var1) {
        if (var1 == 1) {
            return this.sprite - 1;
        } else if (var1 == 0) {
            return this.sprite - 1;
        } else {
            return var1 == 3 ? this.sprite + 1 : this.sprite;
        }
    }

    @Override
    public boolean canBePlaced(World var1, int var2, int var3, int var4) {
        return true;
    }

    @Override
    public void tick(World var1, int var2, int var3, int var4, Random var5) {
        var1.setBlock(var2, var3, var4, 0);
    }
}

