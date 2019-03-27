package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.Random;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.entity.FireworksEntity;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.item.DyeColor;
import net.minecraft.item.FireworksItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class C_6848236 extends C_2956943<VillagerEntity> {
    @Nullable
    private C_1227692 f_1101569;

    public C_6848236(int i, int j) {
        super(i, j);
    }

    protected boolean m_0488171(ServerWorld serverWorld, VillagerEntity villagerEntity) {
        this.f_1101569 = serverWorld.m_9692470(new BlockPos(villagerEntity));
        return this.f_1101569 != null && this.f_1101569.m_4752282() && serverWorld.hasSkyAccess(new BlockPos(villagerEntity));
    }

    protected boolean m_8716717(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        return this.f_1101569 != null && !this.f_1101569.m_6489940();
    }

    @Override
    protected Set<Pair<C_9625670<?>, C_6869777>> m_7086530() {
        return ImmutableSet.of();
    }

    protected void m_9888843(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        this.f_1101569 = null;
        villagerEntity.m_2916169().m_6065326(serverWorld.getTimeOfDay(), serverWorld.getTime());
    }

    protected void m_0616353(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        Random random = villagerEntity.getRandom();
        if (random.nextInt(100) == 0) {
            villagerEntity.m_0497126();
        }

        if (random.nextInt(200) == 0 && serverWorld.hasSkyAccess(new BlockPos(villagerEntity))) {
            DyeColor dyeColor = DyeColor.values()[random.nextInt(DyeColor.values().length)];
            int i = random.nextInt(3);
            ItemStack itemStack = this.m_6377982(dyeColor, i);
            FireworksEntity fireworksEntity = new FireworksEntity(
                villagerEntity.world, villagerEntity.x, villagerEntity.y + villagerEntity.getEyeHeight(), villagerEntity.z, itemStack
            );
            villagerEntity.world.addEntity(fireworksEntity);
        }
    }

    private ItemStack m_6377982(DyeColor dyeColor, int i) {
        ItemStack itemStack = new ItemStack(Items.FIREWORKS, 1);
        ItemStack itemStack2 = new ItemStack(Items.FIREWORKS_CHARGE);
        NbtCompound nbtCompound = itemStack2.getOrCreateNbt("Explosion");
        List<Integer> list = Lists.newArrayList();
        list.add(dyeColor.getFireworkColor());
        nbtCompound.putIntArray("Colors", list);
        nbtCompound.putByte("Type", (byte)FireworksItem.Shape.BURST.getId());
        NbtCompound nbtCompound2 = itemStack.getOrCreateNbt("Fireworks");
        NbtList nbtList = new NbtList();
        NbtCompound nbtCompound3 = itemStack2.getNbt("Explosion");
        if (nbtCompound3 != null) {
            nbtList.add(nbtCompound3);
        }

        nbtCompound2.putByte("Flight", (byte)i);
        if (!nbtList.isEmpty()) {
            nbtCompound2.put("Explosions", nbtList);
        }

        return itemStack;
    }
}

