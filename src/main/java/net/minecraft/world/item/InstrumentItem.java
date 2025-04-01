package net.minecraft.world.item;

import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.InstrumentComponent;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.mines.WorldEffects;

public class InstrumentItem extends Item {
    public InstrumentItem(Item.Properties properties) {
        super(properties);
    }

    public static ItemStack create(Item item, Holder<Instrument> holder) {
        ItemStack itemStack = new ItemStack(item);
        itemStack.set(DataComponents.INSTRUMENT, new InstrumentComponent(holder));
        return itemStack;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand interactionHand) {
        if (level instanceof ServerLevel serverLevel && serverLevel.isActive(WorldEffects.WARDEN_BOSS_FIGHT)) {
            TargetingConditions targetingConditions = TargetingConditions.forNonCombat();
            Warden warden = serverLevel.getNearestEntity(
                Warden.class, targetingConditions, player, player.getX(), player.getY(), player.getZ(), player.getBoundingBox().inflate(16.0)
            );
            if (warden != null && warden.getBrain().isMemoryValue(MemoryModuleType.ACTING_STAGE, -1)) {
                if (warden.crowdWaitingSoundTimeLeft >= 820) {
                    warden.getBrain().setMemory(MemoryModuleType.ACTING_STAGE, 0);
                } else if (player instanceof ServerPlayer serverPlayer) {
                    ((ServerPlayer)player)
                        .sendSystemMessage(Component.literal("Why are they trying to start the show now? We will get quiet when it's time!"), true);
                }
            }
        }

        ItemStack itemStack = player.getItemInHand(interactionHand);
        Optional<? extends Holder<Instrument>> optional = this.getInstrument(itemStack, player.registryAccess());
        if (optional.isPresent()) {
            Instrument instrument = optional.get().value();
            player.startUsingItem(interactionHand);
            play(level, player, instrument);
            player.getCooldowns().addCooldown(itemStack, Mth.floor(instrument.useDuration() * 20.0F));
            player.awardStat(Stats.ITEM_USED.get(this));
            return InteractionResult.CONSUME;
        } else {
            return InteractionResult.FAIL;
        }
    }

    @Override
    public int getUseDuration(ItemStack itemStack, LivingEntity livingEntity) {
        Optional<Holder<Instrument>> optional = this.getInstrument(itemStack, livingEntity.registryAccess());
        return optional.<Integer>map(holder -> Mth.floor(holder.value().useDuration() * 20.0F)).orElse(0);
    }

    private Optional<Holder<Instrument>> getInstrument(ItemStack itemStack, HolderLookup.Provider provider) {
        InstrumentComponent instrumentComponent = itemStack.get(DataComponents.INSTRUMENT);
        return instrumentComponent != null ? instrumentComponent.unwrap(provider) : Optional.empty();
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack itemStack) {
        return ItemUseAnimation.TOOT_HORN;
    }

    private static void play(Level level, Player player, Instrument instrument) {
        SoundEvent soundEvent = instrument.soundEvent().value();
        float f = instrument.range() / 16.0F;
        level.playSound(player, player, soundEvent, SoundSource.RECORDS, f, 1.0F);
        level.gameEvent(GameEvent.INSTRUMENT_PLAY, player.position(), GameEvent.Context.of(player));
    }
}

