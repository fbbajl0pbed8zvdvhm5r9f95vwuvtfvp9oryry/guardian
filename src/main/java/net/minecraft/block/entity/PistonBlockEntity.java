package net.minecraft.block.entity;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Tickable;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;

public class PistonBlockEntity extends BlockEntity implements Tickable {
    private BlockState pushedBlock;
    private Direction direction;
    private boolean extending;
    private boolean source;
    private float progress;
    private float lastProgress;
    private List affectedEntities = Lists.newArrayList();

    public PistonBlockEntity() {
    }

    public PistonBlockEntity(BlockState var1, Direction var2, boolean var3, boolean var4) {
        this.pushedBlock = var1;
        this.direction = var2;
        this.extending = var3;
        this.source = var4;
    }

    public BlockState getPushedBlock() {
        return this.pushedBlock;
    }

    @Override
    public int getDataValue() {
        return 0;
    }

    public boolean isExtending() {
        return this.extending;
    }

    public Direction getFacing() {
        return this.direction;
    }

    @Environment(EnvType.CLIENT)
    public boolean isSource() {
        return this.source;
    }

    public float getAmountExtended(float var1) {
        if (var1 > 1.0F) {
            var1 = 1.0F;
        }

        return this.lastProgress + (this.progress - this.lastProgress) * var1;
    }

    private void pushEntities(float var1, float var2) {
        if (this.extending) {
            var1 = 1.0F - var1;
        } else {
            var1--;
        }

        Box var3 = Blocks.PISTON_EXTENSION.getCollisionBox(this.world, this.pos, this.pushedBlock, var1, this.direction);
        if (var3 != null) {
            List var4 = this.world.getEntitiesIn(null, var3);
            if (!var4.isEmpty()) {
                this.affectedEntities.addAll(var4);

                for (Entity var6 : this.affectedEntities) {
                    if (this.pushedBlock.getBlock() == Blocks.SLIME_BLOCK && this.extending) {
                        switch (this.direction.method_10538()) {
                            case X:
                                var6.velocityX = this.direction.getOffsetX();
                                break;
                            case Y:
                                var6.velocityY = this.direction.getOffsetY();
                                break;
                            case Z:
                                var6.velocityZ = this.direction.getOffsetZ();
                        }
                    } else {
                        var6.move(var2 * this.direction.getOffsetX(), var2 * this.direction.getOffsetY(), var2 * this.direction.getOffsetZ());
                    }
                }

                this.affectedEntities.clear();
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public float getRenderOffsetX(float var1) {
        return this.extending
            ? (this.getAmountExtended(var1) - 1.0F) * this.direction.getOffsetX()
            : (1.0F - this.getAmountExtended(var1)) * this.direction.getOffsetX();
    }

    @Environment(EnvType.CLIENT)
    public float getRenderOffsetY(float var1) {
        return this.extending
            ? (this.getAmountExtended(var1) - 1.0F) * this.direction.getOffsetY()
            : (1.0F - this.getAmountExtended(var1)) * this.direction.getOffsetY();
    }

    @Environment(EnvType.CLIENT)
    public float getRenderOffsetZ(float var1) {
        return this.extending
            ? (this.getAmountExtended(var1) - 1.0F) * this.direction.getOffsetZ()
            : (1.0F - this.getAmountExtended(var1)) * this.direction.getOffsetZ();
    }

    public void finish() {
        if (this.lastProgress < 1.0F && this.world != null) {
            this.lastProgress = this.progress = 1.0F;
            this.world.removeBlockEntity(this.pos);
            this.markRemoved();
            if (this.world.getBlockState(this.pos).getBlock() == Blocks.PISTON_EXTENSION) {
                this.world.setBlockState(this.pos, this.pushedBlock, 3);
                this.world.neighbourUpdate(this.pos, this.pushedBlock.getBlock());
            }
        }
    }

    @Override
    public void tick() {
        this.lastProgress = this.progress;
        if (this.lastProgress >= 1.0F) {
            this.pushEntities(1.0F, 0.25F);
            this.world.removeBlockEntity(this.pos);
            this.markRemoved();
            if (this.world.getBlockState(this.pos).getBlock() == Blocks.PISTON_EXTENSION) {
                this.world.setBlockState(this.pos, this.pushedBlock, 3);
                this.world.neighbourUpdate(this.pos, this.pushedBlock.getBlock());
            }
        } else {
            this.progress += 0.5F;
            if (this.progress >= 1.0F) {
                this.progress = 1.0F;
            }

            if (this.extending) {
                this.pushEntities(this.progress, this.progress - this.lastProgress + 0.0625F);
            }
        }
    }

    @Override
    public void fromNbt(NbtCompound var1) {
        super.fromNbt(var1);
        this.pushedBlock = Block.getById(var1.getInt("blockId")).stateFromData(var1.getInt("blockData"));
        this.direction = Direction.getById(var1.getInt("facing"));
        this.lastProgress = this.progress = var1.getFloat("progress");
        this.extending = var1.getBoolean("extending");
    }

    @Override
    public void toNbt(NbtCompound var1) {
        super.toNbt(var1);
        var1.putInt("blockId", Block.getIdByBlock(this.pushedBlock.getBlock()));
        var1.putInt("blockData", this.pushedBlock.getBlock().getData(this.pushedBlock));
        var1.putInt("facing", this.direction.getId());
        var1.putFloat("progress", this.lastProgress);
        var1.putBoolean("extending", this.extending);
    }
}

