package net.minecraft;

import net.minecraft.block.Blocks;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.SkullBlock;
import net.minecraft.block.dispenser.DispenseItemBehavior;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.IBlockSource;
import net.minecraft.world.World;

final class Bootstrap__76645586 extends DispenseItemBehavior {
    private boolean spawnedWither = true;

    @Override
    protected ItemStack dispenseItem(IBlockSource var1, ItemStack var2) {
        World var3 = var1.getWorld();
        Direction var4 = DispenserBlock.getDirection(var1.getBlockMetadata());
        BlockPos var5 = var1.getPos().offset(var4);
        SkullBlock var6 = (SkullBlock)Blocks.SKULL;
        if (!var3.isAir(var5) || !var6.canSpawn(var3, var5, var2)) {
            this.spawnedWither = false;
        } else if (!var3.isClient) {
            var3.setBlockWithMetadata(var5, var6, Direction.UP.getId(), 3);
            BlockEntity var7 = var3.getBlockEntity(var5);
            if (var7 != null && var7 instanceof SkullBlockEntity) {
                String var8 = "";
                if (var2.hasNbt() && var2.getNbt().contains("SkullOwner", 8)) {
                    var8 = var2.getNbt().getString("SkullOwner");
                }

                ((SkullBlockEntity)var7).setSkullType(var2.getMetadata(), var8);
                ((SkullBlockEntity)var7).setRotation(var4.getOpposite().getIdHorizontal() * 4);
                ((SkullBlock)Blocks.SKULL).trySpawn(var3, var5, (SkullBlockEntity)var7);
            }

            var2.size--;
        }

        return var2;
    }

    @Override
    protected void playSound(IBlockSource var1) {
        if (this.spawnedWither) {
            var1.getWorld().doEvent(1000, var1.getPos(), 0);
        } else {
            var1.getWorld().doEvent(1001, var1.getPos(), 0);
        }
    }
}

