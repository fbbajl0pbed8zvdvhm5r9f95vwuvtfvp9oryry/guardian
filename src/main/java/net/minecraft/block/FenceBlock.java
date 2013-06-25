package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.LeadItem;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class FenceBlock extends Block {
    private final String blockSprite;

    public FenceBlock(int var1, String var2, Material var3) {
        super(var1, var3);
        this.blockSprite = var2;
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public void addCollisions(World var1, int var2, int var3, int var4, Box var5, List var6, Entity var7) {
        boolean var8 = this.shouldConnectTo(var1, var2, var3, var4 - 1);
        boolean var9 = this.shouldConnectTo(var1, var2, var3, var4 + 1);
        boolean var10 = this.shouldConnectTo(var1, var2 - 1, var3, var4);
        boolean var11 = this.shouldConnectTo(var1, var2 + 1, var3, var4);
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
            this.setShape(var12, 0.0F, var14, var13, 1.5F, var15);
            super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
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
            this.setShape(var12, 0.0F, var14, var13, 1.5F, var15);
            super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
        }

        if (var8) {
            var14 = 0.0F;
        }

        if (var9) {
            var15 = 1.0F;
        }

        this.setShape(var12, 0.0F, var14, var13, 1.0F, var15);
    }

    @Override
    public void updateShape(WorldView var1, int var2, int var3, int var4) {
        boolean var5 = this.shouldConnectTo(var1, var2, var3, var4 - 1);
        boolean var6 = this.shouldConnectTo(var1, var2, var3, var4 + 1);
        boolean var7 = this.shouldConnectTo(var1, var2 - 1, var3, var4);
        boolean var8 = this.shouldConnectTo(var1, var2 + 1, var3, var4);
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

        this.setShape(var9, 0.0F, var11, var10, 1.0F, var12);
    }

    @Override
    public boolean isSolidRender() {
        return false;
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
    public int getRenderType() {
        return 11;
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

    public static boolean shouldConnectTo(int var0) {
        return var0 == Block.FENCE.id || var0 == Block.NETHER_BRICK_FENCE.id;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, int var2, int var3, int var4, int var5) {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite(this.blockSprite);
    }

    @Override
    public boolean use(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        return var1.isMultiplayer ? true : LeadItem.attachLead(var5, var1, var2, var3, var4);
    }
}

