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

public class C_0124228 extends C_3178861 {
    private int f_3507589;

    public C_0124228(World world) {
        super(EntityType.f_8836400, world);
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
        this.goalSelector.addGoal(1, new FleeEntityGoal<>(this, C_5466985.class, 15.0F, 0.5, 0.5));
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

        if (itemStack.getItem() != Items.VILLAGER_SPAWN_EGG && this.isAlive() && !this.m_5865958() && !this.isBaby()) {
            if (interactionHand == InteractionHand.MAIN_HAND) {
                playerEntity.incrementStat(Stats.TALKED_TO_VILLAGER);
            }

            if (this.getOffers().isEmpty()) {
                return super.interactMob(playerEntity, interactionHand);
            }

            if (!this.world.isClient) {
                this.setCustomer(playerEntity);
                this.m_2251918(playerEntity, this.getDisplayName());
            }

            return true;
        } else {
            return super.interactMob(playerEntity, interactionHand);
        }
    }

    @Override
    protected void levelUp() {
        C_3982444.C_6431897[] c_6431897s = C_3982444.f_4025821.get(1);
        C_3982444.C_6431897[] c_6431897s2 = C_3982444.f_4025821.get(2);
        if (c_6431897s != null && c_6431897s2 != null) {
            Set<Integer> set = Sets.newHashSet();
            if (c_6431897s.length > 5) {
                while (set.size() < 5) {
                    set.add(this.random.nextInt(c_6431897s.length));
                }
            } else {
                for (int i = 0; i < c_6431897s.length; i++) {
                    set.add(i);
                }
            }

            TradeOffers tradeOffers = this.getOffers();

            for (Integer integer : set) {
                C_3982444.C_6431897 c_6431897 = c_6431897s[integer];
                TradeOffer tradeOffer = c_6431897.m_0112619(this, this.random);
                if (tradeOffer != null) {
                    tradeOffers.add(tradeOffer);
                }
            }

            int j = this.random.nextInt(c_6431897s2.length);
            C_3982444.C_6431897 c_64318972 = c_6431897s2[j];
            TradeOffer tradeOffer2 = c_64318972.m_0112619(this, this.random);
            if (tradeOffer2 != null) {
                tradeOffers.add(tradeOffer2);
            }
        }
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putInt("DespawnDelay", this.f_3507589);
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        if (nbtCompound.contains("DespawnDelay", 99)) {
            this.f_3507589 = nbtCompound.getInt("DespawnDelay");
        }
    }

    @Override
    public boolean canDespawn(double d) {
        return false;
    }

    @Override
    protected void m_5390423(TradeOffer tradeOffer) {
        if (tradeOffer.rewardXp()) {
            int i = 3 + this.random.nextInt(4);
            this.world.addEntity(new ExperienceOrbEntity(this.world, this.x, this.y + 0.5, this.z, i));
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.m_5865958() ? SoundEvents.f_3058631 : SoundEvents.f_3830947;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.f_5409720;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.f_1200243;
    }

    @Override
    protected SoundEvent m_1193243(boolean bl) {
        return bl ? SoundEvents.f_1867307 : SoundEvents.f_2223700;
    }

    @Override
    protected SoundEvent m_7267719() {
        return SoundEvents.f_1867307;
    }

    public void m_3951278(int i) {
        this.f_3507589 = i;
    }

    public int m_3372540() {
        return this.f_3507589;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.f_3507589 > 0 && !this.m_5865958() && --this.f_3507589 == 0) {
            this.remove();
        }
    }
}

