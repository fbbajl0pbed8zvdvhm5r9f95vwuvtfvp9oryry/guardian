package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;

public class C_2721768 extends C_2956943<VillagerEntity> {
    private Set<Item> f_7196261 = ImmutableSet.of();

    public C_2721768() {
        super(ImmutableMap.of(C_9625670.f_6235287, C_6869777.f_0436064, C_9625670.f_7030087, C_6869777.f_0436064));
    }

    protected boolean m_0488171(ServerWorld serverWorld, VillagerEntity villagerEntity) {
        return C_3607982.m_6428554(villagerEntity.m_2916169(), C_9625670.f_6235287, EntityType.VILLAGER);
    }

    protected boolean m_8716717(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        return this.m_0488171(serverWorld, villagerEntity);
    }

    protected void m_2832564(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        VillagerEntity villagerEntity2 = (VillagerEntity)villagerEntity.m_2916169().m_4635818(C_9625670.f_6235287).get();
        C_3607982.m_9446254(villagerEntity, villagerEntity2);
        this.f_7196261 = m_7363431(villagerEntity, villagerEntity2);
    }

    protected void m_0616353(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        VillagerEntity villagerEntity2 = (VillagerEntity)villagerEntity.m_2916169().m_4635818(C_9625670.f_6235287).get();
        if (!(villagerEntity.squaredDistanceTo(villagerEntity2) > 5.0)) {
            C_3607982.m_9446254(villagerEntity, villagerEntity2);
            villagerEntity.m_4258222(villagerEntity2, l);
            if (villagerEntity.wantsMoreFood() && (villagerEntity.m_4252004().m_9965113() == C_2686800.f_8752463 || villagerEntity2.hasRoomForHarvest())) {
                m_5797689(villagerEntity, VillagerEntity.f_7184195.keySet(), villagerEntity2);
            }

            if (!this.f_7196261.isEmpty() && villagerEntity.m_7778622().m_9715716(this.f_7196261)) {
                m_5797689(villagerEntity, this.f_7196261, villagerEntity2);
            }
        }
    }

    protected void m_9888843(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        villagerEntity.m_2916169().m_7753808(C_9625670.f_6235287);
    }

    private static Set<Item> m_7363431(VillagerEntity villagerEntity, VillagerEntity villagerEntity2) {
        ImmutableSet<Item> immutableSet = villagerEntity2.m_4252004().m_9965113().m_8968595();
        ImmutableSet<Item> immutableSet2 = villagerEntity.m_4252004().m_9965113().m_8968595();
        return immutableSet.stream().filter(item -> !immutableSet2.contains(item)).collect(Collectors.toSet());
    }

    private static void m_5797689(VillagerEntity villagerEntity, Set<Item> set, LivingEntity livingEntity) {
        SimpleInventory simpleInventory = villagerEntity.m_7778622();
        ItemStack itemStack = ItemStack.EMPTY;
        int i = 0;

        while (i < simpleInventory.getSize()) {
            ItemStack itemStack2;
            Item item;
            int j;
            label28: {
                itemStack2 = simpleInventory.getItem(i);
                if (!itemStack2.isEmpty()) {
                    item = itemStack2.getItem();
                    if (set.contains(item)) {
                        if (itemStack2.getSize() > itemStack2.getMaxSize() / 2) {
                            j = itemStack2.getSize() / 2;
                            break label28;
                        }

                        if (itemStack2.getSize() > 24) {
                            j = itemStack2.getSize() - 24;
                            break label28;
                        }
                    }
                }

                i++;
                continue;
            }

            itemStack2.decrease(j);
            itemStack = new ItemStack(item, j);
            break;
        }

        if (!itemStack.isEmpty()) {
            C_3607982.m_0335628(villagerEntity, itemStack, livingEntity);
        }
    }
}

