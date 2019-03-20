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

public class C_38181437 extends C_87953623<VillagerEntity> {
    @Nullable
    private ItemStack f_85166017;
    private final List<ItemStack> f_05855276 = Lists.newArrayList();
    private int f_46873793;
    private int f_64616312;
    private int f_75625170;

    public C_38181437(int i, int j) {
        super(i, j);
    }

    public boolean m_39655826(ServerWorld serverWorld, VillagerEntity villagerEntity) {
        C_51222497<?> c_51222497 = villagerEntity.m_14073201();
        if (!c_51222497.m_55745361(C_72847347.INTERACTION_TARGET).isPresent()) {
            return false;
        }

        LivingEntity livingEntity = c_51222497.m_55745361(C_72847347.INTERACTION_TARGET).get();
        return livingEntity.getType() == EntityType.PLAYER
            && villagerEntity.isAlive()
            && livingEntity.isAlive()
            && !villagerEntity.isBaby()
            && villagerEntity.squaredDistanceTo(livingEntity) <= 17.0;
    }

    public boolean m_64150505(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        return this.m_39655826(serverWorld, villagerEntity)
            && this.f_75625170 > 0
            && villagerEntity.m_14073201().m_55745361(C_72847347.INTERACTION_TARGET).isPresent();
    }

    public void m_86266090(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        super.m_71030287(serverWorld, villagerEntity, l);
        this.m_84606740(villagerEntity);
        this.f_46873793 = 0;
        this.f_64616312 = 0;
        this.f_75625170 = 40;
    }

    public void m_18343957(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        LivingEntity livingEntity = this.m_84606740(villagerEntity);
        this.m_63284592(livingEntity, villagerEntity);
        if (!this.f_05855276.isEmpty()) {
            this.m_16645264(villagerEntity);
        } else {
            villagerEntity.setEquipment(EquipmentSlot.MAIN_HAND, ItemStack.EMPTY);
            this.f_75625170 = Math.min(this.f_75625170, 40);
        }

        this.f_75625170--;
    }

    public void m_12946392(ServerWorld serverWorld, VillagerEntity villagerEntity, long l) {
        super.m_01223961(serverWorld, villagerEntity, l);
        villagerEntity.m_14073201().m_23697047(C_72847347.INTERACTION_TARGET);
        villagerEntity.setEquipment(EquipmentSlot.MAIN_HAND, ItemStack.EMPTY);
        this.f_85166017 = null;
    }

    @Override
    public Set<Pair<C_72847347<?>, C_10635490>> m_29932944() {
        return ImmutableSet.of(Pair.of(C_72847347.INTERACTION_TARGET, C_10635490.VALUE_PRESENT));
    }

    private void m_63284592(LivingEntity livingEntity, VillagerEntity villagerEntity) {
        boolean bl = false;
        ItemStack itemStack = livingEntity.getItemInMainHand();
        if (this.f_85166017 == null || !ItemStack.matchesItem(this.f_85166017, itemStack)) {
            this.f_85166017 = itemStack;
            bl = true;
            this.f_05855276.clear();
        }

        if (bl && !this.f_85166017.isEmpty()) {
            this.m_31914081(villagerEntity);
            if (!this.f_05855276.isEmpty()) {
                this.f_75625170 = 900;
                this.m_51285421(villagerEntity);
            }
        }
    }

    private void m_51285421(VillagerEntity villagerEntity) {
        villagerEntity.setEquipment(EquipmentSlot.MAIN_HAND, this.f_05855276.get(0));
    }

    private void m_31914081(VillagerEntity villagerEntity) {
        for (TradeOffer tradeOffer : villagerEntity.getOffers()) {
            if (!tradeOffer.isDisabled() && this.m_91161647(tradeOffer)) {
                this.f_05855276.add(tradeOffer.getResult());
            }
        }
    }

    private boolean m_91161647(TradeOffer tradeOffer) {
        return ItemStack.matchesItem(this.f_85166017, tradeOffer.m_41068099()) || ItemStack.matchesItem(this.f_85166017, tradeOffer.getSecondaryPayment());
    }

    private LivingEntity m_84606740(VillagerEntity villagerEntity) {
        C_51222497<?> c_51222497 = villagerEntity.m_14073201();
        LivingEntity livingEntity = c_51222497.m_55745361(C_72847347.INTERACTION_TARGET).get();
        c_51222497.m_67864849(C_72847347.LOOK_TARGET, new C_12775526(livingEntity));
        return livingEntity;
    }

    private void m_16645264(VillagerEntity villagerEntity) {
        if (this.f_05855276.size() >= 2 && ++this.f_46873793 >= 40) {
            this.f_64616312++;
            this.f_46873793 = 0;
            if (this.f_64616312 > this.f_05855276.size() - 1) {
                this.f_64616312 = 0;
            }

            villagerEntity.setEquipment(EquipmentSlot.MAIN_HAND, this.f_05855276.get(this.f_64616312));
        }
    }
}

