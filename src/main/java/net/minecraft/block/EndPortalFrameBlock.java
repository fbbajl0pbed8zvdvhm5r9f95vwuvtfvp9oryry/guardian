package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class EndPortalFrameBlock extends Block {
    private static final List MODEL_VARIANTS = Lists.newArrayList("empty_s", "empty_w", "empty_n", "empty_e", "filled_s", "filled_w", "filled_n", "filled_e");
    @Environment(EnvType.CLIENT)
    private Sprite spriteTop;
    @Environment(EnvType.CLIENT)
    private Sprite spriteEye;

    public EndPortalFrameBlock() {
        super(Material.STONE);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        if (var1 == Direction.UP) {
            return this.spriteTop;
        } else if (var1 == Direction.DOWN) {
            return Blocks.END_STONE.getSprite(var1);
        } else {
            return var1 == Direction.SOUTH ? this.spriteEye : this.sprite;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite(this.getSpriteName() + "_side");
        this.spriteTop = var1.registerSprite(this.getSpriteName() + "_top");
        this.spriteEye = var1.registerSprite(this.getSpriteName() + "_eye");
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public int getRenderType() {
        return 43;
    }

    @Override
    public void resetShape() {
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.8125F, 1.0F);
    }

    @Override
    public void addCollisions(World var1, BlockPos var2, Box var3, List var4, Entity var5) {
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.8125F, 1.0F);
        super.addCollisions(var1, var2, var3, var4, var5);
        int var6 = var1.getBlockMetadata(var2);
        if (hasEye(var6)) {
            this.setShape(0.3125F, 0.8125F, 0.3125F, 0.6875F, 1.0F, 0.6875F);
            super.addCollisions(var1, var2, var3, var4, var5);
        }

        this.resetShape();
    }

    public static boolean hasEye(int var0) {
        return (var0 & 4) != 0;
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return null;
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, LivingEntity var3, ItemStack var4) {
        int var5 = ((MathHelper.floor(var3.yaw * 4.0F / 360.0F + 0.5) & 3) + 2) % 4;
        var1.setBlockMetadata(var2, var5, 2);
    }

    @Override
    public boolean isAnalogSignalSource() {
        return true;
    }

    @Override
    public int getAnalogSignal(World var1, BlockPos var2, int var3) {
        int var4 = var1.getBlockMetadata(var2);
        return hasEye(var4) ? 15 : 0;
    }
}

