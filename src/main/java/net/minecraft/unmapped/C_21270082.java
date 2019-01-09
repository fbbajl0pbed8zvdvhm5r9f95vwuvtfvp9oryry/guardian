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

public class C_21270082 extends SavedData {
    private final Map<Integer, C_08779115> f_61938155 = Maps.newHashMap();
    private final Map<PlayerEntity, Integer> f_03811260 = Maps.newHashMap();
    private World f_01605761;
    private int f_43110567;
    private int f_64955918;

    public C_21270082(String string) {
        super(string);
        this.f_43110567 = 1;
    }

    public C_21270082(World world) {
        super(m_77643061(world.dimension));
        this.f_01605761 = world;
        this.f_43110567 = 1;
        this.markDirty();
    }

    public C_08779115 m_32574934(int i) {
        return this.f_61938155.get(i);
    }

    public void m_38999557(World world) {
        this.f_01605761 = world;

        for (C_08779115 c_08779115 : this.f_61938155.values()) {
            c_08779115.m_10986520(world);
        }
    }

    public void m_65194911() {
        this.f_64955918++;
        Iterator<Entry<Integer, C_08779115>> iterator = this.f_61938155.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry<Integer, C_08779115> entry = iterator.next();
            if (entry.getValue().m_09141564() != null && !entry.getValue().m_08783665()) {
                entry.getValue().m_40143570();
            } else {
                Village village = entry.getValue().m_09141564();
                if (village != null) {
                    entry.getValue().m_70801010(null);
                }

                iterator.remove();
                this.markDirty();
            }
        }

        if (this.f_64955918 % 200 == 0) {
            this.markDirty();
        }
    }

    public void m_21528932(Village village) {
        Iterator<Entry<PlayerEntity, Integer>> iterator = this.f_03811260.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry<PlayerEntity, Integer> entry = iterator.next();
            PlayerEntity playerEntity = entry.getKey();
            int i = entry.getValue();
            if (!this.m_21159600() && m_51465624(village, playerEntity)) {
                this.m_46413596(village, playerEntity);
            }

            if (this.f_64955918 > i + 120000) {
                iterator.remove();
                this.markDirty();
            }
        }
    }

    public static boolean m_99861624(C_53420757 c_53420757, C_08779115 c_08779115) {
        return c_53420757 != null && c_08779115 != null && c_08779115.m_69684036() != null
            ? c_53420757.isAlive()
                && c_53420757.getDespawnTimer() <= 2400
                && c_53420757.world.getDimension().getType() == c_08779115.m_69684036().getDimension().getType()
            : false;
    }

    private boolean m_21159600() {
        return this.f_01605761 != null && this.f_01605761.getDifficulty() == Difficulty.PEACEFUL;
    }

    public static boolean m_51465624(Village village, LivingEntity livingEntity) {
        return village.m_45915620(new BlockPos(livingEntity.x, livingEntity.y, livingEntity.z), 24);
    }

    public void m_35888662(PlayerEntity playerEntity) {
        this.f_03811260.put(playerEntity, this.f_64955918);
    }

    public void m_95935621(PlayerEntity playerEntity) {
        this.f_03811260.remove(playerEntity);
    }

    @Nullable
    public C_08779115 m_46413596(Village village, PlayerEntity playerEntity) {
        C_08779115 c_08779115 = this.m_56943122(playerEntity.world, village);
        if (!c_08779115.m_61269073() && this.m_12010499(village, playerEntity)) {
            if (!this.f_61938155.containsKey(c_08779115.m_69427832())) {
                this.f_61938155.put(c_08779115.m_69427832(), c_08779115);
            }

            c_08779115.m_75834386(playerEntity);
            ((ServerPlayerEntity)playerEntity).networkHandler.sendPacket(new EntityEventS2CPacket(playerEntity, (byte)43));
        } else if (c_08779115.m_47381953() < c_08779115.m_48920030()) {
            c_08779115.m_75834386(playerEntity);
            ((ServerPlayerEntity)playerEntity).networkHandler.sendPacket(new EntityEventS2CPacket(playerEntity, (byte)43));
        }

        this.m_95935621(playerEntity);
        this.markDirty();
        return c_08779115;
    }

    private boolean m_12010499(Village village, PlayerEntity playerEntity) {
        return !playerEntity.isSpectator() && !village.isEmpty();
    }

    @Nullable
    public C_08779115 m_56943122(World world, Village village) {
        C_08779115 c_08779115 = this.m_32574934(village.m_63762983());
        return c_08779115 != null ? c_08779115 : new C_08779115(this.m_36907849(), world, village);
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        this.f_43110567 = nbtCompound.getInt("NextAvailableID");
        this.f_64955918 = nbtCompound.getInt("Tick");
        NbtList nbtList = nbtCompound.getList("Raids", 10);

        for (int i = 0; i < nbtList.size(); i++) {
            NbtCompound nbtCompound2 = nbtList.getCompound(i);
            C_08779115 c_08779115 = new C_08779115();
            c_08779115.m_06177558(nbtCompound2);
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
}

