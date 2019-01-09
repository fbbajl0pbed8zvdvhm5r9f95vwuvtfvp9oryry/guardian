package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.packet.s2c.play.EntityEventS2CPacket;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;
import net.minecraft.world.dimension.Dimension;
import net.minecraft.world.saveddata.SavedData;
import net.minecraft.world.village.Village;

public class C_9200083 extends SavedData {
    private final Map<Integer, C_1227692> f_7932687 = Maps.newHashMap();
    private final Map<PlayerEntity, Integer> f_9504888 = Maps.newHashMap();
    private World f_0533156;
    private int f_6859866;
    private int f_6787571;

    public C_9200083(String string) {
        super(string);
        this.f_6859866 = 1;
    }

    public C_9200083(World world) {
        super(m_2403263(world.dimension));
        this.f_0533156 = world;
        this.f_6859866 = 1;
        this.markDirty();
    }

    public C_1227692 m_1657673(int i) {
        return this.f_7932687.get(i);
    }

    public void m_5077646(World world) {
        this.f_0533156 = world;

        for (C_1227692 c_1227692 : this.f_7932687.values()) {
            c_1227692.m_5614406(world);
        }
    }

    public void m_2469882() {
        this.f_6787571++;
        Iterator<Entry<Integer, C_1227692>> iterator = this.f_7932687.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry<Integer, C_1227692> entry = iterator.next();
            if (entry.getValue().m_4126644() != null && !entry.getValue().m_2020950()) {
                entry.getValue().m_0322849();
            } else {
                Village village = entry.getValue().m_4126644();
                if (village != null) {
                    entry.getValue().m_9156027(null);
                }

                iterator.remove();
                this.markDirty();
            }
        }

        if (this.f_6787571 % 200 == 0) {
            this.markDirty();
        }
    }

    public void m_5273526(Village village) {
        Iterator<Entry<PlayerEntity, Integer>> iterator = this.f_9504888.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry<PlayerEntity, Integer> entry = iterator.next();
            PlayerEntity playerEntity = entry.getKey();
            int i = entry.getValue();
            if (!this.m_2726405() && m_8367946(village, playerEntity)) {
                this.m_7813885(village, playerEntity);
            }

            if (this.f_6787571 > i + 120000) {
                iterator.remove();
                this.markDirty();
            }
        }
    }

    public static boolean m_9047128(C_3095931 c_3095931, C_1227692 c_1227692) {
        return c_3095931 != null && c_1227692 != null && c_1227692.m_4278414() != null
            ? c_3095931.isAlive()
                && c_3095931.getDespawnTimer() <= 2400
                && c_3095931.world.getDimension().getType() == c_1227692.m_4278414().getDimension().getType()
            : false;
    }

    private boolean m_2726405() {
        return this.f_0533156 != null && this.f_0533156.getDifficulty() == Difficulty.PEACEFUL;
    }

    public static boolean m_8367946(Village village, LivingEntity livingEntity) {
        return village.m_8453347(new BlockPos(livingEntity.x, livingEntity.y, livingEntity.z), 24);
    }

    public void m_1484245(PlayerEntity playerEntity) {
        this.f_9504888.put(playerEntity, this.f_6787571);
    }

    public void m_1585202(PlayerEntity playerEntity) {
        this.f_9504888.remove(playerEntity);
    }

    @Nullable
    public C_1227692 m_7813885(Village village, PlayerEntity playerEntity) {
        C_1227692 c_1227692 = this.m_5201620(playerEntity.world, village);
        if (!c_1227692.m_1706018() && this.m_0603025(village, playerEntity)) {
            if (!this.f_7932687.containsKey(c_1227692.m_5212719())) {
                this.f_7932687.put(c_1227692.m_5212719(), c_1227692);
            }

            c_1227692.m_7120020(playerEntity);
            ((ServerPlayerEntity)playerEntity).networkHandler.sendPacket(new EntityEventS2CPacket(playerEntity, (byte)43));
        } else if (c_1227692.m_7092487() < c_1227692.m_6393467()) {
            c_1227692.m_7120020(playerEntity);
            ((ServerPlayerEntity)playerEntity).networkHandler.sendPacket(new EntityEventS2CPacket(playerEntity, (byte)43));
        }

        this.m_1585202(playerEntity);
        this.markDirty();
        return c_1227692;
    }

    private boolean m_0603025(Village village, PlayerEntity playerEntity) {
        return !playerEntity.isSpectator() && !village.isEmpty();
    }

    @Nullable
    public C_1227692 m_5201620(World world, Village village) {
        C_1227692 c_1227692 = this.m_1657673(village.m_5479780());
        return c_1227692 != null ? c_1227692 : new C_1227692(this.m_3679163(), world, village);
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        this.f_6859866 = nbtCompound.getInt("NextAvailableID");
        this.f_6787571 = nbtCompound.getInt("Tick");
        NbtList nbtList = nbtCompound.getList("Raids", 10);

        for (int i = 0; i < nbtList.size(); i++) {
            NbtCompound nbtCompound2 = nbtList.getCompound(i);
            C_1227692 c_1227692 = new C_1227692();
            c_1227692.m_5581595(nbtCompound2);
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
}

