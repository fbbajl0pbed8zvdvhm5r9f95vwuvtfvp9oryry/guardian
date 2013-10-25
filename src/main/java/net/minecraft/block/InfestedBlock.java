package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.mob.SilverfishEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.world.World;
import org.apache.commons.lang3.tuple.ImmutablePair;

public class InfestedBlock extends Block {
    public static final String[] field_7465 = new String[]{"stone", "cobble", "brick", "mossybrick", "crackedbrick", "chiseledbrick"};

    public InfestedBlock() {
        super(Material.CLAY);
        this.setStrength(0.0F);
        this.setItemGroup(ItemGroup.DECORATIONS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        switch (var2) {
            case 1:
                return Blocks.COBBLESTONE.getSideTexture(var1);
            case 2:
                return Blocks.STONE_BRICKS.getSideTexture(var1);
            case 3:
                return Blocks.STONE_BRICKS.getTexture(var1, 1);
            case 4:
                return Blocks.STONE_BRICKS.getTexture(var1, 2);
            case 5:
                return Blocks.STONE_BRICKS.getTexture(var1, 3);
            default:
                return Blocks.STONE.getSideTexture(var1);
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

    public static boolean method_6494(Block var0) {
        return var0 == Blocks.STONE || var0 == Blocks.COBBLESTONE || var0 == Blocks.STONE_BRICKS;
    }

    public static int method_6495(Block var0, int var1) {
        if (var1 == 0) {
            if (var0 == Blocks.COBBLESTONE) {
                return 1;
            }

            if (var0 == Blocks.STONE_BRICKS) {
                return 2;
            }
        } else if (var0 == Blocks.STONE_BRICKS) {
            switch (var1) {
                case 1:
                    return 3;
                case 2:
                    return 4;
                case 3:
                    return 5;
            }
        }

        return 0;
    }

    public static ImmutablePair method_6496(int var0) {
        switch (var0) {
            case 1:
                return new ImmutablePair<>(Blocks.COBBLESTONE, 0);
            case 2:
                return new ImmutablePair<>(Blocks.STONE_BRICKS, 0);
            case 3:
                return new ImmutablePair<>(Blocks.STONE_BRICKS, 1);
            case 4:
                return new ImmutablePair<>(Blocks.STONE_BRICKS, 2);
            case 5:
                return new ImmutablePair<>(Blocks.STONE_BRICKS, 3);
            default:
                return new ImmutablePair<>(Blocks.STONE, 0);
        }
    }

    @Override
    protected ItemStack method_448(int var1) {
        switch (var1) {
            case 1:
                return new ItemStack(Blocks.COBBLESTONE);
            case 2:
                return new ItemStack(Blocks.STONE_BRICKS);
            case 3:
                return new ItemStack(Blocks.STONE_BRICKS, 1, 1);
            case 4:
                return new ItemStack(Blocks.STONE_BRICKS, 1, 2);
            case 5:
                return new ItemStack(Blocks.STONE_BRICKS, 1, 3);
            default:
                return new ItemStack(Blocks.STONE);
        }
    }

    @Override
    public void method_410(World var1, int var2, int var3, int var4, int var5, float var6, int var7) {
        if (!var1.isClient) {
            SilverfishEntity var8 = new SilverfishEntity(var1);
            var8.refreshPositionAndAngles(var2 + 0.5, var3, var4 + 0.5, 0.0F, 0.0F);
            var1.spawnEntity(var8);
            var8.playSpawnEffects();
        }
    }

    @Override
    public int method_463(World var1, int var2, int var3, int var4) {
        return var1.getBlockData(var2, var3, var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        for (int var4 = 0; var4 < field_7465.length; var4++) {
            var3.add(new ItemStack(var1, 1, var4));
        }
    }
}

