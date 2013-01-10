package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.world.World;

public class AprilFoolsChestBlock extends Block {
    protected AprilFoolsChestBlock(int var1) {
        super(var1, Material.WOOD);
    }

    @Override
    public boolean canBePlaced(World var1, int var2, int var3, int var4) {
        return true;
    }

    @Override
    public void tick(World var1, int var2, int var3, int var4, Random var5) {
        var1.removeBlock(var2, var3, var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
    }
}

