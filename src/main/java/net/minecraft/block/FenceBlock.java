package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.CreativeModeTab;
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
    public Box getCollisionShape(World var1, int var2, int var3, int var4) {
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

        return Box.getPool().create(var2 + var9, var3, var4 + var11, var2 + var10, var3 + 1.5F, var4 + var12);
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
}

