package net.minecraft.entity.global;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.AddGlobalEntityS2CPacket;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;

public class LightningBoltEntity extends Entity {
    private int stage;
    public long seed;
    private int fireAttempts;
    private final boolean trap;
    @Nullable
    private ServerPlayerEntity channeller;

    public LightningBoltEntity(World world, double d, double e, double f, boolean bl) {
        super(EntityType.LIGHTNING_BOLT, world);
        this.ignoreCameraFrustum = true;
        this.setPositionAndAngles(d, e, f, 0.0F, 0.0F);
        this.stage = 2;
        this.seed = this.random.nextLong();
        this.fireAttempts = this.random.nextInt(3) + 1;
        this.trap = bl;
        Difficulty difficulty = world.getDifficulty();
        if (difficulty == Difficulty.NORMAL || difficulty == Difficulty.HARD) {
            this.summonFire(4);
        }
    }

    @Override
    public SoundCategory getSoundCategory() {
        return SoundCategory.WEATHER;
    }

    public void setChanneller(@Nullable ServerPlayerEntity serverPlayerEntity) {
        this.channeller = serverPlayerEntity;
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
                this.seed = this.random.nextLong();
                this.summonFire(0);
            }
        }

        if (this.stage >= 0) {
            if (this.world.isClient) {
                this.world.setLightningCooldown(2);
            } else if (!this.trap) {
                double d = 3.0;
                List<Entity> list = this.world
                    .getEntities(this, new Box(this.x - 3.0, this.y - 3.0, this.z - 3.0, this.x + 3.0, this.y + 6.0 + 3.0, this.z + 3.0), Entity::isAlive);

                for (Entity entity : list) {
                    entity.struckByLightning(this);
                }

                if (this.channeller != null) {
                    CriterionTriggers.CHANNELED_LIGHTNING.run(this.channeller, list);
                }
            }
        }
    }

    private void summonFire(int i) {
        if (!this.trap && !this.world.isClient && this.world.getGameRules().getBoolean(GameRules.DO_FIRE_TICK)) {
            BlockState blockState = Blocks.FIRE.defaultState();
            BlockPos blockPos = new BlockPos(this);
            if (this.world.getBlockState(blockPos).isAir() && blockState.canSurvive(this.world, blockPos)) {
                this.world.setBlockState(blockPos, blockState);
            }

            for (int j = 0; j < i; j++) {
                BlockPos blockPos2 = blockPos.add(this.random.nextInt(3) - 1, this.random.nextInt(3) - 1, this.random.nextInt(3) - 1);
                if (this.world.getBlockState(blockPos2).isAir() && blockState.canSurvive(this.world, blockPos2)) {
                    this.world.setBlockState(blockPos2, blockState);
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRender(double d) {
        double e = 64.0 * getViewDistanceScaling();
        return d < e * e;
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

    @Override
    public Packet<?> m_00781305() {
        return new AddGlobalEntityS2CPacket(this);
    }
}

