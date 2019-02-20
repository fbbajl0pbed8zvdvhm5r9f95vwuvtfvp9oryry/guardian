package net.minecraft.unmapped;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.entity.EntityType;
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
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.village.trade.TradeOffer;
import net.minecraft.world.village.trade.TradeOffers;
import net.minecraft.world.village.trade.Trader;

public abstract class C_35862624 extends PassiveEntity implements Npc, Trader {
    @Nullable
    private PlayerEntity f_06809631;
    @Nullable
    protected TradeOffers f_05653971;
    private final SimpleInventory f_41862282 = new SimpleInventory(8);

    public C_35862624(EntityType<? extends C_35862624> entityType, World world) {
        super(entityType, world);
    }

    @Override
    protected float m_86089714(C_76709098 c_76709098, C_40419101 c_40419101) {
        return this.isBaby() ? 0.81F : 1.62F;
    }

    @Override
    public void setCustomer(@Nullable PlayerEntity playerEntity) {
        this.f_06809631 = playerEntity;
    }

    @Nullable
    @Override
    public PlayerEntity getCustomer() {
        return this.f_06809631;
    }

    public boolean m_19893999() {
        return this.f_06809631 != null;
    }

    @Override
    public TradeOffers getOffers() {
        if (this.f_05653971 == null) {
            this.f_05653971 = new TradeOffers();
            this.levelUp();
        }

        return this.f_05653971;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setOffers(@Nullable TradeOffers tradeOffers) {
    }

    @Override
    public void trade(TradeOffer tradeOffer) {
        tradeOffer.use();
        this.ambientSoundDelay = -this.getAmbientSoundInterval();
        this.playSound(this.m_77066963(), this.getSoundVolume(), this.getSoundPitch());
        this.m_62013224(tradeOffer);
        if (this.f_06809631 instanceof ServerPlayerEntity) {
            CriterionTriggers.VILLAGER_TRADE.run((ServerPlayerEntity)this.f_06809631, this, tradeOffer.getResult());
        }
    }

    protected abstract void m_62013224(TradeOffer tradeOffer);

    @Override
    public void updateOffer(ItemStack itemStack) {
        if (!this.world.isClient && this.ambientSoundDelay > -this.getAmbientSoundInterval() + 20) {
            this.ambientSoundDelay = -this.getAmbientSoundInterval();
            this.playSound(this.m_02441993(!itemStack.isEmpty()), this.getSoundVolume(), this.getSoundPitch());
        }
    }

    protected SoundEvent m_77066963() {
        return SoundEvents.ENTITY_VILLAGER_YES;
    }

    protected SoundEvent m_02441993(boolean bl) {
        return bl ? SoundEvents.ENTITY_VILLAGER_YES : SoundEvents.ENTITY_VILLAGER_NO;
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        TradeOffers tradeOffers = this.getOffers();
        if (!tradeOffers.isEmpty()) {
            nbtCompound.put("Offers", tradeOffers.toNbt());
        }

        NbtList nbtList = new NbtList();

        for (int i = 0; i < this.f_41862282.getSize(); i++) {
            ItemStack itemStack = this.f_41862282.getItem(i);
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
            this.f_05653971 = new TradeOffers(nbtCompound.getCompound("Offers"));
        }

        NbtList nbtList = nbtCompound.getList("Inventory", 10);

        for (int i = 0; i < nbtList.size(); i++) {
            ItemStack itemStack = ItemStack.fromNbt(nbtList.getCompound(i));
            if (!itemStack.isEmpty()) {
                this.f_41862282.addItem(itemStack);
            }
        }
    }

    @Override
    public boolean isTameable(PlayerEntity playerEntity) {
        return false;
    }

    @Environment(EnvType.CLIENT)
    protected void m_91487542(ParticleOptions particleOptions) {
        for (int i = 0; i < 5; i++) {
            double d = this.random.nextGaussian() * 0.02;
            double e = this.random.nextGaussian() * 0.02;
            double f = this.random.nextGaussian() * 0.02;
            this.world
                .addParticle(
                    particleOptions,
                    this.x + this.random.nextFloat() * this.m_64705399() * 2.0F - this.m_64705399(),
                    this.y + 1.0 + this.random.nextFloat() * this.m_94915055(),
                    this.z + this.random.nextFloat() * this.m_64705399() * 2.0F - this.m_64705399(),
                    d,
                    e,
                    f
                );
        }
    }

    public SimpleInventory m_64947042() {
        return this.f_41862282;
    }

    @Override
    public boolean replaceItem(int i, ItemStack itemStack) {
        if (super.replaceItem(i, itemStack)) {
            return true;
        } else {
            int j = i - 300;
            if (j >= 0 && j < this.f_41862282.getSize()) {
                this.f_41862282.setItem(j, itemStack);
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

    @Override
    public BlockPos getTradePos() {
        return new BlockPos(this);
    }

    protected abstract void levelUp();
}

