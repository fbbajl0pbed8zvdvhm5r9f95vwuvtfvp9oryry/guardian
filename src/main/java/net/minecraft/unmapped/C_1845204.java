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

public class C_1845204 extends C_2956943<LivingEntity> {
    private ItemStack f_0285604;
    private final ArrayList<ItemStack> f_1741024 = new ArrayList<>();
    private int f_3995528;
    private int f_1979705;
    private int f_4947289;

    public C_1845204(int i, int j) {
        super(i, j);
    }

    @Override
    public boolean m_0488171(ServerWorld serverWorld, LivingEntity livingEntity) {
        C_9009409<?> c_9009409 = livingEntity.m_2916169();
        if (!c_9009409.m_4635818(C_9625670.f_6235287).isPresent()) {
            return false;
        }

        LivingEntity livingEntity2 = c_9009409.m_4635818(C_9625670.f_6235287).get();
        return livingEntity.getType() == EntityType.VILLAGER
            && livingEntity2.getType() == EntityType.PLAYER
            && livingEntity.isAlive()
            && livingEntity2.isAlive()
            && !livingEntity.isBaby()
            && livingEntity.squaredDistanceTo(livingEntity2) <= 17.0;
    }

    @Override
    public boolean m_8716717(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        return this.m_0488171(serverWorld, livingEntity) && this.f_4947289 > 0 && livingEntity.m_2916169().m_4635818(C_9625670.f_6235287).isPresent();
    }

    @Override
    public void m_2832564(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        super.m_2832564(serverWorld, livingEntity, l);
        C_9009409<?> c_9009409 = livingEntity.m_2916169();
        PlayerEntity playerEntity = (PlayerEntity)c_9009409.m_4635818(C_9625670.f_6235287).get();
        if (c_9009409.m_4613318(C_9625670.f_9913996)) {
            c_9009409.m_4814735(C_9625670.f_9913996, new C_1567809(playerEntity));
        }

        this.f_3995528 = 0;
        this.f_1979705 = 0;
        this.f_4947289 = 40;
    }

    @Override
    public void m_0616353(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        C_9009409<?> c_9009409 = livingEntity.m_2916169();
        PlayerEntity playerEntity = (PlayerEntity)c_9009409.m_4635818(C_9625670.f_6235287).get();
        VillagerEntity villagerEntity = (VillagerEntity)livingEntity;
        if (c_9009409.m_4613318(C_9625670.f_9913996)) {
            c_9009409.m_4814735(C_9625670.f_9913996, new C_1567809(playerEntity));
        }

        this.m_3219848(playerEntity, villagerEntity);
        if (!this.f_1741024.isEmpty()) {
            this.m_9585492(villagerEntity);
        } else {
            villagerEntity.setEquipment(EquipmentSlot.MAIN_HAND, ItemStack.EMPTY);
            this.f_4947289 = Math.min(this.f_4947289, 40);
        }

        this.f_4947289--;
    }

    @Override
    public void m_9888843(ServerWorld serverWorld, LivingEntity livingEntity, long l) {
        super.m_9888843(serverWorld, livingEntity, l);
        livingEntity.m_2916169().m_7753808(C_9625670.f_6235287);
        livingEntity.setEquipment(EquipmentSlot.MAIN_HAND, ItemStack.EMPTY);
        this.f_0285604 = null;
    }

    @Override
    public Set<Pair<C_9625670<?>, C_6869777>> m_7086530() {
        return ImmutableSet.of(Pair.of(C_9625670.f_6235287, C_6869777.f_0436064));
    }

    private void m_3219848(PlayerEntity playerEntity, VillagerEntity villagerEntity) {
        boolean bl = false;
        ItemStack itemStack = playerEntity.getItemInMainHand();
        if (this.f_0285604 == null || this.m_9085643(itemStack)) {
            this.f_0285604 = itemStack;
            bl = true;
            this.f_1741024.clear();
        }

        if (bl && !this.f_0285604.isEmpty()) {
            for (TradeOffer tradeOffer : villagerEntity.getOffers()) {
                if (!tradeOffer.isDisabled()
                    && (
                        ItemStack.matchesItem(this.f_0285604, tradeOffer.getSecondaryPayment())
                            || ItemStack.matchesItem(this.f_0285604, tradeOffer.m_3311100())
                    )) {
                    this.f_1741024.add(tradeOffer.getResult());
                }
            }

            if (!this.f_1741024.isEmpty()) {
                this.f_4947289 = 900;
                villagerEntity.setEquipment(EquipmentSlot.MAIN_HAND, this.f_1741024.get(0));
            }
        }
    }

    private boolean m_9085643(ItemStack itemStack) {
        return !ItemStack.matchesItem(this.f_0285604, itemStack);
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

