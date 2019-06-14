package net.minecraft.entity.decoration;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.AddPaintingS2CPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;

public class PaintingEntity extends DecorationEntity {
    public Motive motive;

    public PaintingEntity(EntityType<? extends PaintingEntity> entityType, World world) {
        super(entityType, world);
    }

    public PaintingEntity(World world, BlockPos blockPos, Direction direction) {
        super(EntityType.PAINTING, world, blockPos);
        List<Motive> list = Lists.newArrayList();
        int i = 0;

        for (Motive motive : Registry.MOTIVE) {
            this.motive = motive;
            this.setDirection(direction);
            if (this.canSurvive()) {
                list.add(motive);
                int j = motive.getWidth() * motive.getHeightOffset();
                if (j > i) {
                    i = j;
                }
            }
        }

        if (!list.isEmpty()) {
            Iterator<Motive> iterator = list.iterator();

            while (iterator.hasNext()) {
                Motive motive2 = iterator.next();
                if (motive2.getWidth() * motive2.getHeightOffset() < i) {
                    iterator.remove();
                }
            }

            this.motive = list.get(this.random.nextInt(list.size()));
        }

        this.setDirection(direction);
    }

    @Environment(EnvType.CLIENT)
    public PaintingEntity(World world, BlockPos blockPos, Direction direction, Motive motive) {
        this(world, blockPos, direction);
        this.motive = motive;
        this.setDirection(direction);
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        nbtCompound.putString("Motive", Registry.MOTIVE.getKey(this.motive).toString());
        super.writeCustomNbt(nbtCompound);
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        this.motive = Registry.MOTIVE.getOrDefault(Identifier.parse(nbtCompound.getString("Motive")));
        super.readCustomNbt(nbtCompound);
    }

    @Override
    public int getWidth() {
        return this.motive == null ? 1 : this.motive.getWidth();
    }

    @Override
    public int getHeight() {
        return this.motive == null ? 1 : this.motive.getHeightOffset();
    }

    @Override
    public void onAttack(@Nullable Entity entity) {
        if (this.world.getGameRules().getBoolean(GameRules.DO_ENTITY_DROPS)) {
            this.playSound(SoundEvents.ENTITY_PAINTING_BREAK, 1.0F, 1.0F);
            if (entity instanceof PlayerEntity) {
                PlayerEntity playerEntity = (PlayerEntity)entity;
                if (playerEntity.abilities.creativeMode) {
                    return;
                }
            }

            this.dropItem(Items.PAINTING);
        }
    }

    @Override
    public void playPlacementSound() {
        this.playSound(SoundEvents.ENTITY_PAINTING_PLACE, 1.0F, 1.0F);
    }

    @Override
    public void setPositionAndAngles(double d, double e, double f, float g, float h) {
        this.setPosition(d, e, f);
    }

    @Override
    public Packet<?> m_00781305() {
        return new AddPaintingS2CPacket(this);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void lerpPositionAndAngles(double d, double e, double f, float g, float h, int i, boolean bl) {
        BlockPos blockPos = this.pos.add(d - this.x, e - this.y, f - this.z);
        this.setPosition(blockPos.getX(), blockPos.getY(), blockPos.getZ());
    }
}

