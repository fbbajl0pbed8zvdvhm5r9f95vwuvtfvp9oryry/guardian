package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.Set;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.village.trade.TradeOffer;

public class C_38181437 extends C_87953623<LivingEntity> {
    private ItemStack f_85166017;
    private final ArrayList<ItemStack> f_05855276 = new ArrayList<>();
    private int f_46873793;
    private int f_64616312;
    private int f_75625170;

    public C_38181437(int i, int j) {
        super(i, j);
    }

    @Override
    public boolean m_97526978(ServerWorld serverWorld, LivingEntity livingEntity) {
        C_51222497<?> c_51222497 = livingEntity.m_14073201();
        if (!c_51222497.m_82945195(C_72847347.INTERACTION_TARGET).isPresent()) {
            return false;
        }

        LivingEntity livingEntity2 = c_51222497.m_82945195(C_72847347.INTERACTION_TARGET).get();
        return livingEntity.getType() == EntityType.VILLAGER
            && livingEntity2.getType() == EntityType.PLAYER
            && livingEntity.isAlive()
            && livingEntity2.isAlive()
            && !livingEntity.isBaby()
            && livingEntity.squaredDistanceTo(livingEntity2) <= 17.0;
    }

    @Override
    public boolean m_37240958(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        return this.m_97526978(serverWorld, livingEntity)
            && this.f_75625170 > 0
            && livingEntity.m_14073201().m_82945195(C_72847347.INTERACTION_TARGET).isPresent();
    }

    @Override
    public void m_71030287(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        super.m_71030287(serverWorld, livingEntity, l);
        C_51222497<?> c_51222497 = livingEntity.m_14073201();
        PlayerEntity playerEntity = (PlayerEntity)c_51222497.m_82945195(C_72847347.INTERACTION_TARGET).get();
        if (c_51222497.m_04079643(C_72847347.LOOK_TARGET)) {
            c_51222497.m_67864849(C_72847347.LOOK_TARGET, new C_12775526(playerEntity));
        }

        this.f_46873793 = 0;
        this.f_64616312 = 0;
        this.f_75625170 = 40;
    }

    @Override
    public void m_10071510(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        C_51222497<?> c_51222497 = livingEntity.m_14073201();
        PlayerEntity playerEntity = (PlayerEntity)c_51222497.m_82945195(C_72847347.INTERACTION_TARGET).get();
        VillagerEntity villagerEntity = (VillagerEntity)livingEntity;
        if (c_51222497.m_04079643(C_72847347.LOOK_TARGET)) {
            c_51222497.m_67864849(C_72847347.LOOK_TARGET, new C_12775526(playerEntity));
        }

        this.m_63284592(playerEntity, villagerEntity);
        if (!this.f_05855276.isEmpty()) {
            this.m_16645264(villagerEntity);
        } else {
            villagerEntity.setEquipment(EquipmentSlot.MAIN_HAND, ItemStack.EMPTY);
            this.f_75625170 = Math.min(this.f_75625170, 40);
        }

        this.f_75625170--;
    }

    @Override
    public void m_01223961(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        super.m_01223961(serverWorld, livingEntity, l);
        livingEntity.m_14073201().m_23697047(C_72847347.INTERACTION_TARGET);
        livingEntity.setEquipment(EquipmentSlot.MAIN_HAND, ItemStack.EMPTY);
        this.f_85166017 = null;
    }

    @Override
    public Set<Pair<C_72847347<?>, C_10635490>> m_29932944() {
        return ImmutableSet.of(Pair.of(C_72847347.INTERACTION_TARGET, C_10635490.SET));
    }

    private void m_63284592(PlayerEntity playerEntity, VillagerEntity villagerEntity) {
        boolean bl = false;
        ItemStack itemStack = playerEntity.getItemInMainHand();
        if (this.f_85166017 == null || this.m_91161647(itemStack)) {
            this.f_85166017 = itemStack;
            bl = true;
            this.f_05855276.clear();
        }

        if (bl && !this.f_85166017.isEmpty()) {
            for (TradeOffer tradeOffer : villagerEntity.getOffers()) {
                if (!tradeOffer.isDisabled()
                    && (
                        ItemStack.matchesItem(this.f_85166017, tradeOffer.getSecondaryPayment())
                            || ItemStack.matchesItem(this.f_85166017, tradeOffer.m_41068099())
                    )) {
                    this.f_05855276.add(tradeOffer.getResult());
                }
            }

            if (!this.f_05855276.isEmpty()) {
                this.f_75625170 = 900;
                villagerEntity.setEquipment(EquipmentSlot.MAIN_HAND, this.f_05855276.get(0));
            }
        }
    }

    private boolean m_91161647(ItemStack itemStack) {
        return !ItemStack.matchesItem(this.f_85166017, itemStack);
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

