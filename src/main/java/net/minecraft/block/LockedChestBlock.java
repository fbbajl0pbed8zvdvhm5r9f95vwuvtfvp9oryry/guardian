package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.TextureRegistry;
import net.minecraft.world.World;

public class LockedChestBlock extends Block {
    protected LockedChestBlock(int var1) {
        super(var1, Material.WOOD);
    }

    @Override
    public boolean canPlaceBlockAt(World var1, int var2, int var3, int var4) {
        return true;
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        var1.method_4722(var2, var3, var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
    }
}

