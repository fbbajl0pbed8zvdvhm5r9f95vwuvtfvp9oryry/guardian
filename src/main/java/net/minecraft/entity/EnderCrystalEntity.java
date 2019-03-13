package net.minecraft.entity;

import java.util.Optional;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.AddEntityS2CPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.dimension.TheEndDimension;
import net.minecraft.world.dimension.end.DragonFight;
import net.minecraft.world.explosion.Explosion;

public class EnderCrystalEntity extends Entity {
    private static final DataAttribute<Optional<BlockPos>> BEAM_TARGET = SyncedData.registerSerializer(
        EnderCrystalEntity.class, DataSerializers.OPTIONAL_BLOCK_POS
    );
    private static final DataAttribute<Boolean> SHOW_BOTTOM = SyncedData.registerSerializer(EnderCrystalEntity.class, DataSerializers.BOOLEAN);
    public int renderTicks;

    public EnderCrystalEntity(EntityType<? extends EnderCrystalEntity> entityType, World world) {
        super(entityType, world);
        this.blocksBuilding = true;
        this.renderTicks = this.random.nextInt(100000);
    }

    public EnderCrystalEntity(World world, double d, double e, double f) {
        this(EntityType.ENDER_CRYSTAL, world);
        this.setPosition(d, e, f);
    }

    @Override
    protected boolean makesSteps() {
        return false;
    }

    @Override
    protected void registerSyncedData() {
        this.getSyncedData().register(BEAM_TARGET, Optional.empty());
        this.getSyncedData().register(SHOW_BOTTOM, true);
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        this.renderTicks++;
        if (!this.world.isClient) {
            BlockPos blockPos = new BlockPos(this);
            if (this.world.dimension instanceof TheEndDimension && this.world.getBlockState(blockPos).isAir()) {
                this.world.setBlockState(blockPos, Blocks.FIRE.defaultState());
            }
        }
    }

    @Override
    protected void writeCustomNbt(NbtCompound nbtCompound) {
        if (this.getBeamTarget() != null) {
            nbtCompound.put("BeamTarget", NbtUtils.writeBlockPos(this.getBeamTarget()));
        }

        nbtCompound.putBoolean("ShowBottom", this.getShowBottom());
    }

    @Override
    protected void readCustomNbt(NbtCompound nbtCompound) {
        if (nbtCompound.contains("BeamTarget", 10)) {
            this.setBeamTarget(NbtUtils.readBlockPos(nbtCompound.getCompound("BeamTarget")));
        }

        if (nbtCompound.contains("ShowBottom", 1)) {
            this.setShowBottom(nbtCompound.getBoolean("ShowBottom"));
        }
    }

    @Override
    public boolean hasCollision() {
        return true;
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        if (this.isInvulnerable(damageSource)) {
            return false;
        }

        if (damageSource.getAttacker() instanceof EnderDragonEntity) {
            return false;
        }

        if (!this.removed && !this.world.isClient) {
            this.remove();
            if (!this.world.isClient) {
                if (!damageSource.isExplosive()) {
                    this.world.explode(null, this.x, this.y, this.z, 6.0F, Explosion.C_0195050.f_5680471);
                }

                this.removed(damageSource);
            }
        }

        return true;
    }

    @Override
    public void discard() {
        this.removed(DamageSource.GENERIC);
        super.discard();
    }

    private void removed(DamageSource damageSource) {
        if (this.world.dimension instanceof TheEndDimension) {
            TheEndDimension theEndDimension = (TheEndDimension)this.world.dimension;
            DragonFight dragonFight = theEndDimension.getDragonFight();
            if (dragonFight != null) {
                dragonFight.onCrystalDestroyed(this, damageSource);
            }
        }
    }

    public void setBeamTarget(@Nullable BlockPos blockPos) {
        this.getSyncedData().set(BEAM_TARGET, Optional.ofNullable(blockPos));
    }

    @Nullable
    public BlockPos getBeamTarget() {
        return this.getSyncedData().get(BEAM_TARGET).orElse(null);
    }

    public void setShowBottom(boolean bl) {
        this.getSyncedData().set(SHOW_BOTTOM, bl);
    }

    public boolean getShowBottom() {
        return this.getSyncedData().get(SHOW_BOTTOM);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRender(double d) {
        return super.shouldRender(d) || this.getBeamTarget() != null;
    }

    @Override
    public Packet<?> m_6528338() {
        return new AddEntityS2CPacket(this);
    }
}

