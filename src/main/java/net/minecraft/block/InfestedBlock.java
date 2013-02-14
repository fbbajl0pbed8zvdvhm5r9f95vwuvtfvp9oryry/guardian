package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.mob.monster.SilverfishEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class InfestedBlock extends Block {
    public static final String[] VARIANTS = new String[]{"stone", "cobble", "brick"};

    public InfestedBlock(int var1) {
        super(var1, Material.CLAY);
        this.setStrength(0.0F);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        if (var2 == 1) {
            return Block.COBBLESTONE.getSprite(var1);
        } else {
            return var2 == 2 ? Block.STONE_BRICKS.getSprite(var1) : Block.STONE.getSprite(var1);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
    }

    @Override
    public void onBroken(World var1, int var2, int var3, int var4, int var5) {
        if (!var1.isMultiplayer) {
            SilverfishEntity var6 = new SilverfishEntity(var1);
            var6.setPositionAndAngles(var2 + 0.5, var3, var4 + 0.5, 0.0F, 0.0F);
            var1.addEntity(var6);
            var6.animateSpawn();
        }

        super.onBroken(var1, var2, var3, var4, var5);
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 0;
    }

    public static boolean canBeInfested(int var0) {
        return var0 == Block.STONE.id || var0 == Block.COBBLESTONE.id || var0 == Block.STONE_BRICKS.id;
    }

    public static int getVariant(int var0) {
        if (var0 == Block.COBBLESTONE.id) {
            return 1;
        } else {
            return var0 == Block.STONE_BRICKS.id ? 2 : 0;
        }
    }

    @Override
    protected ItemStack getSilkTouchDrop(int var1) {
        Block var2 = Block.STONE;
        if (var1 == 1) {
            var2 = Block.COBBLESTONE;
        }

        if (var1 == 2) {
            var2 = Block.STONE_BRICKS;
        }

        return new ItemStack(var2);
    }

    @Override
    public int getPickItemMetadata(World var1, int var2, int var3, int var4) {
        return var1.getBlockMetadata(var2, var3, var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(int var1, CreativeModeTab var2, List<ItemStack> var3) {
        for (int var4 = 0; var4 < 3; var4++) {
            var3.add(new ItemStack(var1, 1, var4));
        }
    }
}

