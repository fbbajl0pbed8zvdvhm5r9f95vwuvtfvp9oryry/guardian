package net.minecraft;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

final class class_4619 implements Runnable {
    class_4619(World var1, BlockPos var2) {
        this.field_9269 = var1;
        this.field_9270 = var2;
    }

    @Override
    public void run() {
        Chunk var1 = this.field_9269.getChunk(this.field_9270);

        for (int var2 = this.field_9270.getY() - 1; var2 >= 0; var2--) {
            BlockPos var3 = new BlockPos(this.field_9270.getX(), var2, this.field_9270.getZ());
            if (!var1.hasDirectSunlight(var3)) {
                break;
            }

            BlockState var4 = this.field_9269.getBlockState(var3);
            if (var4.getBlock() == Blocks.BEACON) {
                ((ServerWorld)this.field_9269).submit(new class_4620(this, var3));
            }
        }
    }
}

