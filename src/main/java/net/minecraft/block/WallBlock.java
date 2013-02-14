package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class WallBlock extends Block {
    public static final String[] VARIANTS = new String[]{"normal", "mossy"};

    public WallBlock(int var1, Block var2) {
        super(var1, var2.material);
        this.setStrength(var2.miningTime);
        this.setBlastResistance(var2.blastResistance / 3.0F);
        this.setSounds(var2.sounds);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        return var2 == 1 ? Block.MOSSY_COBBLESTONE.getSprite(var1) : Block.COBBLESTONE.getSprite(var1);
    }

    @Override
    public int getRenderType() {
        return 32;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public boolean canWalkThrough(WorldView var1, int var2, int var3, int var4) {
        return false;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public void updateShape(WorldView var1, int var2, int var3, int var4) {
        boolean var5 = this.shouldConnectTo(var1, var2, var3, var4 - 1);
        boolean var6 = this.shouldConnectTo(var1, var2, var3, var4 + 1);
        boolean var7 = this.shouldConnectTo(var1, var2 - 1, var3, var4);
        boolean var8 = this.shouldConnectTo(var1, var2 + 1, var3, var4);
        float var9 = 0.25F;
        float var10 = 0.75F;
        float var11 = 0.25F;
        float var12 = 0.75F;
        float var13 = 1.0F;
        if (var5) {
            var11 = 0.0F;
        }

        if (var6) {
            var12 = 1.0F;
        }

        if (var7) {
            var9 = 0.0F;
        }

        if (var8) {
            var10 = 1.0F;
        }

        if (var5 && var6 && !var7 && !var8) {
            var13 = 0.8125F;
            var9 = 0.3125F;
            var10 = 0.6875F;
        } else if (!var5 && !var6 && var7 && var8) {
            var13 = 0.8125F;
            var11 = 0.3125F;
            var12 = 0.6875F;
        }

        this.setShape(var9, 0.0F, var11, var10, var13, var12);
    }

    @Override
    public Box getCollisionShape(World var1, int var2, int var3, int var4) {
        this.updateShape(var1, var2, var3, var4);
        this.maxY = 1.5;
        return super.getCollisionShape(var1, var2, var3, var4);
    }

    public boolean shouldConnectTo(WorldView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlock(var2, var3, var4);
        if (var5 != this.id && var5 != Block.FENCE_GATE.id) {
            Block var6 = Block.BY_ID[var5];
            return var6 != null && var6.material.isSolidBlocking() && var6.isCube() ? var6.material != Material.PUMPKIN : false;
        } else {
            return true;
        }
    }

    @Override
    public int getDropItemMetadata(int var1) {
        return var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(int var1, CreativeModeTab var2, List<ItemStack> var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, int var2, int var3, int var4, int var5) {
        return var5 == 0 ? super.shouldRenderFace(var1, var2, var3, var4, var5) : true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
    }
}

