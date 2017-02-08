package net.minecraft.entity.decoration;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class PaintingEntity extends DecorationEntity {
    public PaintingEntity.Motive motive;

    public PaintingEntity(World world) {
        super(world);
    }

    public PaintingEntity(World world, BlockPos blockPos, Direction direction) {
        super(world, blockPos);
        List<PaintingEntity.Motive> list = Lists.newArrayList();
        int i = 0;

        for (PaintingEntity.Motive motive : PaintingEntity.Motive.values()) {
            this.motive = motive;
            this.setDirection(direction);
            if (this.canSurvive()) {
                list.add(motive);
                int j = motive.width * motive.height;
                if (j > i) {
                    i = j;
                }
            }
        }

        if (!list.isEmpty()) {
            Iterator<PaintingEntity.Motive> iterator = list.iterator();

            while (iterator.hasNext()) {
                PaintingEntity.Motive motive2 = iterator.next();
                if (motive2.width * motive2.height < i) {
                    iterator.remove();
                }
            }

            this.motive = list.get(this.random.nextInt(list.size()));
        }

        this.setDirection(direction);
    }

    @Environment(EnvType.CLIENT)
    public PaintingEntity(World world, BlockPos blockPos, Direction direction, String string) {
        this(world, blockPos, direction);

        for (PaintingEntity.Motive motive : PaintingEntity.Motive.values()) {
            if (motive.name.equals(string)) {
                this.motive = motive;
                break;
            }
        }

        this.setDirection(direction);
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        nbtCompound.putString("Motive", this.motive.name);
        super.writeCustomNbt(nbtCompound);
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        String string = nbtCompound.getString("Motive");

        for (PaintingEntity.Motive motive : PaintingEntity.Motive.values()) {
            if (motive.name.equals(string)) {
                this.motive = motive;
            }
        }

        if (this.motive == null) {
            this.motive = PaintingEntity.Motive.KEBAB;
        }

        super.readCustomNbt(nbtCompound);
    }

    @Override
    public int getWidth() {
        return this.motive.width;
    }

    @Override
    public int getHeight() {
        return this.motive.height;
    }

    @Override
    public void onAttack(@Nullable Entity entity) {
        if (this.world.getGameRules().getBoolean("doEntityDrops")) {
            this.playSound(SoundEvents.ENTITY_PAINTING_BREAK, 1.0F, 1.0F);
            if (entity instanceof PlayerEntity) {
                PlayerEntity playerEntity = (PlayerEntity)entity;
                if (playerEntity.abilities.creativeMode) {
                    return;
                }
            }

            this.dropItem(new ItemStack(Items.PAINTING), 0.0F);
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

    @Environment(EnvType.CLIENT)
    @Override
    public void lerpPositionAndAngles(double d, double e, double f, float g, float h, int i, boolean bl) {
        BlockPos blockPos = this.pos.add(d - this.x, e - this.y, f - this.z);
        this.setPosition(blockPos.getX(), blockPos.getY(), blockPos.getZ());
    }

    public enum Motive {
        KEBAB("Kebab", 16, 16, 0, 0),
        AZTEC("Aztec", 16, 16, 16, 0),
        ALBAN("Alban", 16, 16, 32, 0),
        AZTEC2("Aztec2", 16, 16, 48, 0),
        BOMB("Bomb", 16, 16, 64, 0),
        PLANT("Plant", 16, 16, 80, 0),
        WASTELAND("Wasteland", 16, 16, 96, 0),
        POOL("Pool", 32, 16, 0, 32),
        COURBET("Courbet", 32, 16, 32, 32),
        SEA("Sea", 32, 16, 64, 32),
        SUNSET("Sunset", 32, 16, 96, 32),
        CREEBET("Creebet", 32, 16, 128, 32),
        WANDERER("Wanderer", 16, 32, 0, 64),
        GRAHAM("Graham", 16, 32, 16, 64),
        MATCH("Match", 32, 32, 0, 128),
        BUST("Bust", 32, 32, 32, 128),
        STAGE("Stage", 32, 32, 64, 128),
        VOID("Void", 32, 32, 96, 128),
        SKULL_AND_ROSES("SkullAndRoses", 32, 32, 128, 128),
        WTIHER("Wither", 32, 32, 160, 128),
        FIGHTERS("Fighters", 64, 32, 0, 96),
        POINTER("Pointer", 64, 64, 0, 192),
        PIGSCENE("Pigscene", 64, 64, 64, 192),
        BURNING_SKULL("BurningSkull", 64, 64, 128, 192),
        SKELETON("Skeleton", 64, 48, 192, 64),
        DONKEY_KONG("DonkeyKong", 64, 48, 192, 112);

        public static final int SKULL_AND_ROSES_LENGTH = "SkullAndRoses".length();
        public final String name;
        public final int width;
        public final int height;
        public final int u;
        public final int v;

        Motive(String string, int i, int j, int k, int l) {
            this.name = string;
            this.width = i;
            this.height = j;
            this.u = k;
            this.v = l;
        }
    }
}

