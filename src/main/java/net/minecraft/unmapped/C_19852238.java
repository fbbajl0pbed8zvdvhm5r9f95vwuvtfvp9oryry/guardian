package net.minecraft.unmapped;

import com.google.common.collect.Sets;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.ai.goal.GoToEntityGoal;
import net.minecraft.entity.ai.goal.LookAtCustomerGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.StopFollowingCustomerGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.monster.ZombieEntity;
import net.minecraft.entity.living.mob.monster.illager.EvokerEntity;
import net.minecraft.entity.living.mob.monster.illager.IllusionerEntity;
import net.minecraft.entity.living.mob.monster.illager.VexEntity;
import net.minecraft.entity.living.mob.monster.illager.VindicatorEntity;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.village.trade.TradeOffer;
import net.minecraft.world.village.trade.TradeOffers;

public class C_19852238 extends C_35862624 {
    private int f_10630851;

    public C_19852238(World world) {
        super(EntityType.WANDERING_TRADER, world);
        this.teleporting = true;
    }

    @Override
    protected void initGoals() {
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new StopFollowingCustomerGoal(this));
        this.goalSelector.addGoal(1, new FleeEntityGoal<>(this, ZombieEntity.class, 8.0F, 0.5, 0.5));
        this.goalSelector.addGoal(1, new FleeEntityGoal<>(this, EvokerEntity.class, 12.0F, 0.5, 0.5));
        this.goalSelector.addGoal(1, new FleeEntityGoal<>(this, VindicatorEntity.class, 8.0F, 0.5, 0.5));
        this.goalSelector.addGoal(1, new FleeEntityGoal<>(this, VexEntity.class, 8.0F, 0.5, 0.5));
        this.goalSelector.addGoal(1, new FleeEntityGoal<>(this, C_91679108.class, 15.0F, 0.5, 0.5));
        this.goalSelector.addGoal(1, new FleeEntityGoal<>(this, IllusionerEntity.class, 12.0F, 0.5, 0.5));
        this.goalSelector.addGoal(1, new EscapeDangerGoal(this, 0.5));
        this.goalSelector.addGoal(1, new LookAtCustomerGoal(this));
        this.goalSelector.addGoal(9, new GoToEntityGoal(this, PlayerEntity.class, 3.0F, 1.0F));
        this.goalSelector.addGoal(10, new LookAtEntityGoal(this, MobEntity.class, 8.0F));
    }

    @Nullable
    @Override
    public PassiveEntity makeChild(PassiveEntity passiveEntity) {
        return null;
    }

    @Override
    public boolean interactMob(PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        boolean bl = itemStack.getItem() == Items.NAME_TAG;
        if (bl) {
            itemStack.interact(playerEntity, this, interactionHand);
            return true;
        }

        if (itemStack.getItem() != Items.VILLAGER_SPAWN_EGG && this.isAlive() && !this.m_19893999() && !this.isBaby()) {
            if (interactionHand == InteractionHand.MAIN_HAND) {
                playerEntity.incrementStat(Stats.TALKED_TO_VILLAGER);
            }

            if (this.getOffers().isEmpty()) {
                return super.interactMob(playerEntity, interactionHand);
            }

            if (!this.world.isClient) {
                this.setCustomer(playerEntity);
                this.m_52922416(playerEntity, this.getDisplayName());
            }

            return true;
        } else {
            return super.interactMob(playerEntity, interactionHand);
        }
    }

    @Override
    protected void levelUp() {
        C_15205734.C_45502249[] c_45502249s = C_15205734.f_19059951.get(1);
        C_15205734.C_45502249[] c_45502249s2 = C_15205734.f_19059951.get(2);
        if (c_45502249s != null && c_45502249s2 != null) {
            Set<Integer> set = Sets.newHashSet();
            if (c_45502249s.length > 5) {
                while (set.size() < 5) {
                    set.add(this.random.nextInt(c_45502249s.length));
                }
            } else {
                for (int i = 0; i < c_45502249s.length; i++) {
                    set.add(i);
                }
            }

            TradeOffers tradeOffers = this.getOffers();

            for (Integer integer : set) {
                C_15205734.C_45502249 c_45502249 = c_45502249s[integer];
                TradeOffer tradeOffer = c_45502249.m_90671168(this, this.random);
                if (tradeOffer != null) {
                    tradeOffers.add(tradeOffer);
                }
            }

            int j = this.random.nextInt(c_45502249s2.length);
            C_15205734.C_45502249 c_455022492 = c_45502249s2[j];
            TradeOffer tradeOffer2 = c_455022492.m_90671168(this, this.random);
            if (tradeOffer2 != null) {
                tradeOffers.add(tradeOffer2);
            }
        }
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putInt("DespawnDelay", this.f_10630851);
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        if (nbtCompound.contains("DespawnDelay", 99)) {
            this.f_10630851 = nbtCompound.getInt("DespawnDelay");
        }
    }

    @Override
    public boolean canDespawn(double d) {
        return false;
    }

    @Override
    protected void m_62013224(TradeOffer tradeOffer) {
        if (tradeOffer.rewardXp()) {
            int i = 3 + this.random.nextInt(4);
            this.world.addEntity(new ExperienceOrbEntity(this.world, this.x, this.y + 0.5, this.z, i));
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.m_19893999() ? SoundEvents.ENTITY_WANDERING_TRADER_TRADE : SoundEvents.ENTITY_WANDERING_TRADER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_WANDERING_TRADER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_WANDERING_TRADER_DEATH;
    }

    @Override
    protected SoundEvent m_02441993(boolean bl) {
        return bl ? SoundEvents.ENTITY_WANDERING_TRADER_YES : SoundEvents.ENTITY_WANDERING_TRADER_NO;
    }

    @Override
    protected SoundEvent m_77066963() {
        return SoundEvents.ENTITY_WANDERING_TRADER_YES;
    }

    public void m_73671048(int i) {
        this.f_10630851 = i;
    }

    public int m_14333125() {
        return this.f_10630851;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.f_10630851 > 0 && !this.m_19893999() && --this.f_10630851 == 0) {
            this.remove();
        }
    }
}

