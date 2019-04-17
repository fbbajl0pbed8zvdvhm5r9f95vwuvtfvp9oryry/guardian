package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.packet.s2c.play.EntityEventS2CPacket;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.dimension.Dimension;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.saveddata.SavedData;

public class C_21270082 extends SavedData {
    private final Map<Integer, C_08779115> f_61938155 = Maps.newHashMap();
    private final ServerWorld f_01605761;
    private int f_43110567;
    private int f_64955918;

    public C_21270082(ServerWorld serverWorld) {
        super(m_77643061(serverWorld.dimension));
        this.f_01605761 = serverWorld;
        this.f_43110567 = 1;
        this.markDirty();
    }

    public C_08779115 m_32574934(int i) {
        return this.f_61938155.get(i);
    }

    public void m_65194911() {
        this.f_64955918++;
        Iterator<C_08779115> iterator = this.f_61938155.values().iterator();

        while (iterator.hasNext()) {
            C_08779115 c_08779115 = iterator.next();
            if (c_08779115.m_30854598()) {
                iterator.remove();
                this.markDirty();
            } else {
                c_08779115.m_40143570();
            }
        }

        if (this.f_64955918 % 200 == 0) {
            this.markDirty();
        }
    }

    public static boolean m_99861624(C_53420757 c_53420757, C_08779115 c_08779115) {
        return c_53420757 != null && c_08779115 != null && c_08779115.m_69684036() != null
            ? c_53420757.isAlive()
                && c_53420757.m_32492631()
                && c_53420757.getDespawnTimer() <= 2400
                && c_53420757.world.getDimension().getType() == c_08779115.m_69684036().getDimension().getType()
            : false;
    }

    public static boolean m_51465624(LivingEntity livingEntity, BlockPos blockPos, int i) {
        return blockPos.squaredDistanceTo(new BlockPos(livingEntity.x, livingEntity.y, livingEntity.z)) < i * i + 24;
    }

    @Nullable
    public C_08779115 m_46413596(ServerPlayerEntity serverPlayerEntity) {
        if (serverPlayerEntity.isSpectator()) {
            return null;
        }

        DimensionType dimensionType = serverPlayerEntity.world.getDimension().getType();
        if (dimensionType == DimensionType.NETHER) {
            return null;
        }

        BlockPos blockPos = new BlockPos(serverPlayerEntity);
        Optional<BlockPos> optional = this.f_01605761
            .m_57890485()
            .m_89886322(c_99937716 -> c_99937716 == C_99937716.MEETING, Objects::nonNull, blockPos, 15, C_94545702.C_69834923.ANY);
        if (!optional.isPresent()) {
            optional = Optional.of(blockPos);
        }

        C_08779115 c_08779115 = this.m_56943122(serverPlayerEntity.getServerWorld(), optional.get());
        boolean bl = false;
        if (!c_08779115.m_61269073()) {
            if (!this.f_61938155.containsKey(c_08779115.m_69427832())) {
                this.f_61938155.put(c_08779115.m_69427832(), c_08779115);
            }

            bl = true;
        } else if (c_08779115.m_47381953() < c_08779115.m_48920030()) {
            bl = true;
        } else {
            serverPlayerEntity.removeStatusEffect(StatusEffects.BAD_OMEN);
            serverPlayerEntity.networkHandler.sendPacket(new EntityEventS2CPacket(serverPlayerEntity, (byte)43));
        }

        if (bl) {
            c_08779115.m_75834386(serverPlayerEntity);
            serverPlayerEntity.networkHandler.sendPacket(new EntityEventS2CPacket(serverPlayerEntity, (byte)43));
            if (!c_08779115.m_28425560()) {
                serverPlayerEntity.incrementStat(Stats.RAID_TRIGGER);
                CriterionTriggers.f_23867425.run(serverPlayerEntity);
            }
        }

        this.markDirty();
        return c_08779115;
    }

    private C_08779115 m_56943122(ServerWorld serverWorld, BlockPos blockPos) {
        C_08779115 c_08779115 = serverWorld.m_94621343(blockPos);
        return c_08779115 != null ? c_08779115 : new C_08779115(this.m_36907849(), serverWorld, blockPos);
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        this.f_43110567 = nbtCompound.getInt("NextAvailableID");
        this.f_64955918 = nbtCompound.getInt("Tick");
        NbtList nbtList = nbtCompound.getList("Raids", 10);

        for (int i = 0; i < nbtList.size(); i++) {
            NbtCompound nbtCompound2 = nbtList.getCompound(i);
            C_08779115 c_08779115 = new C_08779115(this.f_01605761, nbtCompound2);
            this.f_61938155.put(c_08779115.m_69427832(), c_08779115);
        }
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        nbtCompound.putInt("NextAvailableID", this.f_43110567);
        nbtCompound.putInt("Tick", this.f_64955918);
        NbtList nbtList = new NbtList();

        for (C_08779115 c_08779115 : this.f_61938155.values()) {
            NbtCompound nbtCompound2 = new NbtCompound();
            c_08779115.m_56843926(nbtCompound2);
            nbtList.add(nbtCompound2);
        }

        nbtCompound.put("Raids", nbtList);
        return nbtCompound;
    }

    public static String m_77643061(Dimension dimension) {
        return "raids" + dimension.getType().getKey();
    }

    private int m_36907849() {
        return ++this.f_43110567;
    }

    @Nullable
    public C_08779115 m_89018361(BlockPos blockPos) {
        C_08779115 c_08779115 = null;
        double d = 2.147483647E9;

        for (C_08779115 c_087791152 : this.f_61938155.values()) {
            double e = c_087791152.m_31539408().squaredDistanceTo(blockPos);
            if (c_087791152.m_91540410() && e < d) {
                c_08779115 = c_087791152;
                d = e;
            }
        }

        return c_08779115;
    }
}

