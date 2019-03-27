package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Maps;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.resource.Identifier;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.loot.BuiltInLootTables;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameters;
import net.minecraft.world.gen.loot.LootTable;

public class C_7163110 extends C_2956943<VillagerEntity> {
    private static final Map<C_2686800, Identifier> f_7756278 = Utils.make(Maps.newHashMap(), hashMap -> {
        hashMap.put(C_2686800.f_3374738, BuiltInLootTables.f_1549985);
        hashMap.put(C_2686800.f_2516148, BuiltInLootTables.f_5852946);
        hashMap.put(C_2686800.f_7645670, BuiltInLootTables.f_8950195);
        hashMap.put(C_2686800.f_0822461, BuiltInLootTables.f_5256755);
        hashMap.put(C_2686800.f_8752463, BuiltInLootTables.f_1174703);
        hashMap.put(C_2686800.f_3287792, BuiltInLootTables.f_7990806);
        hashMap.put(C_2686800.f_2651034, BuiltInLootTables.f_6138577);
        hashMap.put(C_2686800.f_3085493, BuiltInLootTables.f_1058636);
        hashMap.put(C_2686800.f_6714482, BuiltInLootTables.f_0706131);
        hashMap.put(C_2686800.f_8216118, BuiltInLootTables.f_3552994);
        hashMap.put(C_2686800.f_3453380, BuiltInLootTables.f_8906307);
        hashMap.put(C_2686800.f_8775902, BuiltInLootTables.f_0440255);
        hashMap.put(C_2686800.f_5008122, BuiltInLootTables.f_0060099);
    });
    private int f_1069503 = 600;
    private boolean f_0452287 = false;
    private long f_3974773;

    public C_7163110(int i) {
        super(i);
    }

    @Override
    protected Set<Pair<C_9625670<?>, C_6869777>> m_7086530() {
        return ImmutableSet.of(
            Pair.of(C_9625670.f_4659237, C_6869777.f_5419773),
            Pair.of(C_9625670.f_9913996, C_6869777.f_5419773),
            Pair.of(C_9625670.f_6235287, C_6869777.f_5419773),
            Pair.of(C_9625670.f_1632940, C_6869777.f_0436064)
        );
    }

    protected boolean m_0488171(ServerWorld serverWorld, VillagerEntity villagerEntity) {
        if (!this.m_3438312(villagerEntity)) {
            return false;
        } else if (this.f_1069503 > 0) {
            this.f_1069503--;
            return false;
        } else {
            return true;
        }
    }

    protected void m_2832564(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        this.f_0452287 = false;
        this.f_3974773 = l;
        PlayerEntity playerEntity = this.m_1746701(villagerEntity).get();
        villagerEntity.m_2916169().m_4814735(C_9625670.f_6235287, playerEntity);
        C_3607982.m_2485472(villagerEntity, playerEntity);
    }

    protected boolean m_8716717(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        return this.m_3438312(villagerEntity) && !this.f_0452287;
    }

    protected void m_0616353(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        PlayerEntity playerEntity = this.m_1746701(villagerEntity).get();
        C_3607982.m_2485472(villagerEntity, playerEntity);
        if (this.m_9201589(villagerEntity, playerEntity)) {
            if (l - this.f_3974773 > 20L) {
                this.m_7178128(villagerEntity, playerEntity);
                this.f_0452287 = true;
            }
        } else {
            C_3607982.m_1991712(villagerEntity, playerEntity, 5);
        }
    }

    protected void m_9888843(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        this.f_1069503 = m_3667117(serverWorld);
        villagerEntity.m_2916169().m_7753808(C_9625670.f_6235287);
        villagerEntity.m_2916169().m_7753808(C_9625670.f_4659237);
        villagerEntity.m_2916169().m_7753808(C_9625670.f_9913996);
    }

    private void m_7178128(VillagerEntity villagerEntity, LivingEntity livingEntity) {
        for (ItemStack itemStack : this.m_8139732(villagerEntity)) {
            C_3607982.m_0335628(villagerEntity, itemStack, livingEntity);
        }
    }

    private List<ItemStack> m_8139732(VillagerEntity villagerEntity) {
        if (villagerEntity.isBaby()) {
            return ImmutableList.of(new ItemStack(Items.POPPY));
        } else {
            C_2686800 c_2686800 = villagerEntity.m_4252004().m_9965113();
            if (f_7756278.containsKey(c_2686800)) {
                LootTable lootTable = villagerEntity.world.getServer().getLootTables().get(f_7756278.get(c_2686800));
                LootContext.Builder builder = new LootContext.Builder((ServerWorld)villagerEntity.world)
                    .setParameter(LootContextParameters.POSITION, new BlockPos(villagerEntity))
                    .setParameter(LootContextParameters.THIS_ENTITY, villagerEntity)
                    .setRandom(villagerEntity.getRandom());
                return lootTable.m_1949459(builder.build(C_8477337.f_5333490));
            } else {
                return ImmutableList.of(new ItemStack(Items.WHEAT_SEEDS));
            }
        }
    }

    private boolean m_3438312(VillagerEntity villagerEntity) {
        return this.m_1746701(villagerEntity).isPresent();
    }

    private Optional<PlayerEntity> m_1746701(VillagerEntity villagerEntity) {
        return villagerEntity.m_2916169().m_5688486(C_9625670.f_1632940).filter(this::m_9660607);
    }

    private boolean m_9660607(PlayerEntity playerEntity) {
        return playerEntity.hasStatusEffect(StatusEffects.f_2952921);
    }

    private boolean m_9201589(VillagerEntity villagerEntity, PlayerEntity playerEntity) {
        BlockPos blockPos = new BlockPos(playerEntity);
        BlockPos blockPos2 = new BlockPos(villagerEntity);
        return blockPos2.m_1062224(blockPos, 5.0);
    }

    private static int m_3667117(ServerWorld serverWorld) {
        return 600 + serverWorld.random.nextInt(6001);
    }
}

