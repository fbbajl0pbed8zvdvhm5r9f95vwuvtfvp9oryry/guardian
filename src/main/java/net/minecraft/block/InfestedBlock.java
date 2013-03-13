package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.mob.SilverfishEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.world.World;

public class InfestedBlock extends Block {
    public static final String[] field_329 = new String[]{"stone", "cobble", "brick"};

    public InfestedBlock(int var1) {
        super(var1, Material.CLAY);
        this.setStrength(0.0F);
        this.setItemGroup(ItemGroup.DECORATIONS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        if (var2 == 1) {
            return Block.STONE_BRICKS.getSideTexture(var1);
        } else {
            return var2 == 2 ? Block.STONE_BRICK.getSideTexture(var1) : Block.STONE_BLOCK.getSideTexture(var1);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
    }

    @Override
    public void onDestroyed(World var1, int var2, int var3, int var4, int var5) {
        if (!var1.isClient) {
            SilverfishEntity var6 = new SilverfishEntity(var1);
            var6.refreshPositionAndAngles(var2 + 0.5, var3, var4 + 0.5, 0.0F, 0.0F);
            var1.spawnEntity(var6);
            var6.playSpawnEffects();
        }

        super.onDestroyed(var1, var2, var3, var4, var5);
    }

    @Override
    public int getDropCount(Random var1) {
        return 0;
    }

    public static boolean method_387(int var0) {
        return var0 == Block.STONE_BLOCK.id || var0 == Block.STONE_BRICKS.id || var0 == Block.STONE_BRICK.id;
    }

    public static int method_388(int var0) {
        if (var0 == Block.STONE_BRICKS.id) {
            return 1;
        } else {
            return var0 == Block.STONE_BRICK.id ? 2 : 0;
        }
    }

    @Override
    protected ItemStack method_448(int var1) {
        Block var2 = Block.STONE_BLOCK;
        if (var1 == 1) {
            var2 = Block.STONE_BRICKS;
        }

        if (var1 == 2) {
            var2 = Block.STONE_BRICK;
        }

        return new ItemStack(var2);
    }

    @Override
    public int method_463(World var1, int var2, int var3, int var4) {
        return var1.getBlockData(var2, var3, var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(int var1, ItemGroup var2, List var3) {
        for (int var4 = 0; var4 < 3; var4++) {
            var3.add(new ItemStack(var1, 1, var4));
        }
    }
}

