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

public class C_78584063 extends C_87953623<VillagerEntity> {
    @Nullable
    private C_08779115 f_55549492;

    public C_78584063(int i, int j) {
        super(i, j);
    }

    protected boolean m_52964145(ServerWorld serverWorld, VillagerEntity villagerEntity) {
        this.f_55549492 = serverWorld.m_94621343(new BlockPos(villagerEntity));
        return this.f_55549492 != null && this.f_55549492.m_96431520() && serverWorld.hasSkyAccess(new BlockPos(villagerEntity));
    }

    protected boolean m_66215467(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        return this.f_55549492 != null && !this.f_55549492.m_30854598();
    }

    @Override
    protected Set<Pair<C_72847347<?>, C_10635490>> m_29932944() {
        return ImmutableSet.of();
    }

    protected void m_48519130(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        this.f_55549492 = null;
        villagerEntity.m_14073201().m_06915433(serverWorld.getTimeOfDay(), serverWorld.getTime());
    }

    protected void m_27064193(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        Random random = villagerEntity.getRandom();
        if (random.nextInt(100) == 0) {
            villagerEntity.m_46391084();
        }

        if (random.nextInt(200) == 0 && serverWorld.hasSkyAccess(new BlockPos(villagerEntity))) {
            DyeColor dyeColor = DyeColor.values()[random.nextInt(DyeColor.values().length)];
            int i = random.nextInt(3);
            ItemStack itemStack = this.m_94010530(dyeColor, i);
            FireworksEntity fireworksEntity = new FireworksEntity(
                villagerEntity.world, villagerEntity.x, villagerEntity.y + villagerEntity.getEyeHeight(), villagerEntity.z, itemStack
            );
            villagerEntity.world.addEntity(fireworksEntity);
        }
    }

    private ItemStack m_94010530(DyeColor dyeColor, int i) {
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

