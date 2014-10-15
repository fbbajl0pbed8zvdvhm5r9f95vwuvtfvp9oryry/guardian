package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BannerBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.locale.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction__Plane;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class BannerBlock extends BlockWithBlockEntity {
    public static final DirectionProperty FACING = DirectionProperty.of("facing", Direction__Plane.HORIZONTAL);
    public static final IntegerProperty ROTATION = IntegerProperty.of("rotation", 0, 15);

    protected BannerBlock() {
        super(Material.WOOD);
        float var1 = 0.25F;
        float var2 = 1.0F;
        this.setShape(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, var2, 0.5F + var1);
    }

    @Override
    public String getName() {
        return I18n.translate("item.banner.white.name");
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2, BlockState var3) {
        return null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getOutlineShape(World var1, BlockPos var2) {
        this.updateShape(var1, var2);
        return super.getOutlineShape(var1, var2);
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public boolean canWalkThrough(WorldView var1, BlockPos var2) {
        return true;
    }

    @Override
    public boolean isSolidRender() {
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
    public void dropItems(World var1, BlockPos var2, BlockState var3, float var4, int var5) {
        BlockEntity var6 = var1.getBlockEntity(var2);
        if (var6 instanceof BannerBlockEntity) {
            ItemStack var7 = new ItemStack(Items.BANNER, 1, ((BannerBlockEntity)var6).getBase());
            NbtCompound var8 = new NbtCompound();
            var6.writeNbt(var8);
            var8.remove("x");
            var8.remove("y");
            var8.remove("z");
            var8.remove("id");
            var7.addToNbt("BlockEntityTag", var8);
            dropItem(var1, var2, var7);
        } else {
            super.dropItems(var1, var2, var3, var4, var5);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Items.BANNER;
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        return !this.isNeighboringCactus(var1, var2) && super.canBePlaced(var1, var2);
    }

    @Override
    public void afterMinedByPlayer(World var1, PlayerEntity var2, BlockPos var3, BlockState var4, BlockEntity var5) {
        if (var5 instanceof BannerBlockEntity) {
            BannerBlockEntity var6 = (BannerBlockEntity)var5;
            ItemStack var7 = new ItemStack(Items.BANNER, 1, ((BannerBlockEntity)var5).getBase());
            NbtCompound var8 = new NbtCompound();
            BannerBlockEntity.writeNbt(var8, var6.getBase(), var6.getPatternsNbt());
            var7.addToNbt("BlockEntityTag", var8);
            dropItem(var1, var3, var7);
        } else {
            super.afterMinedByPlayer(var1, var2, var3, var4, null);
        }
    }
}

