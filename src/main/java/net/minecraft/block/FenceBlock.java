package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.LeadItem;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.Box;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class FenceBlock extends Block {
    private final String field_5551;

    public FenceBlock(int var1, String var2, Material var3) {
        super(var1, var3);
        this.field_5551 = var2;
        this.setItemGroup(ItemGroup.DECORATIONS);
    }

    @Override
    public void appendCollisionBoxes(World var1, int var2, int var3, int var4, Box var5, List var6, Entity var7) {
        boolean var8 = this.method_314(var1, var2, var3, var4 - 1);
        boolean var9 = this.method_314(var1, var2, var3, var4 + 1);
        boolean var10 = this.method_314(var1, var2 - 1, var3, var4);
        boolean var11 = this.method_314(var1, var2 + 1, var3, var4);
        float var12 = 0.375F;
        float var13 = 0.625F;
        float var14 = 0.375F;
        float var15 = 0.625F;
        if (var8) {
            var14 = 0.0F;
        }

        if (var9) {
            var15 = 1.0F;
        }

        if (var8 || var9) {
            this.setBoundingBox(var12, 0.0F, var14, var13, 1.5F, var15);
            super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
        }

        var14 = 0.375F;
        var15 = 0.625F;
        if (var10) {
            var12 = 0.0F;
        }

        if (var11) {
            var13 = 1.0F;
        }

        if (var10 || var11 || !var8 && !var9) {
            this.setBoundingBox(var12, 0.0F, var14, var13, 1.5F, var15);
            super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
        }

        if (var8) {
            var14 = 0.0F;
        }

        if (var9) {
            var15 = 1.0F;
        }

        this.setBoundingBox(var12, 0.0F, var14, var13, 1.0F, var15);
    }

    @Override
    public void onRender(BlockView var1, int var2, int var3, int var4) {
        boolean var5 = this.method_314(var1, var2, var3, var4 - 1);
        boolean var6 = this.method_314(var1, var2, var3, var4 + 1);
        boolean var7 = this.method_314(var1, var2 - 1, var3, var4);
        boolean var8 = this.method_314(var1, var2 + 1, var3, var4);
        float var9 = 0.375F;
        float var10 = 0.625F;
        float var11 = 0.375F;
        float var12 = 0.625F;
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

        this.setBoundingBox(var9, 0.0F, var11, var10, 1.0F, var12);
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean method_446(BlockView var1, int var2, int var3, int var4) {
        return false;
    }

    @Override
    public int getBlockType() {
        return 11;
    }

    public boolean method_314(BlockView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlock(var2, var3, var4);
        if (var5 != this.id && var5 != Block.FENCE_GATE.id) {
            Block var6 = Block.BLOCKS[var5];
            return var6 != null && var6.material.isOpaque() && var6.renderAsNormalBlock() ? var6.material != Material.PUMPKIN : false;
        } else {
            return true;
        }
    }

    public static boolean method_313(int var0) {
        return var0 == Block.WOODEN_FENCE.id || var0 == Block.NETHER_BRICK_FENCE.id;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderSide(BlockView var1, int var2, int var3, int var4, int var5) {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.side = var1.registerTexture(this.field_5551);
    }

    @Override
    public boolean onActivated(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        return var1.isClient ? true : LeadItem.method_6331(var5, var1, var2, var3, var4);
    }
}

