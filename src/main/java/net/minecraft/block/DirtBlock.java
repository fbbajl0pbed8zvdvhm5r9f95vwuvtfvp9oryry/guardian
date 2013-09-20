package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class DirtBlock extends Block {
    public static final String[] VARIANTS = new String[]{"default", "default", "podzol"};
    @Environment(EnvType.CLIENT)
    private Sprite spriteTop;
    @Environment(EnvType.CLIENT)
    private Sprite spriteSide;

    protected DirtBlock() {
        super(Material.DIRT);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        if (var2 == 2) {
            if (var1 == 1) {
                return this.spriteTop;
            }

            if (var1 != 0) {
                return this.spriteSide;
            }
        }

        return this.sprite;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(WorldView var1, int var2, int var3, int var4, int var5) {
        int var6 = var1.getBlockMetadata(var2, var3, var4);
        if (var6 == 2) {
            if (var5 == 1) {
                return this.spriteTop;
            }

            if (var5 != 0) {
                Material var7 = var1.getBlock(var2, var3 + 1, var4).getMaterial();
                if (var7 == Material.SNOW_LAYER || var7 == Material.SNOW) {
                    return Blocks.GRASS.getSprite(var1, var2, var3, var4, var5);
                }

                Block var8 = var1.getBlock(var2, var3 + 1, var4);
                if (var8 != Blocks.DIRT && var8 != Blocks.GRASS) {
                    return this.spriteSide;
                }
            }
        }

        return this.sprite;
    }

    @Override
    public int getDropItemMetadata(int var1) {
        return 0;
    }

    @Override
    protected ItemStack getSilkTouchDrop(int var1) {
        if (var1 == 1) {
            var1 = 0;
        }

        return super.getSilkTouchDrop(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        var3.add(new ItemStack(this, 1, 0));
        var3.add(new ItemStack(this, 1, 2));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        super.registerSprites(var1);
        this.spriteTop = var1.registerSprite(this.getSpriteName() + "_" + "podzol_top");
        this.spriteSide = var1.registerSprite(this.getSpriteName() + "_" + "podzol_side");
    }

    @Override
    public int getPickItemMetadata(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockMetadata(var2, var3, var4);
        if (var5 == 1) {
            var5 = 0;
        }

        return var5;
    }
}

