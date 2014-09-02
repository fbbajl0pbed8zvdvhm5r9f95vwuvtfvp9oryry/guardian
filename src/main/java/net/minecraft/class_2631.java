package net.minecraft;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CarrotsBlock;
import net.minecraft.entity.ai.goal.MoveToTargetPosGoal;
import net.minecraft.entity.passive.RabbitEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

class class_2631 extends MoveToTargetPosGoal {
    private final RabbitEntity field_12003;
    private boolean field_12004;
    private boolean field_12005 = false;

    public class_2631(RabbitEntity var1) {
        super(var1, 0.7F, 16);
        this.field_12003 = var1;
    }

    @Override
    public boolean canStart() {
        if (this.cooldown <= 0) {
            if (!this.field_12003.world.getGameRules().getBoolean("mobGriefing")) {
                return false;
            }

            this.field_12005 = false;
            this.field_12004 = RabbitEntity.method_11075(this.field_12003);
        }

        return super.canStart();
    }

    @Override
    public boolean shouldContinue() {
        return this.field_12005 && super.shouldContinue();
    }

    @Override
    public void start() {
        super.start();
    }

    @Override
    public void stop() {
        super.stop();
    }

    @Override
    public void tick() {
        super.tick();
        this.field_12003
            .getLookControl()
            .lookAt(this.targetPos.getX() + 0.5, this.targetPos.getY() + 1, this.targetPos.getZ() + 0.5, 10.0F, this.field_12003.getLookPitchSpeed());
        if (this.hasReached()) {
            World var1 = this.field_12003.world;
            BlockPos var2 = this.targetPos.up();
            BlockState var3 = var1.getBlockState(var2);
            Block var4 = var3.getBlock();
            if (this.field_12005 && var4 instanceof CarrotsBlock && (Integer)var3.get(CarrotsBlock.AGE) == 7) {
                var1.setBlockState(var2, Blocks.AIR.getDefaultState(), 2);
                var1.removeBlock(var2, true);
                this.field_12003.method_11085();
            }

            this.field_12005 = false;
            this.cooldown = 10;
        }
    }

    @Override
    protected boolean isTargetPos(World var1, BlockPos var2) {
        Block var3 = var1.getBlockState(var2).getBlock();
        if (var3 == Blocks.FARMLAND) {
            var2 = var2.up();
            BlockState var4 = var1.getBlockState(var2);
            var3 = var4.getBlock();
            if (var3 instanceof CarrotsBlock && (Integer)var4.get(CarrotsBlock.AGE) == 7 && this.field_12004 && !this.field_12005) {
                this.field_12005 = true;
                return true;
            }
        }

        return false;
    }
}

