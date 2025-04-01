package net.minecraft.world.level;

import com.mojang.datafixers.util.Function4;
import java.util.Arrays;
import java.util.Set;
import java.util.function.BiFunction;
import javax.annotation.Nullable;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerUnlock;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.mines.SpecialMine;
import net.minecraft.world.level.mines.WorldEffect;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.function.TriFunction;

public interface UnlockCondition {
    default boolean playerDied(ServerLevel serverLevel, ServerPlayer serverPlayer, DamageSource damageSource) {
        return false;
    }

    default boolean playerTookDamage(ServerLevel serverLevel, ServerPlayer serverPlayer, DamageSource damageSource, float f) {
        return false;
    }

    default boolean playerKilledEntity(ServerLevel serverLevel, ServerPlayer serverPlayer, Entity entity) {
        return false;
    }

    default boolean playerAdvancement(ServerLevel serverLevel, AdvancementHolder advancementHolder) {
        return false;
    }

    default boolean blockBreak(ServerLevel serverLevel, BlockState blockState, BlockPos blockPos) {
        return false;
    }

    default boolean blockDrops(ServerLevel serverLevel, BlockState blockState) {
        return false;
    }

    default boolean blockPlace(ServerLevel serverLevel, BlockState blockState, BlockPos blockPos) {
        return false;
    }

    default boolean craftedItem(ServerLevel serverLevel, ServerPlayer serverPlayer, ItemStack itemStack) {
        return false;
    }

    default boolean obtainedItem(ServerLevel serverLevel, ServerPlayer serverPlayer, ItemStack itemStack) {
        return false;
    }

    default boolean usedItem(ServerLevel serverLevel, ServerPlayer serverPlayer, ItemStack itemStack) {
        return false;
    }

    default boolean fedAnimal(ServerLevel serverLevel, ServerPlayer serverPlayer, Animal animal, ItemStack itemStack) {
        return false;
    }

    default boolean unlocked(ServerLevel serverLevel, ServerPlayer serverPlayer, PlayerUnlock playerUnlock) {
        return false;
    }

    default boolean unlocked(ServerLevel serverLevel, ServerPlayer serverPlayer, WorldEffect worldEffect) {
        return false;
    }

    default boolean mapCompleted(ServerLevel serverLevel, ServerPlayer serverPlayer, Set<WorldEffect> set, boolean bl) {
        return false;
    }

    default boolean specialCompleted(ServerLevel serverLevel, ServerPlayer serverPlayer, SpecialMine specialMine, boolean bl) {
        return false;
    }

    static UnlockCondition playerTookDamage(final Function4<ServerLevel, ServerPlayer, DamageSource, Float, Boolean> function4) {
        return new UnlockCondition() {
            @Override
            public boolean playerTookDamage(ServerLevel serverLevel, ServerPlayer serverPlayer, DamageSource damageSource, float f) {
                return function4.apply(serverLevel, serverPlayer, damageSource, f);
            }
        };
    }

    static UnlockCondition playerDied(final TriFunction<ServerLevel, ServerPlayer, DamageSource, Boolean> triFunction) {
        return new UnlockCondition() {
            @Override
            public boolean playerDied(ServerLevel serverLevel, ServerPlayer serverPlayer, DamageSource damageSource) {
                return triFunction.apply(serverLevel, serverPlayer, damageSource);
            }
        };
    }

    static UnlockCondition playerKilledEntity(EntityType<? extends Entity> entityType) {
        return playerKilledEntity(1.0F, entityType);
    }

    @SafeVarargs
    static UnlockCondition playerKilledEntity(final float f, final EntityType<? extends Entity>... entityTypes) {
        return new UnlockCondition() {
            @Override
            public boolean playerKilledEntity(ServerLevel serverLevel, ServerPlayer serverPlayer, Entity entity) {
                return Arrays.stream(entityTypes).anyMatch(entityType -> entityType == entity.getType()) && serverLevel.random.nextDouble() < f;
            }
        };
    }

    static UnlockCondition playerKilledEntity(final TriFunction<ServerLevel, ServerPlayer, Entity, Boolean> triFunction) {
        return new UnlockCondition() {
            @Override
            public boolean playerKilledEntity(ServerLevel serverLevel, ServerPlayer serverPlayer, Entity entity) {
                return triFunction.apply(serverLevel, serverPlayer, entity);
            }
        };
    }

    static UnlockCondition playerAdvancement(final BiFunction<ServerLevel, AdvancementHolder, Boolean> biFunction) {
        return new UnlockCondition() {
            @Override
            public boolean playerAdvancement(ServerLevel serverLevel, AdvancementHolder advancementHolder) {
                return biFunction.apply(serverLevel, advancementHolder);
            }
        };
    }

    static UnlockCondition blockBreak(final BiFunction<ServerLevel, BlockState, Boolean> biFunction) {
        return new UnlockCondition() {
            @Override
            public boolean blockBreak(ServerLevel serverLevel, BlockState blockState, BlockPos blockPos) {
                return biFunction.apply(serverLevel, blockState);
            }
        };
    }

    static UnlockCondition blockBreak(final TriFunction<ServerLevel, BlockState, BlockPos, Boolean> triFunction) {
        return new UnlockCondition() {
            @Override
            public boolean blockBreak(ServerLevel serverLevel, BlockState blockState, BlockPos blockPos) {
                return triFunction.apply(serverLevel, blockState, blockPos);
            }
        };
    }

    static UnlockCondition blockDrops(final BiFunction<ServerLevel, BlockState, Boolean> biFunction) {
        return new UnlockCondition() {
            @Override
            public boolean blockDrops(ServerLevel serverLevel, BlockState blockState) {
                return biFunction.apply(serverLevel, blockState);
            }
        };
    }

    static UnlockCondition blockPlace(final BiFunction<ServerLevel, BlockState, Boolean> biFunction) {
        return new UnlockCondition() {
            @Override
            public boolean blockPlace(ServerLevel serverLevel, BlockState blockState, BlockPos blockPos) {
                return biFunction.apply(serverLevel, blockState);
            }
        };
    }

    static UnlockCondition blockPlace(final TriFunction<ServerLevel, BlockState, BlockPos, Boolean> triFunction) {
        return new UnlockCondition() {
            @Override
            public boolean blockPlace(ServerLevel serverLevel, BlockState blockState, BlockPos blockPos) {
                return triFunction.apply(serverLevel, blockState, blockPos);
            }
        };
    }

    static UnlockCondition craftedItem(final TriFunction<ServerLevel, ServerPlayer, ItemStack, Boolean> triFunction) {
        return new UnlockCondition() {
            @Override
            public boolean craftedItem(ServerLevel serverLevel, ServerPlayer serverPlayer, ItemStack itemStack) {
                return triFunction.apply(serverLevel, serverPlayer, itemStack);
            }
        };
    }

    static UnlockCondition usedItem(final TriFunction<ServerLevel, ServerPlayer, ItemStack, Boolean> triFunction) {
        return new UnlockCondition() {
            @Override
            public boolean usedItem(ServerLevel serverLevel, ServerPlayer serverPlayer, ItemStack itemStack) {
                return triFunction.apply(serverLevel, serverPlayer, itemStack);
            }
        };
    }

    static UnlockCondition obtainedItem(final TriFunction<ServerLevel, ServerPlayer, ItemStack, Boolean> triFunction) {
        return new UnlockCondition() {
            @Override
            public boolean obtainedItem(ServerLevel serverLevel, ServerPlayer serverPlayer, ItemStack itemStack) {
                return triFunction.apply(serverLevel, serverPlayer, itemStack);
            }
        };
    }

    static UnlockCondition fedAnimal(final Function4<ServerLevel, ServerPlayer, Animal, ItemStack, Boolean> function4) {
        return new UnlockCondition() {
            @Override
            public boolean fedAnimal(ServerLevel serverLevel, ServerPlayer serverPlayer, Animal animal, ItemStack itemStack) {
                return function4.apply(serverLevel, serverPlayer, animal, itemStack);
            }
        };
    }

    static UnlockCondition unlocked(final Holder<PlayerUnlock> holder) {
        return new UnlockCondition() {
            @Override
            public boolean unlocked(ServerLevel serverLevel, ServerPlayer serverPlayer, PlayerUnlock playerUnlock) {
                return playerUnlock.key().equals(holder.value().key());
            }
        };
    }

    static UnlockCondition unlocked(final WorldEffect worldEffect) {
        return new UnlockCondition() {
            @Override
            public boolean unlocked(ServerLevel serverLevel, ServerPlayer serverPlayer, WorldEffect worldEffectx) {
                return worldEffect.key().equals(worldEffect.key());
            }
        };
    }

    static UnlockCondition mineCompletedWith(final boolean bl, final WorldEffect... worldEffects) {
        return new UnlockCondition() {
            @Override
            public boolean mapCompleted(ServerLevel serverLevel, ServerPlayer serverPlayer, Set<WorldEffect> set, boolean blx) {
                if (bl && !bl) {
                    return false;
                }

                for (WorldEffect worldEffect : worldEffects) {
                    if (!set.contains(worldEffect)) {
                        return false;
                    }
                }

                return true;
            }
        };
    }

    static UnlockCondition mineWon(final BiFunction<ServerLevel, ServerPlayer, Boolean> biFunction) {
        return new UnlockCondition() {
            @Override
            public boolean mapCompleted(ServerLevel serverLevel, ServerPlayer serverPlayer, Set<WorldEffect> set, boolean bl) {
                return !bl ? false : biFunction.apply(serverLevel, serverPlayer);
            }
        };
    }

    static UnlockCondition specialCompleted(final boolean bl) {
        return new UnlockCondition() {
            @Override
            public boolean specialCompleted(ServerLevel serverLevel, ServerPlayer serverPlayer, SpecialMine specialMine, boolean blx) {
                return !bl || bl;
            }
        };
    }

    static UnlockCondition specialCompleted(final boolean bl, final SpecialMine specialMine) {
        return new UnlockCondition() {
            @Override
            public boolean specialCompleted(ServerLevel serverLevel, ServerPlayer serverPlayer, SpecialMine specialMinex, boolean blx) {
                return bl && !bl ? false : specialMine == specialMine;
            }
        };
    }

    static void onPlayerTookDamage(Level level, ServerPlayer serverPlayer, DamageSource damageSource, float f) {
        checkAndUnlockDrop(
            level,
            serverPlayer,
            serverPlayer.position(),
            (serverLevel, unlockCondition) -> unlockCondition.playerTookDamage(serverLevel, serverPlayer, damageSource, f)
        );
    }

    static void onPlayerDied(Level level, ServerPlayer serverPlayer, DamageSource damageSource) {
        checkAndUnlockDrop(
            level, serverPlayer, serverPlayer.position(), (serverLevel, unlockCondition) -> unlockCondition.playerDied(serverLevel, serverPlayer, damageSource)
        );
    }

    static void onPlayerKilledEntity(Level level, ServerPlayer serverPlayer, Entity entity) {
        checkAndUnlockDrop(
            level, serverPlayer, entity.position(), (serverLevel, unlockCondition) -> unlockCondition.playerKilledEntity(serverLevel, serverPlayer, entity)
        );
    }

    static void onPlayerAdvancement(Level level, ServerPlayer serverPlayer, AdvancementHolder advancementHolder) {
        checkAndUnlockDrop(
            level, serverPlayer, serverPlayer.position(), (serverLevel, unlockCondition) -> unlockCondition.playerAdvancement(serverLevel, advancementHolder)
        );
    }

    static void onBlockBreak(Level level, ServerPlayer serverPlayer, BlockPos blockPos, BlockState blockState) {
        checkAndUnlockDrop(
            level, serverPlayer, blockPos.getCenter(), (serverLevel, unlockCondition) -> unlockCondition.blockBreak(serverLevel, blockState, blockPos)
        );
    }

    static void onBlockDrops(ServerLevel serverLevel, BlockPos blockPos, BlockState blockState) {
        checkAndUnlockDrop(serverLevel, null, blockPos.getCenter(), (serverLevelx, unlockCondition) -> unlockCondition.blockDrops(serverLevelx, blockState));
    }

    static void onBlockPlace(Level level, ServerPlayer serverPlayer, BlockPos blockPos, BlockState blockState) {
        checkAndUnlockDrop(
            level, serverPlayer, blockPos.getCenter(), (serverLevel, unlockCondition) -> unlockCondition.blockPlace(serverLevel, blockState, blockPos)
        );
    }

    static void onCraftedItem(Level level, ServerPlayer serverPlayer, ItemStack itemStack) {
        checkAndUnlockDrop(
            level, serverPlayer, serverPlayer.position(), (serverLevel, unlockCondition) -> unlockCondition.craftedItem(serverLevel, serverPlayer, itemStack)
        );
    }

    static void onUsedItem(Level level, ServerPlayer serverPlayer, ItemStack itemStack) {
        checkAndUnlockDrop(
            level, serverPlayer, serverPlayer.position(), (serverLevel, unlockCondition) -> unlockCondition.usedItem(serverLevel, serverPlayer, itemStack)
        );
    }

    static void onObtainedItem(Level level, ServerPlayer serverPlayer, ItemStack itemStack) {
        checkAndUnlockDrop(
            level, serverPlayer, serverPlayer.position(), (serverLevel, unlockCondition) -> unlockCondition.obtainedItem(serverLevel, serverPlayer, itemStack)
        );
    }

    static void onFedAnimal(Level level, ServerPlayer serverPlayer, Animal animal, ItemStack itemStack) {
        checkAndUnlockDrop(
            level,
            serverPlayer,
            serverPlayer.position(),
            (serverLevel, unlockCondition) -> unlockCondition.fedAnimal(serverLevel, serverPlayer, animal, itemStack)
        );
    }

    static void onUnlockedPlayerUnlock(Level level, ServerPlayer serverPlayer, Holder<PlayerUnlock> holder) {
        checkAndUnlockDrop(
            level, serverPlayer, serverPlayer.position(), (serverLevel, unlockCondition) -> unlockCondition.unlocked(serverLevel, serverPlayer, holder.value())
        );
    }

    static void onUnlockedMapEffect(Level level, ServerPlayer serverPlayer, WorldEffect worldEffect) {
        checkAndUnlockDrop(
            level, serverPlayer, serverPlayer.position(), (serverLevel, unlockCondition) -> unlockCondition.unlocked(serverLevel, serverPlayer, worldEffect)
        );
    }

    static void onMapCompleted(Level level, ServerPlayer serverPlayer, Set<WorldEffect> set, boolean bl) {
        checkAndUnlockDrop(
            level, serverPlayer, serverPlayer.position(), (serverLevel, unlockCondition) -> unlockCondition.mapCompleted(serverLevel, serverPlayer, set, bl)
        );
    }

    static void onSpecialMineCompleted(Level level, ServerPlayer serverPlayer, SpecialMine specialMine, boolean bl) {
        checkAndUnlockDrop(
            level,
            serverPlayer,
            serverPlayer.position(),
            (serverLevel, unlockCondition) -> unlockCondition.specialCompleted(serverLevel, serverPlayer, specialMine, bl)
        );
    }

    private static void checkAndUnlockDrop(
        Level level, @Nullable ServerPlayer serverPlayer, Vec3 vec3, BiFunction<ServerLevel, UnlockCondition, Boolean> biFunction
    ) {
        if (level instanceof ServerLevel serverLevel && (serverPlayer == null || !serverPlayer.isRevisiting())) {
            for (WorldEffect worldEffect : BuiltInRegistries.WORLD_EFFECT) {
                for (UnlockCondition unlockCondition : worldEffect.unlockedBy()) {
                    if (!serverLevel.isEffectUnlocked(worldEffect)) {
                        boolean bl = true;

                        for (WorldEffect worldEffect2 : worldEffect.unlockedAfter()) {
                            if (!serverLevel.isEffectUnlocked(worldEffect2)) {
                                bl = false;
                                break;
                            }
                        }

                        if (bl && biFunction.apply(serverLevel, unlockCondition)) {
                            serverLevel.dropUnlockEffect(vec3, worldEffect, serverPlayer);
                        }
                    }
                }
            }

            for (SpecialMine specialMine : BuiltInRegistries.SPECIAL_MINE) {
                for (UnlockCondition unlockCondition2 : specialMine.unlockedBy()) {
                    if (!serverLevel.isSpecialMineUnlocked(specialMine)) {
                        boolean bl2 = true;

                        for (SpecialMine specialMine2 : specialMine.unlockedAfter()) {
                            if (!serverLevel.isSpecialMineUnlocked(specialMine2)) {
                                bl2 = false;
                                break;
                            }
                        }

                        if (bl2 && biFunction.apply(serverLevel, unlockCondition2)) {
                            serverLevel.unlockSpecialMine(specialMine);
                        }
                    }
                }
            }

            if (serverPlayer != null) {
                for (Holder<PlayerUnlock> holder : BuiltInRegistries.PLAYER_UNLOCK.listElements().toList()) {
                    for (UnlockCondition unlockCondition3 : holder.value().madeVisibleBy()) {
                        if (biFunction.apply(serverLevel, unlockCondition3)) {
                            serverPlayer.makeVisibile(holder);
                            CriteriaTriggers.PLAYER_UNLOCK_UNLOCKED.trigger(serverPlayer);
                        }
                    }
                }
            }
        }
    }
}

