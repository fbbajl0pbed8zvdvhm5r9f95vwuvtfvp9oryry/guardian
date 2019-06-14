package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.packet.s2c.play.EntityEventS2CPacket;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameRules;
import net.minecraft.world.dimension.Dimension;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.saveddata.SavedData;

public class C_9200083 extends SavedData {
    private final Map<Integer, C_1227692> f_7932687 = Maps.newHashMap();
    private final ServerWorld f_0533156;
    private int f_6859866;
    private int f_6787571;

    public C_9200083(ServerWorld serverWorld) {
        super(m_2403263(serverWorld.dimension));
        this.f_0533156 = serverWorld;
        this.f_6859866 = 1;
        this.markDirty();
    }

    public C_1227692 m_1657673(int i) {
        return this.f_7932687.get(i);
    }

    public void m_2469882() {
        this.f_6787571++;
        Iterator<C_1227692> iterator = this.f_7932687.values().iterator();

        while (iterator.hasNext()) {
            C_1227692 c_1227692 = iterator.next();
            if (this.f_0533156.getGameRules().getBoolean(GameRules.DISABLE_RAIDS)) {
                c_1227692.m_4718313();
            }

            if (c_1227692.m_6489940()) {
                iterator.remove();
                this.markDirty();
            } else {
                c_1227692.m_0322849();
            }
        }

        if (this.f_6787571 % 200 == 0) {
            this.markDirty();
        }

        C_2992739.m_0649599(this.f_0533156, this.f_7932687.values());
    }

    public static boolean m_9047128(C_3095931 c_3095931, C_1227692 c_1227692) {
        return c_3095931 != null && c_1227692 != null && c_1227692.m_4278414() != null
            ? c_3095931.isAlive()
                && c_3095931.m_4690971()
                && c_3095931.getDespawnTimer() <= 2400
                && c_3095931.world.getDimension().getType() == c_1227692.m_4278414().getDimension().getType()
            : false;
    }

    @Nullable
    public C_1227692 m_7813885(ServerPlayerEntity serverPlayerEntity) {
        if (serverPlayerEntity.isSpectator()) {
            return null;
        }

        if (this.f_0533156.getGameRules().getBoolean(GameRules.DISABLE_RAIDS)) {
            return null;
        }

        DimensionType dimensionType = serverPlayerEntity.world.getDimension().getType();
        if (dimensionType == DimensionType.NETHER) {
            return null;
        }

        BlockPos blockPos = new BlockPos(serverPlayerEntity);
        List<C_7624804> list = this.f_0533156
            .m_4612032()
            .m_7848075(C_4402181.f_0193851, blockPos, 64, C_6863048.C_8566788.f_9018643)
            .collect(Collectors.toList());
        int i = 0;
        Vec3d vec3d = new Vec3d(0.0, 0.0, 0.0);

        for (C_7624804 c_7624804 : list) {
            BlockPos blockPos2 = c_7624804.m_9336560();
            vec3d = vec3d.add(blockPos2.getX(), blockPos2.getY(), blockPos2.getZ());
            i++;
        }

        BlockPos blockPos3;
        if (i > 0) {
            vec3d = vec3d.scale(1.0 / i);
            blockPos3 = new BlockPos(vec3d);
        } else {
            blockPos3 = blockPos;
        }

        C_1227692 c_1227692 = this.m_5201620(serverPlayerEntity.getServerWorld(), blockPos3);
        boolean bl = false;
        if (!c_1227692.m_1706018()) {
            if (!this.f_7932687.containsKey(c_1227692.m_5212719())) {
                this.f_7932687.put(c_1227692.m_5212719(), c_1227692);
            }

            bl = true;
        } else if (c_1227692.m_7092487() < c_1227692.m_6393467()) {
            bl = true;
        } else {
            serverPlayerEntity.removeStatusEffect(StatusEffects.f_3965771);
            serverPlayerEntity.networkHandler.sendPacket(new EntityEventS2CPacket(serverPlayerEntity, (byte)43));
        }

        if (bl) {
            c_1227692.m_7120020(serverPlayerEntity);
            serverPlayerEntity.networkHandler.sendPacket(new EntityEventS2CPacket(serverPlayerEntity, (byte)43));
            if (!c_1227692.m_0494107()) {
                serverPlayerEntity.incrementStat(Stats.f_4114393);
                CriterionTriggers.f_8927211.run(serverPlayerEntity);
            }
        }

        this.markDirty();
        return c_1227692;
    }

    private C_1227692 m_5201620(ServerWorld serverWorld, BlockPos blockPos) {
        C_1227692 c_1227692 = serverWorld.m_9692470(blockPos);
        return c_1227692 != null ? c_1227692 : new C_1227692(this.m_3679163(), serverWorld, blockPos);
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        this.f_6859866 = nbtCompound.getInt("NextAvailableID");
        this.f_6787571 = nbtCompound.getInt("Tick");
        NbtList nbtList = nbtCompound.getList("Raids", 10);

        for (int i = 0; i < nbtList.size(); i++) {
            NbtCompound nbtCompound2 = nbtList.getCompound(i);
            C_1227692 c_1227692 = new C_1227692(this.f_0533156, nbtCompound2);
            this.f_7932687.put(c_1227692.m_5212719(), c_1227692);
        }
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        nbtCompound.putInt("NextAvailableID", this.f_6859866);
        nbtCompound.putInt("Tick", this.f_6787571);
        NbtList nbtList = new NbtList();

        for (C_1227692 c_1227692 : this.f_7932687.values()) {
            NbtCompound nbtCompound2 = new NbtCompound();
            c_1227692.m_2673280(nbtCompound2);
            nbtList.add(nbtCompound2);
        }

        nbtCompound.put("Raids", nbtList);
        return nbtCompound;
    }

    public static String m_2403263(Dimension dimension) {
        return "raids" + dimension.getType().getKey();
    }

    private int m_3679163() {
        return ++this.f_6859866;
    }

    @Nullable
    public C_1227692 m_9556041(BlockPos blockPos, int i) {
        C_1227692 c_1227692 = null;
        double d = i;

        for (C_1227692 c_12276922 : this.f_7932687.values()) {
            double e = c_12276922.m_7023110().squaredDistanceTo(blockPos);
            if (c_12276922.m_4055726() && e < d) {
                c_1227692 = c_12276922;
                d = e;
            }
        }

        return c_1227692;
    }
}

