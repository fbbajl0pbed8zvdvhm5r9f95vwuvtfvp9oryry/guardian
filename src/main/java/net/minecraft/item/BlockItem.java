package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.SnowLayerBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class BlockItem extends Item {
    protected final Block block;

    public BlockItem(Block var1) {
        this.block = var1;
    }

    public BlockItem setTranslationKey(String var1) {
        super.setTranslationKey(var1);
        return this;
    }

    @Override
    public boolean use(ItemStack var1, PlayerEntity var2, World var3, BlockPos var4, Direction var5, float var6, float var7, float var8) {
        BlockState var9 = var3.getBlockState(var4);
        Block var10 = var9.getBlock();
        if (var10 == Blocks.SNOW_LAYER && (Integer)var9.get(SnowLayerBlock.LAYERS) < 1) {
            var5 = Direction.UP;
        } else if (!var10.isReplaceable(var3, var4)) {
            var4 = var4.offset(var5);
        }

        if (var1.count == 0) {
            return false;
        }

        if (!var2.canModify(var4, var5, var1)) {
            return false;
        }

        if (var4.getY() == 255 && this.block.getMaterial().isSolid()) {
            return false;
        }

        if (var3.canBlockBePlaced(this.block, var4, false, var5, null, var1)) {
            int var11 = this.getMeta(var1.getData());
            BlockState var12 = this.block.getStateFromData(var3, var4, var5, var6, var7, var8, var11, var2);
            if (var3.setBlockState(var4, var12, 3)) {
                var12 = var3.getBlockState(var4);
                if (var12.getBlock() == this.block) {
                    method_11270(var3, var4, var1);
                    this.block.onPlaced(var3, var4, var12, var2, var1);
                }

                var3.playSound(
                    var4.getX() + 0.5F,
                    var4.getY() + 0.5F,
                    var4.getZ() + 0.5F,
                    this.block.soundGroup.getPlaceId(),
                    (this.block.soundGroup.getVolume() + 1.0F) / 2.0F,
                    this.block.soundGroup.getPitch() * 0.8F
                );
                var1.count--;
            }

            return true;
        } else {
            return false;
        }
    }

    public static boolean method_11270(World var0, BlockPos var1, ItemStack var2) {
        if (var2.hasNbt() && var2.getNbt().contains("BlockEntityTag", 10)) {
            BlockEntity var3 = var0.getBlockEntity(var1);
            if (var3 != null) {
                NbtCompound var4 = new NbtCompound();
                NbtCompound var5 = (NbtCompound)var4.copy();
                var3.toNbt(var4);
                NbtCompound var6 = (NbtCompound)var2.getNbt().get("BlockEntityTag");
                var4.copyFrom(var6);
                var4.putInt("x", var1.getX());
                var4.putInt("y", var1.getY());
                var4.putInt("z", var1.getZ());
                if (!var4.equals(var5)) {
                    var3.fromNbt(var4);
                    var3.markDirty();
                    return true;
                }
            }
        }

        return false;
    }

    @Environment(EnvType.CLIENT)
    public boolean canPlaceItemBlock(World var1, BlockPos var2, Direction var3, PlayerEntity var4, ItemStack var5) {
        Block var6 = var1.getBlockState(var2).getBlock();
        if (var6 == Blocks.SNOW_LAYER) {
            var3 = Direction.UP;
        } else if (!var6.isReplaceable(var1, var2)) {
            var2 = var2.offset(var3);
        }

        return var1.canBlockBePlaced(this.block, var2, false, var3, null, var5);
    }

    @Override
    public String getTranslationKey(ItemStack var1) {
        return this.block.getTranslationKey();
    }

    @Override
    public String getTranslationKey() {
        return this.block.getTranslationKey();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ItemGroup getItemGroup() {
        return this.block.getItemGroup();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        this.block.appendItemStacks(var1, var2, var3);
    }

    public Block getBlock() {
        return this.block;
    }
}

