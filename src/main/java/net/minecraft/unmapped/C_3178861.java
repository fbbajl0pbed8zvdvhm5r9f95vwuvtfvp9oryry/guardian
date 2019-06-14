package net.minecraft.unmapped;

import com.google.common.collect.Sets;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.mob.passive.Npc;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.village.trade.TradeOffer;
import net.minecraft.world.village.trade.TradeOffers;
import net.minecraft.world.village.trade.Trader;

public abstract class C_3178861 extends PassiveEntity implements Npc, Trader {
    private static final DataAttribute<Integer> f_4939410 = SyncedData.registerSerializer(C_3178861.class, DataSerializers.INTEGER);
    @Nullable
    private PlayerEntity f_6571831;
    @Nullable
    protected TradeOffers f_3190629;
    private final SimpleInventory f_0029651 = new SimpleInventory(8);

    public C_3178861(EntityType<? extends C_3178861> entityType, World world) {
        super(entityType, world);
    }

    public int m_9097907() {
        return this.syncedData.get(f_4939410);
    }

    public void m_8842365(int i) {
        this.syncedData.set(f_4939410, i);
    }

    @Override
    public int m_3942395() {
        return 0;
    }

    @Override
    protected float m_3397386(C_7147563 c_7147563, C_9864909 c_9864909) {
        return this.isBaby() ? 0.81F : 1.62F;
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(f_4939410, 0);
    }

    @Override
    public void setCustomer(@Nullable PlayerEntity playerEntity) {
        this.f_6571831 = playerEntity;
    }

    @Nullable
    @Override
    public PlayerEntity getCustomer() {
        return this.f_6571831;
    }

    public boolean m_5865958() {
        return this.f_6571831 != null;
    }

    @Override
    public TradeOffers getOffers() {
        if (this.f_3190629 == null) {
            this.f_3190629 = new TradeOffers();
            this.levelUp();
        }

        return this.f_3190629;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setOffers(@Nullable TradeOffers tradeOffers) {
    }

    @Override
    public void m_3964269(int i) {
    }

    @Override
    public void trade(TradeOffer tradeOffer) {
        tradeOffer.use();
        this.ambientSoundDelay = -this.getAmbientSoundInterval();
        this.m_5390423(tradeOffer);
        if (this.f_6571831 instanceof ServerPlayerEntity) {
            CriterionTriggers.VILLAGER_TRADE.run((ServerPlayerEntity)this.f_6571831, this, tradeOffer.getResult());
        }
    }

    protected abstract void m_5390423(TradeOffer tradeOffer);

    @Override
    public boolean m_5824296() {
        return true;
    }

    @Override
    public void updateOffer(ItemStack itemStack) {
        if (!this.world.isClient && this.ambientSoundDelay > -this.getAmbientSoundInterval() + 20) {
            this.ambientSoundDelay = -this.getAmbientSoundInterval();
            this.playSound(this.m_1193243(!itemStack.isEmpty()), this.getSoundVolume(), this.getSoundPitch());
        }
    }

    @Override
    public SoundEvent m_7267719() {
        return SoundEvents.ENTITY_VILLAGER_YES;
    }

    protected SoundEvent m_1193243(boolean bl) {
        return bl ? SoundEvents.ENTITY_VILLAGER_YES : SoundEvents.ENTITY_VILLAGER_NO;
    }

    public void m_0497126() {
        this.playSound(SoundEvents.f_7157396, this.getSoundVolume(), this.getSoundPitch());
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        TradeOffers tradeOffers = this.getOffers();
        if (!tradeOffers.isEmpty()) {
            nbtCompound.put("Offers", tradeOffers.toNbt());
        }

        NbtList nbtList = new NbtList();

        for (int i = 0; i < this.f_0029651.getSize(); i++) {
            ItemStack itemStack = this.f_0029651.getItem(i);
            if (!itemStack.isEmpty()) {
                nbtList.add(itemStack.writeNbt(new NbtCompound()));
            }
        }

        nbtCompound.put("Inventory", nbtList);
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        if (nbtCompound.contains("Offers", 10)) {
            this.f_3190629 = new TradeOffers(nbtCompound.getCompound("Offers"));
        }

        NbtList nbtList = nbtCompound.getList("Inventory", 10);

        for (int i = 0; i < nbtList.size(); i++) {
            ItemStack itemStack = ItemStack.fromNbt(nbtList.getCompound(i));
            if (!itemStack.isEmpty()) {
                this.f_0029651.addItem(itemStack);
            }
        }
    }

    @Nullable
    @Override
    public Entity changeDimension(DimensionType dimensionType) {
        this.m_8465635();
        return super.changeDimension(dimensionType);
    }

    protected void m_8465635() {
        this.setCustomer(null);
    }

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);
        this.m_8465635();
    }

    @Override
    public boolean isTameable(PlayerEntity playerEntity) {
        return false;
    }

    @Environment(EnvType.CLIENT)
    protected void m_3282040(ParticleOptions particleOptions) {
        for (int i = 0; i < 5; i++) {
            double d = this.random.nextGaussian() * 0.02;
            double e = this.random.nextGaussian() * 0.02;
            double f = this.random.nextGaussian() * 0.02;
            this.world
                .addParticle(
                    particleOptions,
                    this.x + this.random.nextFloat() * this.m_2698934() * 2.0F - this.m_2698934(),
                    this.y + 1.0 + this.random.nextFloat() * this.m_1368493(),
                    this.z + this.random.nextFloat() * this.m_2698934() * 2.0F - this.m_2698934(),
                    d,
                    e,
                    f
                );
        }
    }

    public SimpleInventory m_7778622() {
        return this.f_0029651;
    }

    @Override
    public boolean replaceItem(int i, ItemStack itemStack) {
        if (super.replaceItem(i, itemStack)) {
            return true;
        } else {
            int j = i - 300;
            if (j >= 0 && j < this.f_0029651.getSize()) {
                this.f_0029651.setItem(j, itemStack);
                return true;
            } else {
                return false;
            }
        }
    }

    @Override
    public World getTradeWorld() {
        return this.world;
    }

    protected abstract void levelUp();

    protected void m_8130842(TradeOffers tradeOffers, C_3982444.C_6431897[] c_6431897s, int i) {
        Set<Integer> set = Sets.newHashSet();
        if (c_6431897s.length > i) {
            while (set.size() < i) {
                set.add(this.random.nextInt(c_6431897s.length));
            }
        } else {
            for (int j = 0; j < c_6431897s.length; j++) {
                set.add(j);
            }
        }

        for (Integer integer : set) {
            C_3982444.C_6431897 c_6431897 = c_6431897s[integer];
            TradeOffer tradeOffer = c_6431897.m_0112619(this, this.random);
            if (tradeOffer != null) {
                tradeOffers.add(tradeOffer);
            }
        }
    }
}

