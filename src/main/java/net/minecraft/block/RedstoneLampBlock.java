package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;

public class RedstoneLampBlock extends Block {
    private final boolean powered;

    public RedstoneLampBlock(int var1, boolean var2) {
        super(var1, 211, Material.REDSTONE_LAMP);
        this.powered = var2;
        if (var2) {
            this.method_393(1.0F);
            this.field_439++;
        }
    }

    @Override
    public void breakNaturally(World var1, int var2, int var3, int var4) {
        if (!var1.isClient) {
            if (this.powered && !var1.isAnyFacePowered(var2, var3, var4)) {
                var1.method_3599(var2, var3, var4, this.id, 4);
            } else if (!this.powered && var1.isAnyFacePowered(var2, var3, var4)) {
                var1.method_3690(var2, var3, var4, Block.LIT_REDSTONE_LAMP.id);
            }
        }
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, int var5) {
        if (!var1.isClient) {
            if (this.powered && !var1.isAnyFacePowered(var2, var3, var4)) {
                var1.method_3599(var2, var3, var4, this.id, 4);
            } else if (!this.powered && var1.isAnyFacePowered(var2, var3, var4)) {
                var1.method_3690(var2, var3, var4, Block.LIT_REDSTONE_LAMP.id);
            }
        }
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        if (!var1.isClient && this.powered && !var1.isAnyFacePowered(var2, var3, var4)) {
            var1.method_3690(var2, var3, var4, Block.REDSTONE_LAMP.id);
        }
    }

    @Override
    public int method_398(int var1, Random var2, int var3) {
        return Block.REDSTONE_LAMP.id;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_407(World var1, int var2, int var3, int var4) {
        return Block.REDSTONE_LAMP.id;
    }
}

