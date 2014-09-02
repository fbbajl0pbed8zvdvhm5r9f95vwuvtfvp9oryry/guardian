package net.minecraft;

import com.mojang.authlib.GameProfile;
import net.minecraft.block.Blocks;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.SkullBlock;
import net.minecraft.block.dispenser.ItemDispenserBehavior;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.util.math.BlockPointer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

final class class_4911 extends ItemDispenserBehavior {
    private boolean field_11747 = true;

    @Override
    protected ItemStack dispenseSilently(BlockPointer var1, ItemStack var2) {
        World var3 = var1.getWorld();
        Direction var4 = DispenserBlock.getDirection(var1.getBlockStateData());
        BlockPos var5 = var1.getBlockPos().offset(var4);
        SkullBlock var6 = Blocks.SKULL;
        if (!var3.isAir(var5) || !var6.canDispense(var3, var5, var2)) {
            this.field_11747 = false;
        } else if (!var3.isClient) {
            var3.setBlockState(var5, var6.getDefaultState().with(SkullBlock.FACING, Direction.UP), 3);
            BlockEntity var7 = var3.getBlockEntity(var5);
            if (var7 instanceof SkullBlockEntity) {
                if (var2.getData() == 3) {
                    GameProfile var8 = null;
                    if (var2.hasNbt()) {
                        NbtCompound var9 = var2.getNbt();
                        if (var9.contains("SkullOwner", 10)) {
                            var8 = NbtHelper.toGameProfile(var9.getCompound("SkullOwner"));
                        } else if (var9.contains("SkullOwner", 8)) {
                            var8 = new GameProfile(null, var9.getString("SkullOwner"));
                        }
                    }

                    ((SkullBlockEntity)var7).setOwnerAndType(var8);
                } else {
                    ((SkullBlockEntity)var7).setSkullType(var2.getData());
                }

                ((SkullBlockEntity)var7).setRotation(var4.getOpposite().getHorizontal() * 4);
                Blocks.SKULL.trySpawnEntity(var3, var5, (SkullBlockEntity)var7);
            }

            var2.count--;
        }

        return var2;
    }

    @Override
    protected void playSound(BlockPointer var1) {
        if (this.field_11747) {
            var1.getWorld().syncGlobalEvent(1000, var1.getBlockPos(), 0);
        } else {
            var1.getWorld().syncGlobalEvent(1001, var1.getBlockPos(), 0);
        }
    }
}

