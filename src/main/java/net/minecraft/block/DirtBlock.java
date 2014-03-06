package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class DirtBlock extends Block {
    private static final List MODEL_VARIANTS = Lists.newArrayList("dirt", "podzol");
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
    public Sprite getSprite(Direction var1, int var2) {
        if (var2 == 2) {
            if (var1 == Direction.UP) {
                return this.spriteTop;
            }

            if (var1 != Direction.DOWN) {
                return this.spriteSide;
            }
        }

        return this.sprite;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(WorldView var1, BlockPos var2, Direction var3) {
        int var4 = var1.getBlockMetadata(var2);
        if (var4 == 2) {
            if (var3 == Direction.UP) {
                return this.spriteTop;
            }

            if (var3 != Direction.DOWN) {
                Material var5 = var1.getBlock(var2.up()).getMaterial();
                if (var5 == Material.SNOW_LAYER || var5 == Material.SNOW) {
                    return Blocks.GRASS.getSprite(var1, var2, var3);
                }

                Block var6 = var1.getBlock(var2.up());
                if (var6 != Blocks.DIRT && var6 != Blocks.GRASS) {
                    return this.spriteSide;
                }
            }
        }

        return this.sprite;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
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
    public int getPickItemMetadata(World var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        if (var3 == 1) {
            var3 = 0;
        }

        return var3;
    }

    @Override
    public int getRenderType() {
        return 43;
    }
}

