package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public abstract class AxisBlock extends Block {
    private static final List MODEL_VARIANTS = Lists.newArrayList("upright", "side_n", "side_e");
    @Environment(EnvType.CLIENT)
    protected Sprite topSprite;

    protected AxisBlock(Material var1) {
        super(var1);
    }

    @Override
    public int getRenderType() {
        return 43;
    }

    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Override
    public int getPlacementMetadata(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7) {
        int var8 = var7 & 3;
        byte var9 = 0;
        switch (var3) {
            case NORTH:
            case SOUTH:
                var9 = 8;
                break;
            case EAST:
            case WEST:
                var9 = 4;
                break;
            case UP:
            case DOWN:
                var9 = 0;
        }

        return var8 | var9;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        int var3 = var2 & 3;
        if ((var2 & 12) > 8) {
            return this.getSideSprite(var3);
        } else {
            return var1 != Direction.UP && var1 != Direction.DOWN ? this.getSideSprite(var3) : this.getTopSprite(var3);
        }
    }

    @Environment(EnvType.CLIENT)
    protected abstract Sprite getSideSprite(int i);

    @Environment(EnvType.CLIENT)
    protected Sprite getTopSprite(int var1) {
        return this.topSprite;
    }

    @Override
    public int getDropItemMetadata(int var1) {
        return var1 & 3;
    }

    public int getAxis(int var1) {
        return var1 & 3;
    }

    @Override
    protected ItemStack getSilkTouchDrop(int var1) {
        return new ItemStack(Item.byBlock(this), 1, this.getAxis(var1));
    }
}

