package net.minecraft.block;

import net.minecraft.block.state.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;

final class BeaconBlock__83737086 implements Runnable {
    BeaconBlock__83737086(World var1, BlockPos var2) {
        this.f_74730221 = var1;
        this.f_19847686 = var2;
    }

    @Override
    public void run() {
        WorldChunk var1 = this.f_74730221.getChunk(this.f_19847686);

        for (int var2 = this.f_19847686.getY() - 1; var2 >= 0; var2--) {
            BlockPos var3 = new BlockPos(this.f_19847686.getX(), var2, this.f_19847686.getZ());
            if (!var1.hasSkyAccess(var3)) {
                break;
            }

            BlockState var4 = this.f_74730221.getBlockState(var3);
            if (var4.getBlock() == Blocks.BEACON) {
                ((ServerWorld)this.f_74730221).executeTask(new BeaconBlock__83737086__38173728(this, var3));
            }
        }
    }
}

