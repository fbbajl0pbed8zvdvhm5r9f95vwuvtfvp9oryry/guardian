package net.minecraft.world.entity.decoration;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class LeashFenceKnotEntity extends HangingEntity {
    public LeashFenceKnotEntity(EntityType<? extends LeashFenceKnotEntity> entityType, Level level) {
        super(entityType, level);
    }

    public LeashFenceKnotEntity(Level level, BlockPos pos) {
        super(EntityType.LEASH_KNOT, level, pos);
        this.setPos(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
        float f = 0.125F;
        float g = 0.1875F;
        float h = 0.25F;
        this.setBoundingBox(
            new AABB(
                this.getX() - 0.1875, this.getY() - 0.25 + 0.125, this.getZ() - 0.1875, this.getX() + 0.1875, this.getY() + 0.25 + 0.125, this.getZ() + 0.1875
            )
        );
        this.forcedLoading = true;
    }

    /**
     * Sets the x,y,z of the entity from the given parameters. Also seems to set up a bounding box.
     */
    @Override
    public void setPos(double x, double y, double z) {
        super.setPos(Mth.floor(x) + 0.5, Mth.floor(y) + 0.5, Mth.floor(z) + 0.5);
    }

    /**
     * Updates the entity bounding box based on current facing
     */
    @Override
    protected void recalculateBoundingBox() {
        this.setPosRaw(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5);
    }

    /**
     * Updates facing and bounding box based on it
     */
    @Override
    public void setDirection(Direction facingDirection) {
    }

    @Override
    public int getWidth() {
        return 9;
    }

    @Override
    public int getHeight() {
        return 9;
    }

    @Override
    protected float getEyeHeight(Pose pose, EntityDimensions size) {
        return -0.0625F;
    }

    /**
     * Checks if the entity is in range to render.
     */
    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 1024.0;
    }

    /**
     * Called when this entity is broken. Entity parameter may be null.
     */
    @Override
    public void dropItem(@Nullable Entity brokenEntity) {
        this.playSound(SoundEvents.LEASH_KNOT_BREAK, 1.0F, 1.0F);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
    }

    /**
     * (abstract) Protected helper method to read subclass entity data from NBT.
     */
    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (this.level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        boolean bl = false;
        double d = 7.0;
        List<Mob> list = this.level
            .getEntitiesOfClass(
                Mob.class, new AABB(this.getX() - 7.0, this.getY() - 7.0, this.getZ() - 7.0, this.getX() + 7.0, this.getY() + 7.0, this.getZ() + 7.0)
            );

        for (Mob mob : list) {
            if (mob.getLeashHolder() == player) {
                mob.setLeashedTo(this, true);
                bl = true;
            }
        }

        if (!bl) {
            this.remove();
            if (player.abilities.instabuild) {
                for (Mob mob2 : list) {
                    if (mob2.isLeashed() && mob2.getLeashHolder() == this) {
                        mob2.dropLeash(true, false);
                    }
                }
            }
        }

        return InteractionResult.CONSUME;
    }

    /**
     * checks to make sure painting can be placed there
     */
    @Override
    public boolean survives() {
        return this.level.getBlockState(this.pos).getBlock().is(BlockTags.FENCES);
    }

    public static LeashFenceKnotEntity getOrCreateKnot(Level level, BlockPos pos) {
        int i = pos.getX();
        int j = pos.getY();
        int k = pos.getZ();

        for (LeashFenceKnotEntity leashFenceKnotEntity : level.getEntitiesOfClass(
            LeashFenceKnotEntity.class, new AABB(i - 1.0, j - 1.0, k - 1.0, i + 1.0, j + 1.0, k + 1.0)
        )) {
            if (leashFenceKnotEntity.getPos().equals(pos)) {
                return leashFenceKnotEntity;
            }
        }

        LeashFenceKnotEntity leashFenceKnotEntity2 = new LeashFenceKnotEntity(level, pos);
        level.addFreshEntity(leashFenceKnotEntity2);
        leashFenceKnotEntity2.playPlacementSound();
        return leashFenceKnotEntity2;
    }

    @Override
    public void playPlacementSound() {
        this.playSound(SoundEvents.LEASH_KNOT_PLACE, 1.0F, 1.0F);
    }

    @Override
    public Packet<?> getAddEntityPacket() {
        return new ClientboundAddEntityPacket(this, this.getType(), 0, this.getPos());
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Vec3 getRopeHoldPosition(float partialTicks) {
        return this.getPosition(partialTicks).add(0.0, 0.2, 0.0);
    }
}

