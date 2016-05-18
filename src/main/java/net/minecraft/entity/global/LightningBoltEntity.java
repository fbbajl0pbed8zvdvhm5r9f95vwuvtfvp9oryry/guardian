package net.minecraft.entity.global;

import java.util.List;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;

public class LightningBoltEntity extends GlobalEntity {
    private int stage;
    public long seed;
    private int fireAttempts;
    private final boolean trap;

    public LightningBoltEntity(World world, double d, double e, double f, boolean bl) {
        super(world);
        this.setPositionAndAngles(d, e, f, 0.0F, 0.0F);
        this.stage = 2;
        this.seed = this.random.nextLong();
        this.fireAttempts = this.random.nextInt(3) + 1;
        this.trap = bl;
        BlockPos blockPos = new BlockPos(this);
        if (!bl
            && !world.isClient
            && world.getGameRules().getBoolean("doFireTick")
            && (world.getDifficulty() == Difficulty.NORMAL || world.getDifficulty() == Difficulty.HARD)
            && world.isAreaLoaded(blockPos, 10)) {
            if (world.getBlockState(blockPos).getMaterial() == Material.AIR && Blocks.FIRE.canBePlaced(world, blockPos)) {
                world.setBlockState(blockPos, Blocks.FIRE.defaultState());
            }

            for (int i = 0; i < 4; i++) {
                BlockPos blockPos2 = blockPos.add(this.random.nextInt(3) - 1, this.random.nextInt(3) - 1, this.random.nextInt(3) - 1);
                if (world.getBlockState(blockPos2).getMaterial() == Material.AIR && Blocks.FIRE.canBePlaced(world, blockPos2)) {
                    world.setBlockState(blockPos2, Blocks.FIRE.defaultState());
                }
            }
        }
    }

    @Override
    public SoundCategory getSoundCategory() {
        return SoundCategory.WEATHER;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.stage == 2) {
            this.world
                .playSound(
                    null, this.x, this.y, this.z, SoundEvents.ENTITY_LIGHTNING_THUNDER, SoundCategory.WEATHER, 10000.0F, 0.8F + this.random.nextFloat() * 0.2F
                );
            this.world
                .playSound(
                    null, this.x, this.y, this.z, SoundEvents.ENTITY_LIGHTNING_IMPACT, SoundCategory.WEATHER, 2.0F, 0.5F + this.random.nextFloat() * 0.2F
                );
        }

        this.stage--;
        if (this.stage < 0) {
            if (this.fireAttempts == 0) {
                this.remove();
            } else if (this.stage < -this.random.nextInt(10)) {
                this.fireAttempts--;
                this.stage = 1;
                if (!this.trap && !this.world.isClient) {
                    this.seed = this.random.nextLong();
                    BlockPos blockPos = new BlockPos(this);
                    if (this.world.getGameRules().getBoolean("doFireTick")
                        && this.world.isAreaLoaded(blockPos, 10)
                        && this.world.getBlockState(blockPos).getMaterial() == Material.AIR
                        && Blocks.FIRE.canBePlaced(this.world, blockPos)) {
                        this.world.setBlockState(blockPos, Blocks.FIRE.defaultState());
                    }
                }
            }
        }

        if (this.stage >= 0) {
            if (this.world.isClient) {
                this.world.setLightningCooldown(2);
            } else if (!this.trap) {
                double d = 3.0;
                List<Entity> list = this.world
                    .getEntities(this, new Box(this.x - 3.0, this.y - 3.0, this.z - 3.0, this.x + 3.0, this.y + 6.0 + 3.0, this.z + 3.0));

                for (int i = 0; i < list.size(); i++) {
                    Entity entity = list.get(i);
                    entity.struckByLightning(this);
                }
            }
        }
    }

    @Override
    protected void registerSyncedData() {
    }

    @Override
    protected void readCustomNbt(NbtCompound nbtCompound) {
    }

    @Override
    protected void writeCustomNbt(NbtCompound nbtCompound) {
    }
}

