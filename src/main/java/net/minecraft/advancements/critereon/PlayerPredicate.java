package net.minecraft.advancements.critereon;

import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Maps;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Function6;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.Object2BooleanMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanMaps;
import it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Predicate;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.CriterionProgress;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.ServerAdvancementManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.RecipeBook;
import net.minecraft.stats.Stat;
import net.minecraft.stats.StatType;
import net.minecraft.stats.StatsCounter;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public record PlayerPredicate(MinMaxBounds.Ints level, Optional<GameType> gameType, List<StatMatcher<?>> stats, Object2BooleanMap<ResourceLocation> recipes, Map<ResourceLocation, AdvancementPredicate> advancements, Optional<EntityPredicate> lookingAt) implements EntitySubPredicate {
    public static final int LOOKING_AT_RANGE = 100;
    public static final MapCodec<PlayerPredicate> CODEC = RecordCodecBuilder.mapCodec((instance) -> {
        return instance.group(ExtraCodecs.strictOptionalField(MinMaxBounds.Ints.CODEC, "level", MinMaxBounds.Ints.ANY).forGetter(PlayerPredicate::level), GameType.CODEC.optionalFieldOf("gamemode").forGetter(PlayerPredicate::gameType), ExtraCodecs.strictOptionalField(PlayerPredicate.StatMatcher.CODEC.listOf(), "stats", List.of()).forGetter(PlayerPredicate::stats), ExtraCodecs.strictOptionalField(ExtraCodecs.object2BooleanMap(ResourceLocation.CODEC), "recipes", Object2BooleanMaps.emptyMap()).forGetter(PlayerPredicate::recipes), ExtraCodecs.strictOptionalField(Codec.unboundedMap(ResourceLocation.CODEC, PlayerPredicate.AdvancementPredicate.CODEC), "advancements", Map.of()).forGetter(PlayerPredicate::advancements), ExtraCodecs.strictOptionalField(EntityPredicate.CODEC, "looking_at").forGetter(PlayerPredicate::lookingAt)).apply(instance, (Function6)(PlayerPredicate::new));
    });

    public PlayerPredicate(MinMaxBounds.Ints ints, Optional<GameType> optional, List<StatMatcher<?>> list, Object2BooleanMap<ResourceLocation> object2BooleanMap, Map<ResourceLocation, AdvancementPredicate> map, Optional<EntityPredicate> optional2) {
        this.level = ints;
        this.gameType = optional;
        this.stats = list;
        this.recipes = object2BooleanMap;
        this.advancements = map;
        this.lookingAt = optional2;
    }

    public boolean matches(Entity entity, ServerLevel serverLevel, @Nullable Vec3 vec3) {
        if (!(entity instanceof ServerPlayer serverPlayer2)) {
            return false;
        } else if (!this.level.matches(serverPlayer2.experienceLevel)) {
            return false;
        } else if (this.gameType.isPresent() && this.gameType.get() != serverPlayer2.gameMode.getGameModeForPlayer()) {
            return false;
        } else {
            StatsCounter statsCounter = serverPlayer2.getStats();
            Iterator var6 = this.stats.iterator();

            while(var6.hasNext()) {
                StatMatcher<?> statMatcher = (StatMatcher)var6.next();
                if (!statMatcher.matches(statsCounter)) {
                    return false;
                }
            }

            RecipeBook recipeBook = serverPlayer2.getRecipeBook();
            ObjectIterator var13 = this.recipes.object2BooleanEntrySet().iterator();

            while(var13.hasNext()) {
                Object2BooleanMap.Entry<ResourceLocation> entry = (Object2BooleanMap.Entry)var13.next();
                if (recipeBook.contains((ResourceLocation)entry.getKey()) != entry.getBooleanValue()) {
                    return false;
                }
            }

            if (!this.advancements.isEmpty()) {
                PlayerAdvancements playerAdvancements = serverPlayer2.getAdvancements();
                ServerAdvancementManager serverAdvancementManager = serverPlayer2.getServer().getAdvancements();
                Iterator var9 = this.advancements.entrySet().iterator();

                while(var9.hasNext()) {
                    Map.Entry<ResourceLocation, AdvancementPredicate> entry2 = (Map.Entry)var9.next();
                    AdvancementHolder advancementHolder = serverAdvancementManager.get((ResourceLocation)entry2.getKey());
                    if (advancementHolder == null || !((AdvancementPredicate)entry2.getValue()).test(playerAdvancements.getOrStartProgress(advancementHolder))) {
                        return false;
                    }
                }
            }

            if (this.lookingAt.isPresent()) {
                Vec3 vec32 = serverPlayer2.getEyePosition();
                Vec3 vec33 = serverPlayer2.getViewVector(1.0F);
                Vec3 vec34 = vec32.add(vec33.x * 100.0, vec33.y * 100.0, vec33.z * 100.0);
                EntityHitResult entityHitResult = ProjectileUtil.getEntityHitResult(serverPlayer2.level(), serverPlayer2, vec32, vec34, (new AABB(vec32, vec34)).inflate(1.0), (entityx) -> {
                    return !entityx.isSpectator();
                }, 0.0F);
                if (entityHitResult == null || entityHitResult.getType() != HitResult.Type.ENTITY) {
                    return false;
                }

                Entity entity2 = entityHitResult.getEntity();
                if (!((EntityPredicate)this.lookingAt.get()).matches(serverPlayer2, entity2) || !serverPlayer2.hasLineOfSight(entity2)) {
                    return false;
                }
            }

            return true;
        }
    }

    public EntitySubPredicate.Type type() {
        return EntitySubPredicate.Types.PLAYER;
    }

    public MinMaxBounds.Ints level() {
        return this.level;
    }

    public Optional<GameType> gameType() {
        return this.gameType;
    }

    public List<StatMatcher<?>> stats() {
        return this.stats;
    }

    public Object2BooleanMap<ResourceLocation> recipes() {
        return this.recipes;
    }

    public Map<ResourceLocation, AdvancementPredicate> advancements() {
        return this.advancements;
    }

    public Optional<EntityPredicate> lookingAt() {
        return this.lookingAt;
    }

    static record StatMatcher<T>(StatType<T> type, Holder<T> value, MinMaxBounds.Ints range, Supplier<Stat<T>> stat) {
        public static final Codec<StatMatcher<?>> CODEC;

        public StatMatcher(StatType<T> statType, Holder<T> holder, MinMaxBounds.Ints ints) {
            this(statType, holder, ints, Suppliers.memoize(() -> {
                return statType.get(holder.value());
            }));
        }

        private StatMatcher(StatType<T> statType, Holder<T> holder, MinMaxBounds.Ints ints, Supplier<Stat<T>> supplier) {
            this.type = statType;
            this.value = holder;
            this.range = ints;
            this.stat = supplier;
        }

        private static <T> Codec<StatMatcher<T>> createTypedCodec(StatType<T> statType) {
            return RecordCodecBuilder.create((instance) -> {
                return instance.group(statType.getRegistry().holderByNameCodec().fieldOf("stat").forGetter(StatMatcher::value), ExtraCodecs.strictOptionalField(MinMaxBounds.Ints.CODEC, "value", MinMaxBounds.Ints.ANY).forGetter(StatMatcher::range)).apply(instance, (BiFunction)((holder, ints) -> {
                    return new StatMatcher(statType, holder, ints);
                }));
            });
        }

        public boolean matches(StatsCounter statsCounter) {
            return this.range.matches(statsCounter.getValue((Stat)this.stat.get()));
        }

        public StatType<T> type() {
            return this.type;
        }

        public Holder<T> value() {
            return this.value;
        }

        public MinMaxBounds.Ints range() {
            return this.range;
        }

        public Supplier<Stat<T>> stat() {
            return this.stat;
        }

        static {
            CODEC = BuiltInRegistries.STAT_TYPE.byNameCodec().dispatch(StatMatcher::type, StatMatcher::createTypedCodec);
        }
    }

    private interface AdvancementPredicate extends Predicate<AdvancementProgress> {
        Codec<AdvancementPredicate> CODEC = Codec.either(PlayerPredicate.AdvancementDonePredicate.CODEC, PlayerPredicate.AdvancementCriterionsPredicate.CODEC).xmap((either) -> {
            return (AdvancementPredicate)either.map((advancementDonePredicate) -> {
                return advancementDonePredicate;
            }, (advancementCriterionsPredicate) -> {
                return advancementCriterionsPredicate;
            });
        }, (advancementPredicate) -> {
            if (advancementPredicate instanceof AdvancementDonePredicate advancementDonePredicate) {
                return Either.left(advancementDonePredicate);
            } else if (advancementPredicate instanceof AdvancementCriterionsPredicate advancementCriterionsPredicate) {
                return Either.right(advancementCriterionsPredicate);
            } else {
                throw new UnsupportedOperationException();
            }
        });
    }

    public static class Builder {
        private MinMaxBounds.Ints level;
        private Optional<GameType> gameType;
        private final ImmutableList.Builder<StatMatcher<?>> stats;
        private final Object2BooleanMap<ResourceLocation> recipes;
        private final Map<ResourceLocation, AdvancementPredicate> advancements;
        private Optional<EntityPredicate> lookingAt;

        public Builder() {
            this.level = MinMaxBounds.Ints.ANY;
            this.gameType = Optional.empty();
            this.stats = ImmutableList.builder();
            this.recipes = new Object2BooleanOpenHashMap();
            this.advancements = Maps.newHashMap();
            this.lookingAt = Optional.empty();
        }

        public static Builder player() {
            return new Builder();
        }

        public Builder setLevel(MinMaxBounds.Ints ints) {
            this.level = ints;
            return this;
        }

        public <T> Builder addStat(StatType<T> statType, Holder.Reference<T> reference, MinMaxBounds.Ints ints) {
            this.stats.add((Object)(new StatMatcher(statType, reference, ints)));
            return this;
        }

        public Builder addRecipe(ResourceLocation resourceLocation, boolean bl) {
            this.recipes.put(resourceLocation, bl);
            return this;
        }

        public Builder setGameType(GameType gameType) {
            this.gameType = Optional.of(gameType);
            return this;
        }

        public Builder setLookingAt(EntityPredicate.Builder builder) {
            this.lookingAt = Optional.of(builder.build());
            return this;
        }

        public Builder checkAdvancementDone(ResourceLocation resourceLocation, boolean bl) {
            this.advancements.put(resourceLocation, new AdvancementDonePredicate(bl));
            return this;
        }

        public Builder checkAdvancementCriterions(ResourceLocation resourceLocation, Map<String, Boolean> map) {
            this.advancements.put(resourceLocation, new AdvancementCriterionsPredicate(new Object2BooleanOpenHashMap(map)));
            return this;
        }

        public PlayerPredicate build() {
            return new PlayerPredicate(this.level, this.gameType, this.stats.build(), this.recipes, this.advancements, this.lookingAt);
        }
    }

    private static record AdvancementCriterionsPredicate(Object2BooleanMap<String> criterions) implements AdvancementPredicate {
        public static final Codec<AdvancementCriterionsPredicate> CODEC;

        AdvancementCriterionsPredicate(Object2BooleanMap<String> object2BooleanMap) {
            this.criterions = object2BooleanMap;
        }

        public boolean test(AdvancementProgress advancementProgress) {
            ObjectIterator var2 = this.criterions.object2BooleanEntrySet().iterator();

            Object2BooleanMap.Entry entry;
            CriterionProgress criterionProgress;
            do {
                if (!var2.hasNext()) {
                    return true;
                }

                entry = (Object2BooleanMap.Entry)var2.next();
                criterionProgress = advancementProgress.getCriterion((String)entry.getKey());
            } while(criterionProgress != null && criterionProgress.isDone() == entry.getBooleanValue());

            return false;
        }

        public Object2BooleanMap<String> criterions() {
            return this.criterions;
        }

        static {
            CODEC = ExtraCodecs.object2BooleanMap(Codec.STRING).xmap(AdvancementCriterionsPredicate::new, AdvancementCriterionsPredicate::criterions);
        }
    }

    private static record AdvancementDonePredicate(boolean state) implements AdvancementPredicate {
        public static final Codec<AdvancementDonePredicate> CODEC;

        AdvancementDonePredicate(boolean bl) {
            this.state = bl;
        }

        public boolean test(AdvancementProgress advancementProgress) {
            return advancementProgress.isDone() == this.state;
        }

        public boolean state() {
            return this.state;
        }

        static {
            CODEC = Codec.BOOL.xmap(AdvancementDonePredicate::new, AdvancementDonePredicate::state);
        }
    }
}

