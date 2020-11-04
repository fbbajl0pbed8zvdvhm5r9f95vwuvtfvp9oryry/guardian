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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;

public class Painting extends HangingEntity {
    public Motive motive;

    public Painting(EntityType<? extends Painting> entityType, Level level) {
        super(entityType, level);
    }

    public Painting(Level level, BlockPos blockPos, Direction direction) {
        super(EntityType.PAINTING, level, blockPos);
        List<Motive> list = Lists.newArrayList();
        int i = 0;
        Iterator iterator = Registry.MOTIVE.iterator();

        Motive motive2;
        while(iterator.hasNext()) {
            motive2 = (Motive)iterator.next();
            this.motive = motive2;
            this.setDirection(direction);
            if (this.survives()) {
                list.add(motive2);
                int j = motive2.getWidth() * motive2.getHeight();
                if (j > i) {
                    i = j;
                }
            }
        }

        if (!list.isEmpty()) {
            iterator = list.iterator();

            while(iterator.hasNext()) {
                motive2 = (Motive)iterator.next();
                if (motive2.getWidth() * motive2.getHeight() < i) {
                    iterator.remove();
                }
            }

            this.motive = (Motive)list.get(this.random.nextInt(list.size()));
        }

        this.setDirection(direction);
    }

    @Environment(EnvType.CLIENT)
    public Painting(Level level, BlockPos blockPos, Direction direction, Motive motive) {
        this(level, blockPos, direction);
        this.motive = motive;
        this.setDirection(direction);
    }

    public void addAdditionalSaveData(CompoundTag compoundTag) {
        compoundTag.putString("Motive", Registry.MOTIVE.getKey(this.motive).toString());
        compoundTag.putByte("Facing", (byte)this.direction.get2DDataValue());
        super.addAdditionalSaveData(compoundTag);
    }

    public void readAdditionalSaveData(CompoundTag compoundTag) {
        this.motive = (Motive)Registry.MOTIVE.get(ResourceLocation.tryParse(compoundTag.getString("Motive")));
        this.direction = Direction.from2DDataValue(compoundTag.getByte("Facing"));
        super.readAdditionalSaveData(compoundTag);
        this.setDirection(this.direction);
    }

    public int getWidth() {
        return this.motive == null ? 1 : this.motive.getWidth();
    }

    public int getHeight() {
        return this.motive == null ? 1 : this.motive.getHeight();
    }

    public void dropItem(@Nullable Entity entity) {
        if (this.level.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
            this.playSound(SoundEvents.PAINTING_BREAK, 1.0F, 1.0F);
            if (entity instanceof Player) {
                Player player = (Player)entity;
                if (player.getAbilities().instabuild) {
                    return;
                }
            }

            this.spawnAtLocation(Items.PAINTING);
        }
    }

    public void playPlacementSound() {
        this.playSound(SoundEvents.PAINTING_PLACE, 1.0F, 1.0F);
    }

    public void moveTo(double d, double e, double f, float g, float h) {
        this.setPos(d, e, f);
    }

    public Packet<?> getAddEntityPacket() {
        return new ClientboundAddPaintingPacket(this);
    }

    @Environment(EnvType.CLIENT)
    public void lerpTo(double d, double e, double f, float g, float h, int i, boolean bl) {
        BlockPos blockPos = this.pos.offset(d - this.getX(), e - this.getY(), f - this.getZ());
        this.setPos((double)blockPos.getX(), (double)blockPos.getY(), (double)blockPos.getZ());
    }

    @Environment(EnvType.CLIENT)
    public ItemStack getPickResult() {
        return new ItemStack(Items.PAINTING);
    }
}

