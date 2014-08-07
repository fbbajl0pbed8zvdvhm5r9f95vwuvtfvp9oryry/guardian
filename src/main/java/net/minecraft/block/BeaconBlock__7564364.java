package net.minecraft.block;

import net.minecraft.block.state.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;

final class BeaconBlock__7564364 implements Runnable {
    BeaconBlock__7564364(World var1, BlockPos var2) {
        this.f_9399162 = var1;
        this.f_8060977 = var2;
    }

    @Override
    public void run() {
        WorldChunk var1 = this.f_9399162.getChunk(this.f_8060977);

        for (int var2 = this.f_8060977.getY() - 1; var2 >= 0; var2--) {
            BlockPos var3 = new BlockPos(this.f_8060977.getX(), var2, this.f_8060977.getZ());
            if (!var1.hasSkyAccess(var3)) {
                break;
            }

            BlockState var4 = this.f_9399162.getBlockState(var3);
            if (var4.getBlock() == Blocks.BEACON) {
                ((ServerWorld)this.f_9399162).execute(new BeaconBlock__83737086__2149193(this, var3));
            }
        }
    }
}

