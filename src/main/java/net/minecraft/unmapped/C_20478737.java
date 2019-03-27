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

public class C_20478737 extends C_87953623<VillagerEntity> {
    private static final Map<C_12106340, Identifier> f_05186067 = Utils.make(Maps.newHashMap(), hashMap -> {
        hashMap.put(C_12106340.ARMORER, BuiltInLootTables.HERO_OF_THE_VILLAGE_ARMORER_GIFT_GAMEPLAY);
        hashMap.put(C_12106340.BUTCHER, BuiltInLootTables.HERO_OF_THE_VILLAGE_BUTCHER_GIFT_GAMEPLAY);
        hashMap.put(C_12106340.CARTOGRAPHER, BuiltInLootTables.HERO_OF_THE_VILLAGE_CARTOGRAPHER_GIFT_GAMEPLAY);
        hashMap.put(C_12106340.CLERIC, BuiltInLootTables.HERO_OF_THE_VILLAGE_CLERIC_GIFT_GAMEPLAY);
        hashMap.put(C_12106340.FARMER, BuiltInLootTables.HERO_OF_THE_VILLAGE_FARMER_GIFT_GAMEPLAY);
        hashMap.put(C_12106340.FISHERMAN, BuiltInLootTables.HERO_OF_THE_VILLAGE_FISHERMAN_GIFT_GAMEPLAY);
        hashMap.put(C_12106340.FLETCHER, BuiltInLootTables.HERO_OF_THE_VILLAGE_FLETCHER_GIFT_GAMEPLAY);
        hashMap.put(C_12106340.LEATHERWORKER, BuiltInLootTables.HERO_OF_THE_VILLAGE_LEATHERWORKER_GIFT_GAMEPLAY);
        hashMap.put(C_12106340.LIBRARIAN, BuiltInLootTables.HERO_OF_THE_VILLAGE_LIBRARIAN_GIFT_GAMEPLAY);
        hashMap.put(C_12106340.MASON, BuiltInLootTables.HERO_OF_THE_VILLAGE_MASON_GIFT_GAMEPLAY);
        hashMap.put(C_12106340.SHEPHERD, BuiltInLootTables.HERO_OF_THE_VILLAGE_SHEPHERD_GIFT_GAMEPLAY);
        hashMap.put(C_12106340.TOOLSMITH, BuiltInLootTables.HERO_OF_THE_VILLAGE_TOOLSMITH_GIFT_GAMEPLAY);
        hashMap.put(C_12106340.WEAPONSMITH, BuiltInLootTables.HERO_OF_THE_VILLAGE_WEAPONSMITH_GIFT_GAMEPLAY);
    });
    private int f_99296239 = 600;
    private boolean f_65748740 = false;
    private long f_55934219;

    public C_20478737(int i) {
        super(i);
    }

    @Override
    protected Set<Pair<C_72847347<?>, C_10635490>> m_29932944() {
        return ImmutableSet.of(
            Pair.of(C_72847347.WALK_TARGET, C_10635490.REGISTERED),
            Pair.of(C_72847347.LOOK_TARGET, C_10635490.REGISTERED),
            Pair.of(C_72847347.INTERACTION_TARGET, C_10635490.REGISTERED),
            Pair.of(C_72847347.NEAREST_VISIBLE_PLAYER, C_10635490.VALUE_PRESENT)
        );
    }

    protected boolean m_80077266(ServerWorld serverWorld, VillagerEntity villagerEntity) {
        if (!this.m_81171969(villagerEntity)) {
            return false;
        } else if (this.f_99296239 > 0) {
            this.f_99296239--;
            return false;
        } else {
            return true;
        }
    }

    protected void m_38027204(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        this.f_65748740 = false;
        this.f_55934219 = l;
        PlayerEntity playerEntity = this.m_40278601(villagerEntity).get();
        villagerEntity.m_14073201().m_67864849(C_72847347.INTERACTION_TARGET, playerEntity);
        C_79291064.m_66133186(villagerEntity, playerEntity);
    }

    protected boolean m_40339914(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        return this.m_81171969(villagerEntity) && !this.f_65748740;
    }

    protected void m_70077289(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        PlayerEntity playerEntity = this.m_40278601(villagerEntity).get();
        C_79291064.m_66133186(villagerEntity, playerEntity);
        if (this.m_50770085(villagerEntity, playerEntity)) {
            if (l - this.f_55934219 > 20L) {
                this.m_09212890(villagerEntity, playerEntity);
                this.f_65748740 = true;
            }
        } else {
            C_79291064.m_47425565(villagerEntity, playerEntity, 5);
        }
    }

    protected void m_76098730(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        this.f_99296239 = m_62589397(serverWorld);
        villagerEntity.m_14073201().m_23697047(C_72847347.INTERACTION_TARGET);
        villagerEntity.m_14073201().m_23697047(C_72847347.WALK_TARGET);
        villagerEntity.m_14073201().m_23697047(C_72847347.LOOK_TARGET);
    }

    private void m_09212890(VillagerEntity villagerEntity, LivingEntity livingEntity) {
        for (ItemStack itemStack : this.m_58794969(villagerEntity)) {
            C_79291064.m_32878478(villagerEntity, itemStack, livingEntity);
        }
    }

    private List<ItemStack> m_58794969(VillagerEntity villagerEntity) {
        if (villagerEntity.isBaby()) {
            return ImmutableList.of(new ItemStack(Items.POPPY));
        } else {
            C_12106340 c_12106340 = villagerEntity.m_18826860().m_90064816();
            if (f_05186067.containsKey(c_12106340)) {
                LootTable lootTable = villagerEntity.world.getServer().getLootTables().get(f_05186067.get(c_12106340));
                LootContext.Builder builder = new LootContext.Builder((ServerWorld)villagerEntity.world)
                    .setParameter(LootContextParameters.POSITION, new BlockPos(villagerEntity))
                    .setParameter(LootContextParameters.THIS_ENTITY, villagerEntity)
                    .setRandom(villagerEntity.getRandom());
                return lootTable.m_91464349(builder.build(C_70034155.f_33940570));
            } else {
                return ImmutableList.of(new ItemStack(Items.WHEAT_SEEDS));
            }
        }
    }

    private boolean m_81171969(VillagerEntity villagerEntity) {
        return this.m_40278601(villagerEntity).isPresent();
    }

    private Optional<PlayerEntity> m_40278601(VillagerEntity villagerEntity) {
        return villagerEntity.m_14073201().m_55745361(C_72847347.NEAREST_VISIBLE_PLAYER).filter(this::m_04411364);
    }

    private boolean m_04411364(PlayerEntity playerEntity) {
        return playerEntity.hasStatusEffect(StatusEffects.HERO_OF_THE_VILLAGE);
    }

    private boolean m_50770085(VillagerEntity villagerEntity, PlayerEntity playerEntity) {
        BlockPos blockPos = new BlockPos(playerEntity);
        BlockPos blockPos2 = new BlockPos(villagerEntity);
        return blockPos2.m_53847091(blockPos, 5.0);
    }

    private static int m_62589397(ServerWorld serverWorld) {
        return 600 + serverWorld.random.nextInt(6001);
    }
}

