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

public class C_2721768 extends C_2956943<VillagerEntity> {
    private Set<Item> f_7196261 = ImmutableSet.of();

    @Override
    protected Set<Pair<C_9625670<?>, C_6869777>> m_7086530() {
        return ImmutableSet.of(Pair.of(C_9625670.f_6235287, C_6869777.f_0436064), Pair.of(C_9625670.f_7030087, C_6869777.f_0436064));
    }

    protected boolean m_0488171(ServerWorld serverWorld, VillagerEntity villagerEntity) {
        return C_3607982.m_6428554(villagerEntity.m_2916169(), C_9625670.f_6235287, EntityType.VILLAGER);
    }

    protected boolean m_8716717(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        return this.m_0488171(serverWorld, villagerEntity);
    }

    protected void m_2832564(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        VillagerEntity villagerEntity2 = (VillagerEntity)villagerEntity.m_2916169().m_5688486(C_9625670.f_6235287).get();
        C_3607982.m_9446254(villagerEntity, villagerEntity2);
        this.f_7196261 = m_7363431(villagerEntity, villagerEntity2);
    }

    protected void m_0616353(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        VillagerEntity villagerEntity2 = (VillagerEntity)villagerEntity.m_2916169().m_5688486(C_9625670.f_6235287).get();
        if (!(villagerEntity.squaredDistanceTo(villagerEntity2) > 5.0)) {
            C_3607982.m_9446254(villagerEntity, villagerEntity2);
            villagerEntity.m_4258222(villagerEntity2, l);
            if (villagerEntity.wantsMoreFood() && villagerEntity2.hasRoomForHarvest()) {
                m_5797689(villagerEntity, VillagerEntity.f_7184195.keySet());
            }

            if (!this.f_7196261.isEmpty() && villagerEntity.m_7778622().m_9715716(this.f_7196261)) {
                m_5797689(villagerEntity, this.f_7196261);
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

    private static void m_5797689(VillagerEntity villagerEntity, Set<Item> set) {
        SimpleInventory simpleInventory = villagerEntity.m_7778622();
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
            itemEntity.m_3016726(
                0.3F * -MathHelper.sin(g * (float) (Math.PI / 180.0)) * MathHelper.cos(h * (float) (Math.PI / 180.0)),
                0.3F * -MathHelper.sin(h * (float) (Math.PI / 180.0)) + 0.1F,
                0.3F * MathHelper.cos(g * (float) (Math.PI / 180.0)) * MathHelper.cos(h * (float) (Math.PI / 180.0))
            );
            itemEntity.setDefaultPickUpDelay();
            villagerEntity.world.addEntity(itemEntity);
        }
    }
}

