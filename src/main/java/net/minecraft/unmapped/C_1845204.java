package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.village.trade.TradeOffer;

public class C_1845204 extends C_2956943<VillagerEntity> {
    @Nullable
    private ItemStack f_0285604;
    private final List<ItemStack> f_1741024 = Lists.newArrayList();
    private int f_3995528;
    private int f_1979705;
    private int f_4947289;

    public C_1845204(int i, int j) {
        super(i, j);
    }

    public boolean m_0488171(ServerWorld serverWorld, VillagerEntity villagerEntity) {
        C_9009409<?> c_9009409 = villagerEntity.m_2916169();
        if (!c_9009409.m_4635818(C_9625670.f_6235287).isPresent()) {
            return false;
        }

        LivingEntity livingEntity = c_9009409.m_4635818(C_9625670.f_6235287).get();
        return livingEntity.getType() == EntityType.PLAYER
            && villagerEntity.isAlive()
            && livingEntity.isAlive()
            && !villagerEntity.isBaby()
            && villagerEntity.squaredDistanceTo(livingEntity) <= 17.0;
    }

    public boolean m_8716717(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        return this.m_0488171(serverWorld, villagerEntity) && this.f_4947289 > 0 && villagerEntity.m_2916169().m_4635818(C_9625670.f_6235287).isPresent();
    }

    public void m_2832564(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        super.m_2832564(serverWorld, villagerEntity, l);
        this.m_3132554(villagerEntity);
        this.f_3995528 = 0;
        this.f_1979705 = 0;
        this.f_4947289 = 40;
    }

    public void m_0616353(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        LivingEntity livingEntity = this.m_3132554(villagerEntity);
        this.m_3219848(livingEntity, villagerEntity);
        if (!this.f_1741024.isEmpty()) {
            this.m_9585492(villagerEntity);
        } else {
            villagerEntity.setEquipment(EquipmentSlot.MAIN_HAND, ItemStack.EMPTY);
            this.f_4947289 = Math.min(this.f_4947289, 40);
        }

        this.f_4947289--;
    }

    public void m_9888843(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        super.m_9888843(serverWorld, villagerEntity, l);
        villagerEntity.m_2916169().m_7753808(C_9625670.f_6235287);
        villagerEntity.setEquipment(EquipmentSlot.MAIN_HAND, ItemStack.EMPTY);
        this.f_0285604 = null;
    }

    @Override
    public Set<Pair<C_9625670<?>, C_6869777>> m_7086530() {
        return ImmutableSet.of(Pair.of(C_9625670.f_6235287, C_6869777.f_0436064));
    }

    private void m_3219848(LivingEntity livingEntity, VillagerEntity villagerEntity) {
        boolean bl = false;
        ItemStack itemStack = livingEntity.getItemInMainHand();
        if (this.f_0285604 == null || !ItemStack.matchesItem(this.f_0285604, itemStack)) {
            this.f_0285604 = itemStack;
            bl = true;
            this.f_1741024.clear();
        }

        if (bl && !this.f_0285604.isEmpty()) {
            this.m_7139175(villagerEntity);
            if (!this.f_1741024.isEmpty()) {
                this.f_4947289 = 900;
                this.m_0538136(villagerEntity);
            }
        }
    }

    private void m_0538136(VillagerEntity villagerEntity) {
        villagerEntity.setEquipment(EquipmentSlot.MAIN_HAND, this.f_1741024.get(0));
    }

    private void m_7139175(VillagerEntity villagerEntity) {
        for (TradeOffer tradeOffer : villagerEntity.getOffers()) {
            if (!tradeOffer.isDisabled() && this.m_9085643(tradeOffer)) {
                this.f_1741024.add(tradeOffer.getResult());
            }
        }
    }

    private boolean m_9085643(TradeOffer tradeOffer) {
        return ItemStack.matchesItem(this.f_0285604, tradeOffer.m_3311100()) || ItemStack.matchesItem(this.f_0285604, tradeOffer.getSecondaryPayment());
    }

    private LivingEntity m_3132554(VillagerEntity villagerEntity) {
        C_9009409<?> c_9009409 = villagerEntity.m_2916169();
        LivingEntity livingEntity = c_9009409.m_4635818(C_9625670.f_6235287).get();
        c_9009409.m_4814735(C_9625670.f_9913996, new C_1567809(livingEntity));
        return livingEntity;
    }

    private void m_9585492(VillagerEntity villagerEntity) {
        if (this.f_1741024.size() >= 2 && ++this.f_3995528 >= 40) {
            this.f_1979705++;
            this.f_3995528 = 0;
            if (this.f_1979705 > this.f_1741024.size() - 1) {
                this.f_1979705 = 0;
            }

            villagerEntity.setEquipment(EquipmentSlot.MAIN_HAND, this.f_1741024.get(this.f_1979705));
        }
    }
}

