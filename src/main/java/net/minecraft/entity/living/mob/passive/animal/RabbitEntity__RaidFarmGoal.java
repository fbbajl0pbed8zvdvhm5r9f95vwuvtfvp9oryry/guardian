package net.minecraft.entity.living.mob.passive.animal;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.CarrotsBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.ai.goal.GoToBlockGoal;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

class RabbitEntity__RaidFarmGoal extends GoToBlockGoal {
    private final RabbitEntity rabbit;
    private boolean hungry;
    private boolean hasTarget = false;

    public RabbitEntity__RaidFarmGoal(RabbitEntity var1) {
        super(var1, 0.7F, 16);
        this.rabbit = var1;
    }

    @Override
    public boolean canStart() {
        if (this.cooldown <= 0) {
            if (!this.rabbit.world.getGameRules().getBoolean("mobGriefing")) {
                return false;
            }

            this.hasTarget = false;
            this.hungry = RabbitEntity.m_70041030(this.rabbit);
        }

        return super.canStart();
    }

    @Override
    public boolean shouldContinue() {
        return this.hasTarget && !this.rabbit.isTamed() && super.shouldContinue();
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
        this.rabbit.getLookControl().lookAt(this.target.getX() + 0.5, this.target.getY() + 1, this.target.getZ() + 0.5, 10.0F, this.rabbit.getLookPitchSpeed());
        if (this.hasReachedTarget()) {
            World var1 = this.rabbit.world;
            BlockPos var2 = this.target.up();
            BlockState var3 = var1.getBlockState(var2);
            Block var4 = var3.getBlock();
            if (this.hasTarget && var4 instanceof CarrotsBlock && (Integer)var3.get(CarrotsBlock.AGE) == 7) {
                var1.setBlockState(var2, Blocks.AIR.defaultState(), 2);
                var1.breakBlock(var2, true);
                this.rabbit.onEatFromGarden();
            }

            this.hasTarget = false;
            this.cooldown = 10;
        }
    }

    @Override
    protected boolean isValidTarget(World var1, BlockPos var2) {
        Block var3 = var1.getBlockState(var2).getBlock();
        if (var3 == Blocks.FARMLAND) {
            var2 = var2.up();
            BlockState var4 = var1.getBlockState(var2);
            var3 = var4.getBlock();
            if (var3 instanceof CarrotsBlock && (Integer)var4.get(CarrotsBlock.AGE) == 7 && this.hungry && !this.hasTarget) {
                this.hasTarget = true;
                return true;
            }
        }

        return false;
    }
}

