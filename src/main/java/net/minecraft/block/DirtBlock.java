package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class DirtBlock extends Block {
    public static final String[] field_7447 = new String[]{"default", "default", "podzol"};
    @Environment(EnvType.CLIENT)
    private Texture field_7448;
    @Environment(EnvType.CLIENT)
    private Texture field_7446;

    protected DirtBlock() {
        super(Material.DIRT);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        if (var2 == 2) {
            if (var1 == 1) {
                return this.field_7448;
            }

            if (var1 != 0) {
                return this.field_7446;
            }
        }

        return this.side;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture method_4794(BlockView var1, int var2, int var3, int var4, int var5) {
        int var6 = var1.getBlockData(var2, var3, var4);
        if (var6 == 2) {
            if (var5 == 1) {
                return this.field_7448;
            }

            if (var5 != 0) {
                Material var7 = var1.getBlock(var2, var3 + 1, var4).getMaterial();
                if (var7 == Material.SNOW_LAYER || var7 == Material.SNOW) {
                    return Blocks.GRASS.method_4794(var1, var2, var3, var4, var5);
                }

                Block var8 = var1.getBlock(var2, var3 + 1, var4);
                if (var8 != Blocks.DIRT && var8 != Blocks.GRASS) {
                    return this.field_7446;
                }
            }
        }

        return this.side;
    }

    @Override
    public int method_431(int var1) {
        return 0;
    }

    @Override
    protected ItemStack method_448(int var1) {
        if (var1 == 1) {
            var1 = 0;
        }

        return super.method_448(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        var3.add(new ItemStack(this, 1, 0));
        var3.add(new ItemStack(this, 1, 2));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        super.registerTextures(var1);
        this.field_7448 = var1.registerTexture(this.getTextureName() + "_" + "podzol_top");
        this.field_7446 = var1.registerTexture(this.getTextureName() + "_" + "podzol_side");
    }

    @Override
    public int method_463(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockData(var2, var3, var4);
        if (var5 == 1) {
            var5 = 0;
        }

        return var5;
    }
}

