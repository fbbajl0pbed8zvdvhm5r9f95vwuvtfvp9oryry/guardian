package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.inventory.EnderChestInventory;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class EnderChestBlock extends BlockWithBlockEntity {
    protected EnderChestBlock() {
        super(Material.STONE);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
        this.setShape(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.875F, 0.9375F);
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
    public int getRenderType() {
        return 2;
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return Item.byBlock(Blocks.OBSIDIAN);
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 8;
    }

    @Override
    protected boolean hasSilkTouchDrops() {
        return true;
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, LivingEntity var3, ItemStack var4) {
        Direction var5 = Direction.DOWN;
        int var6 = MathHelper.floor(var3.yaw * 4.0F / 360.0F + 0.5) & 3;
        if (var6 == 0) {
            var5 = Direction.NORTH;
        }

        if (var6 == 1) {
            var5 = Direction.EAST;
        }

        if (var6 == 2) {
            var5 = Direction.SOUTH;
        }

        if (var6 == 3) {
            var5 = Direction.WEST;
        }

        var1.setBlockMetadata(var2, var5.getId(), 2);
    }

    @Override
    public boolean use(World var1, BlockPos var2, PlayerEntity var3, Direction var4, float var5, float var6, float var7) {
        EnderChestInventory var8 = var3.getEnderChestInventory();
        EnderChestBlockEntity var9 = (EnderChestBlockEntity)var1.getBlockEntity(var2);
        if (var8 == null || var9 == null) {
            return true;
        }

        if (var1.getBlock(var2.up()).isSolid()) {
            return true;
        }

        if (var1.isClient) {
            return true;
        }

        var8.setCurrentBlockEntity(var9);
        var3.openChestMenu(var8);
        return true;
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new EnderChestBlockEntity();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, BlockPos var2, Random var3) {
        for (int var4 = 0; var4 < 3; var4++) {
            double var5 = var2.getX() + var3.nextFloat();
            double var7 = var2.getY() + var3.nextFloat();
            double var9 = var2.getZ() + var3.nextFloat();
            double var11 = 0.0;
            double var13 = 0.0;
            double var15 = 0.0;
            int var17 = var3.nextInt(2) * 2 - 1;
            int var18 = var3.nextInt(2) * 2 - 1;
            var11 = (var3.nextFloat() - 0.5) * 0.125;
            var13 = (var3.nextFloat() - 0.5) * 0.125;
            var15 = (var3.nextFloat() - 0.5) * 0.125;
            var9 = var2.getZ() + 0.5 + 0.25 * var18;
            var15 = var3.nextFloat() * 1.0F * var18;
            var5 = var2.getX() + 0.5 + 0.25 * var17;
            var11 = var3.nextFloat() * 1.0F * var17;
            var1.addParticle(ParticleType.PORTAL, var5, var7, var9, var11, var13, var15);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite("obsidian");
    }
}

