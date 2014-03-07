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
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class WallBlock extends Block {
    protected static final List MODEL_VARIANTS = Lists.newArrayList(
        "inventory",
        "none",
        "n",
        "e",
        "s",
        "w",
        "ne",
        "es",
        "sw",
        "nw",
        "ns",
        "ew",
        "nse",
        "sew",
        "swn",
        "new",
        "nsew",
        "mossy_none",
        "mossy_n",
        "mossy_e",
        "mossy_s",
        "mossy_w",
        "mossy_ne",
        "mossy_es",
        "mossy_sw",
        "mossy_nw",
        "mossy_ns",
        "mossy_ew",
        "mossy_nse",
        "mossy_sew",
        "mossy_swn",
        "mossy_new",
        "mossy_nsew",
        "above_ns",
        "above_ew",
        "above_mossy_ns",
        "above_mossy_ew"
    );
    public static final String[] VARIANTS = new String[]{"normal", "mossy"};

    public WallBlock(Block var1) {
        super(var1.material);
        this.setStrength(var1.miningTime);
        this.setBlastResistance(var1.blastResistance / 3.0F);
        this.setSounds(var1.sounds);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        return var2 == 1 ? Blocks.MOSSY_COBBLESTONE.getSprite(var1) : Blocks.COBBLESTONE.getSprite(var1);
    }

    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Override
    public int getRenderType() {
        return 43;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public boolean canWalkThrough(WorldView var1, BlockPos var2) {
        return false;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        boolean var3 = this.shouldConnectTo(var1, var2.north());
        boolean var4 = this.shouldConnectTo(var1, var2.south());
        boolean var5 = this.shouldConnectTo(var1, var2.west());
        boolean var6 = this.shouldConnectTo(var1, var2.east());
        float var7 = 0.25F;
        float var8 = 0.75F;
        float var9 = 0.25F;
        float var10 = 0.75F;
        float var11 = 1.0F;
        if (var3) {
            var9 = 0.0F;
        }

        if (var4) {
            var10 = 1.0F;
        }

        if (var5) {
            var7 = 0.0F;
        }

        if (var6) {
            var8 = 1.0F;
        }

        if (var3 && var4 && !var5 && !var6) {
            var11 = 0.8125F;
            var7 = 0.3125F;
            var8 = 0.6875F;
        } else if (!var3 && !var4 && var5 && var6) {
            var11 = 0.8125F;
            var9 = 0.3125F;
            var10 = 0.6875F;
        }

        this.setShape(var7, 0.0F, var9, var8, var11, var10);
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2) {
        this.updateShape(var1, var2);
        this.maxY = 1.5;
        return super.getCollisionShape(var1, var2);
    }

    public boolean shouldConnectTo(WorldView var1, BlockPos var2) {
        Block var3 = var1.getBlock(var2);
        if (var3 == Blocks.BARRIER) {
            return false;
        } else if (var3 == this || var3 == Blocks.FENCE_GATE) {
            return true;
        } else {
            return var3.material.isSolidBlocking() && var3.isCube() ? var3.material != Material.PUMPKIN : false;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
    }

    @Override
    public int getDropItemMetadata(int var1) {
        return var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, BlockPos var2, Direction var3) {
        return var3 == Direction.DOWN ? super.shouldRenderFace(var1, var2, var3) : true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
    }
}

