package net.minecraft.world.entity.decoration;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundAddPaintingPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;

public class Painting extends HangingEntity {
    public Motive motive;

    public Painting(EntityType<? extends Painting> entityType, Level level) {
        super(entityType, level);
    }

    public Painting(Level level, BlockPos pos, Direction facingDirection) {
        super(EntityType.PAINTING, level, pos);
        List<Motive> list = Lists.newArrayList();
        int i = 0;

        for (Motive motive : Registry.MOTIVE) {
            this.motive = motive;
            this.setDirection(facingDirection);
            if (this.survives()) {
                list.add(motive);
                int j = motive.getWidth() * motive.getHeight();
                if (j > i) {
                    i = j;
                }
            }
        }

        if (!list.isEmpty()) {
            Iterator<Motive> iterator = list.iterator();

            while (iterator.hasNext()) {
                Motive motive2 = iterator.next();
                if (motive2.getWidth() * motive2.getHeight() < i) {
                    iterator.remove();
                }
            }

            this.motive = list.get(this.random.nextInt(list.size()));
        }

        this.setDirection(facingDirection);
    }

    @Environment(EnvType.CLIENT)
    public Painting(Level level, BlockPos pos, Direction facingDirection, Motive motive) {
        this(level, pos, facingDirection);
        this.motive = motive;
        this.setDirection(facingDirection);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        compound.putString("Motive", Registry.MOTIVE.getKey(this.motive).toString());
        compound.putByte("Facing", (byte)this.direction.get2DDataValue());
        super.addAdditionalSaveData(compound);
    }

    /**
     * (abstract) Protected helper method to read subclass entity data from NBT.
     */
    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        this.motive = Registry.MOTIVE.get(ResourceLocation.tryParse(compound.getString("Motive")));
        this.direction = Direction.from2DDataValue(compound.getByte("Facing"));
        super.readAdditionalSaveData(compound);
        this.setDirection(this.direction);
    }

    @Override
    public int getWidth() {
        return this.motive == null ? 1 : this.motive.getWidth();
    }

    @Override
    public int getHeight() {
        return this.motive == null ? 1 : this.motive.getHeight();
    }

    /**
     * Called when this entity is broken. Entity parameter may be null.
     */
    @Override
    public void dropItem(@Nullable Entity brokenEntity) {
        if (this.level.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
            this.playSound(SoundEvents.PAINTING_BREAK, 1.0F, 1.0F);
            if (brokenEntity instanceof Player) {
                Player player = (Player)brokenEntity;
                if (player.abilities.instabuild) {
                    return;
                }
            }

            this.spawnAtLocation(Items.PAINTING);
        }
    }

    @Override
    public void playPlacementSound() {
        this.playSound(SoundEvents.PAINTING_PLACE, 1.0F, 1.0F);
    }

    /**
     * Sets the location and rotation of the entity in the world.
     */
    @Override
    public void moveTo(double x, double y, double z, float yaw, float pitch) {
        this.setPos(x, y, z);
    }

    @Override
    public Packet<?> getAddEntityPacket() {
        return new ClientboundAddPaintingPacket(this);
    }

    /**
     * Sets a target for the client to interpolate towards over the next few ticks
     */
    @Environment(EnvType.CLIENT)
    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int posRotationIncrements, boolean teleport) {
        BlockPos blockPos = this.pos.offset(x - this.getX(), y - this.getY(), z - this.getZ());
        this.setPos(blockPos.getX(), blockPos.getY(), blockPos.getZ());
    }
}

