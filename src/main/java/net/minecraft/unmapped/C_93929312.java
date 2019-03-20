package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.MathHelper;

public class C_93929312 extends C_87953623<VillagerEntity> {
    private Set<Item> f_50900297 = ImmutableSet.of();

    @Override
    protected Set<Pair<C_72847347<?>, C_10635490>> m_29932944() {
        return ImmutableSet.of(Pair.of(C_72847347.INTERACTION_TARGET, C_10635490.VALUE_PRESENT), Pair.of(C_72847347.VISIBLE_MOBS, C_10635490.VALUE_PRESENT));
    }

    protected boolean m_84533470(ServerWorld serverWorld, VillagerEntity villagerEntity) {
        return C_79291064.m_78010715(villagerEntity.m_14073201(), C_72847347.INTERACTION_TARGET, EntityType.VILLAGER);
    }

    protected boolean m_35584727(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        return this.m_84533470(serverWorld, villagerEntity);
    }

    protected void m_51620832(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        VillagerEntity villagerEntity2 = (VillagerEntity)villagerEntity.m_14073201().m_55745361(C_72847347.INTERACTION_TARGET).get();
        C_79291064.m_44178858(villagerEntity, villagerEntity2);
        this.f_50900297 = m_06994853(villagerEntity, villagerEntity2);
    }

    protected void m_33591590(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        VillagerEntity villagerEntity2 = (VillagerEntity)villagerEntity.m_14073201().m_55745361(C_72847347.INTERACTION_TARGET).get();
        if (!(villagerEntity.squaredDistanceTo(villagerEntity2) > 5.0)) {
            C_79291064.m_44178858(villagerEntity, villagerEntity2);
            villagerEntity.m_67795120(villagerEntity2, l);
            if (villagerEntity.wantsMoreFood() && villagerEntity2.hasRoomForHarvest()) {
                m_92974828(villagerEntity, VillagerEntity.f_58917746.keySet());
            }

            if (!this.f_50900297.isEmpty() && villagerEntity.m_64947042().m_87163524(this.f_50900297)) {
                m_92974828(villagerEntity, this.f_50900297);
            }
        }
    }

    protected void m_33942791(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        villagerEntity.m_14073201().m_23697047(C_72847347.INTERACTION_TARGET);
    }

    private static Set<Item> m_06994853(VillagerEntity villagerEntity, VillagerEntity villagerEntity2) {
        ImmutableSet<Item> immutableSet = villagerEntity2.m_18826860().m_90064816().m_74806685();
        ImmutableSet<Item> immutableSet2 = villagerEntity.m_18826860().m_90064816().m_74806685();
        return immutableSet.stream().filter(item -> !immutableSet2.contains(item)).collect(Collectors.toSet());
    }

    private static void m_92974828(VillagerEntity villagerEntity, Set<Item> set) {
        SimpleInventory simpleInventory = villagerEntity.m_64947042();
        ItemStack itemStack = ItemStack.EMPTY;

        for (int i = 0; i < simpleInventory.getSize(); i++) {
            ItemStack itemStack2 = simpleInventory.getItem(i);
            if (!itemStack2.isEmpty()) {
                Item item = itemStack2.getItem();
                if (set.contains(item)) {
                    int j = itemStack2.getSize() / 2;
                    itemStack2.decrease(j);
                    itemStack = new ItemStack(item, j);
                    break;
                }
            }
        }

        if (!itemStack.isEmpty()) {
            double d = villagerEntity.y - 0.3F + villagerEntity.getEyeHeight();
            ItemEntity itemEntity = new ItemEntity(villagerEntity.world, villagerEntity.x, d, villagerEntity.z, itemStack);
            float f = 0.3F;
            float g = villagerEntity.headYaw;
            float h = villagerEntity.pitch;
            itemEntity.m_32166403(
                0.3F * -MathHelper.sin(g * (float) (Math.PI / 180.0)) * MathHelper.cos(h * (float) (Math.PI / 180.0)),
                0.3F * -MathHelper.sin(h * (float) (Math.PI / 180.0)) + 0.1F,
                0.3F * MathHelper.cos(g * (float) (Math.PI / 180.0)) * MathHelper.cos(h * (float) (Math.PI / 180.0))
            );
            itemEntity.setDefaultPickUpDelay();
            villagerEntity.world.addEntity(itemEntity);
        }
    }
}

