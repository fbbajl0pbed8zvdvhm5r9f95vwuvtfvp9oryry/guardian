package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2560;
import net.minecraft.block.entity.BannerBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class BannerBlock extends BlockWithEntity {
    public static final DirectionProperty FACING = DirectionProperty.of("facing", class_2560.HORIZONTAL);
    public static final IntProperty ROTATION = IntProperty.of("rotation", 0, 15);

    protected BannerBlock() {
        super(Material.WOOD);
        float var1 = 0.25F;
        float var2 = 1.0F;
        this.setBoundingBox(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, var2, 0.5F + var1);
    }

    @Override
    public String getTranslatedName() {
        return CommonI18n.translate("item.banner.white.name");
    }

    @Override
    public Box getCollisionBox(World var1, BlockPos var2, BlockState var3) {
        return null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getSelectionBox(World var1, BlockPos var2) {
        this.setBoundingBox(var1, var2);
        return super.getSelectionBox(var1, var2);
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean blocksMovement(BlockView var1, BlockPos var2) {
        return true;
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new BannerBlockEntity();
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Items.BANNER;
    }

    @Override
    public void randomDropAsItem(World var1, BlockPos var2, BlockState var3, float var4, int var5) {
        BlockEntity var6 = var1.getBlockEntity(var2);
        if (var6 instanceof BannerBlockEntity) {
            ItemStack var7 = new ItemStack(Items.BANNER, 1, ((BannerBlockEntity)var6).getBase());
            NbtCompound var8 = new NbtCompound();
            var6.toNbt(var8);
            var8.remove("x");
            var8.remove("y");
            var8.remove("z");
            var8.remove("id");
            var7.putSubNbt("BlockEntityTag", var8);
            onBlockBreak(var1, var2, var7);
        } else {
            super.randomDropAsItem(var1, var2, var3, var4, var5);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Items.BANNER;
    }

    @Override
    public boolean canBePlacedAtPos(World var1, BlockPos var2) {
        return !this.isAdjacentToCactus(var1, var2) && super.canBePlacedAtPos(var1, var2);
    }

    @Override
    public void harvest(World var1, PlayerEntity var2, BlockPos var3, BlockState var4, BlockEntity var5) {
        if (var5 instanceof BannerBlockEntity) {
            BannerBlockEntity var6 = (BannerBlockEntity)var5;
            ItemStack var7 = new ItemStack(Items.BANNER, 1, ((BannerBlockEntity)var5).getBase());
            NbtCompound var8 = new NbtCompound();
            BannerBlockEntity.toNbt(var8, var6.getBase(), var6.getPatternsNbt());
            var7.putSubNbt("BlockEntityTag", var8);
            onBlockBreak(var1, var3, var7);
        } else {
            super.harvest(var1, var2, var3, var4, null);
        }
    }
}

