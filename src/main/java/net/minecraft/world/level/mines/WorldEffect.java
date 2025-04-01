package net.minecraft.world.level.mines;

import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.UnlockCondition;
import net.minecraft.world.level.biome.Biome;

public record WorldEffect(
    String key,
    Component name,
    Component description,
    Component unlockHint,
    @Nullable ResourceLocation itemModel,
    List<WorldEffectComponent> components,
    UnlockMode unlockMode,
    List<UnlockCondition> unlockedBy,
    List<WorldEffect> unlockedAfter,
    int requiredUnlockCount,
    Set<WorldEffectSet> inSets,
    Set<WorldEffect> incompatibleWith,
    float experienceModifier,
    int randomWeight,
    RandomizationMode randomizationMode,
    boolean multiplayerOnly,
    Consumer<ServerLevel> onMineEnter,
    Consumer<ServerLevel> onMineLeave,
    Consumer<ServerLevel> onMineTick
) {
    public static final Codec<WorldEffect> CODEC = BuiltInRegistries.WORLD_EFFECT.byNameCodec();
    public static final StreamCodec<RegistryFriendlyByteBuf, WorldEffect> STREAM_CODEC = ByteBufCodecs.registry(Registries.WORLD_EFFECT);

    public boolean isValidWith(Collection<WorldEffect> collection) {
        return collection.stream().noneMatch(worldEffect -> areIncompatible(worldEffect, this));
    }

    public static boolean areIncompatible(WorldEffect worldEffect, WorldEffect worldEffect2) {
        return worldEffect.incompatibleWith.contains(worldEffect2) || worldEffect2.incompatibleWith.contains(worldEffect);
    }

    public boolean canUnlock(ServerLevel serverLevel) {
        return this.canUse(serverLevel)
            && (
                this.requiredUnlockCount == 0
                    || BuiltInRegistries.WORLD_EFFECT.stream().filter(serverLevel::isEffectUnlocked).limit(this.requiredUnlockCount).count()
                        == this.requiredUnlockCount
            );
    }

    public boolean canUse(ServerLevel serverLevel) {
        return this.multiplayerOnly() && serverLevel.theGame().server().isSingleplayer() ? false : this.unlockMode != UnlockMode.NEVER_UNLOCKED;
    }

    public boolean canRandomize(ServerLevel serverLevel) {
        if (this.multiplayerOnly() && serverLevel.theGame().server().isSingleplayer()) {
            return false;
        } else if (this.randomizationMode == RandomizationMode.NEVER) {
            return false;
        } else if (serverLevel.isEffectUnlocked(this)) {
            return true;
        } else {
            return this.randomizationMode == RandomizationMode.WHEN_UNLOCKABLE ? this.canUnlock(serverLevel) : false;
        }
    }

    public static WorldEffect.Builder builder(String string) {
        return new WorldEffect.Builder(string);
    }

    public <T extends WorldEffectComponent> Stream<T> componentsOfType(Class<T> class_) {
        return this.components
            .stream()
            .flatMap(
                worldEffectComponent -> class_.isAssignableFrom(worldEffectComponent.getClass())
                    ? Stream.of(class_.cast(worldEffectComponent))
                    : Stream.of((T[])(new WorldEffectComponent[0]))
            );
    }

    public static class Builder {
        private final String key;
        private Style nameStyle = Style.EMPTY.withColor(ChatFormatting.BLUE);
        @Nullable
        private ResourceLocation itemModel;
        private final List<WorldEffectComponent> components = new ArrayList<>();
        private final List<UnlockCondition> unlockedBy = new ArrayList<>();
        private final List<WorldEffect> unlockedAfter = new ArrayList<>();
        private int requiredUnlockCount;
        private final Set<WorldEffectSet> inSets = new ObjectArraySet<>();
        private float xpModifier = 1.0F;
        private int randomWeight = 100;
        private RandomizationMode randomizationMode = RandomizationMode.WHEN_UNLOCKED;
        private UnlockMode unlockMode = UnlockMode.UNLOCKED_ON_WIN;
        private boolean multiplayerOnly = false;
        private final List<Consumer<ServerLevel>> onMineEnter = new ArrayList<>();
        private final List<Consumer<ServerLevel>> onMineLeave = new ArrayList<>();
        private final List<Consumer<ServerLevel>> onMineTick = new ArrayList<>();
        private final Set<WorldEffect> incompatibleWith = new ObjectArraySet<>();

        public Builder(String string) {
            this.key = string;
        }

        public WorldEffect.Builder withNameStyle(Style style) {
            this.nameStyle = style;
            return this;
        }

        private WorldEffect.Builder withItemModel(ResourceLocation resourceLocation) {
            this.itemModel = resourceLocation;
            return this;
        }

        public WorldEffect.Builder withItemModelOf(Item item) {
            return this.withItemModel(item.components().get(DataComponents.ITEM_MODEL));
        }

        public WorldEffect.Builder withCustomIcon(String string) {
            return this.withItemModel(CustomIcons.register(string));
        }

        public WorldEffect.Builder withRandomizationWeight(int i) {
            this.randomWeight = i;
            return this;
        }

        public WorldEffect.Builder alwaysRandomizable() {
            this.randomizationMode = RandomizationMode.WHEN_UNLOCKABLE;
            return this;
        }

        public WorldEffect.Builder notRandomizable() {
            this.randomWeight = 0;
            this.randomizationMode = RandomizationMode.NEVER;
            return this;
        }

        public WorldEffect.Builder neverUnlocked() {
            this.randomWeight = 0;
            this.randomizationMode = RandomizationMode.NEVER;
            this.unlockMode = UnlockMode.NEVER_UNLOCKED;
            return this;
        }

        public WorldEffect.Builder multiplayerOnly() {
            this.multiplayerOnly = true;
            return this;
        }

        public WorldEffect.Builder addComponent(WorldEffectComponent... worldEffectComponents) {
            this.components.addAll(List.of(worldEffectComponents));
            return this;
        }

        @SafeVarargs
        public final WorldEffect.Builder addBiomes(ResourceKey<Biome>... resourceKeys) {
            for (ResourceKey<Biome> resourceKey : resourceKeys) {
                this.components.add(new WorldGenEffect.AddBiome(resourceKey));
            }

            return this;
        }

        public final WorldEffect.Builder modifyingWorldGen(Consumer<WorldGenBuilder> consumer) {
            this.components.add(consumer::accept);
            return this;
        }

        public WorldEffect.Builder unlockedBy(UnlockCondition... unlockConditions) {
            this.unlockedBy.addAll(List.of(unlockConditions));
            this.unlockMode = UnlockMode.UNLOCKED_BY_CONDITION;
            return this;
        }

        public WorldEffect.Builder unlockedByWinning() {
            this.unlockMode = UnlockMode.UNLOCKED_ON_WIN;
            return this;
        }

        public WorldEffect.Builder unlockedByDefault() {
            this.unlockMode = UnlockMode.ALWAYS_UNLOCKED;
            return this;
        }

        public WorldEffect.Builder xpModifier(float f) {
            this.xpModifier = f;
            return this;
        }

        public WorldEffect.Builder unlockedAfter(WorldEffect... worldEffects) {
            this.unlockedAfter.addAll(List.of(worldEffects));
            return this;
        }

        public WorldEffect.Builder requiresUnlockCount(int i) {
            this.requiredUnlockCount = i;
            return this;
        }

        public WorldEffect.Builder inSet(WorldEffectSet worldEffectSet) {
            this.inSets.add(worldEffectSet);
            return this;
        }

        public WorldEffect.Builder incompatibleWith(WorldEffect... worldEffects) {
            this.incompatibleWith.addAll(List.of(worldEffects));
            return this;
        }

        public WorldEffect.Builder onMineEnter(Consumer<ServerLevel> consumer) {
            this.onMineEnter.add(consumer);
            return this;
        }

        public WorldEffect.Builder onMineLeave(Consumer<ServerLevel> consumer) {
            this.onMineLeave.add(consumer);
            return this;
        }

        public WorldEffect.Builder onPlayerMineEnter(Consumer<ServerPlayer> consumer) {
            this.onMineEnter.add(serverLevel -> serverLevel.players().forEach(consumer));
            return this;
        }

        public WorldEffect.Builder onMineTick(Consumer<ServerLevel> consumer) {
            this.onMineTick.add(consumer);
            return this;
        }

        public WorldEffect register() {
            return Registry.register(BuiltInRegistries.WORLD_EFFECT, ResourceLocation.withDefaultNamespace(this.key), this.build());
        }

        private WorldEffect build() {
            Component component = Component.translatable("world.effect." + this.key + ".name").withStyle(this.nameStyle);
            Component component2 = Component.translatable("world.effect." + this.key + ".description");
            Component component3 = Component.translatable("world.effect." + this.key + ".hint");
            Consumer<ServerLevel> consumer;
            if (this.onMineEnter.isEmpty()) {
                consumer = serverLevel -> {};
            } else {
                List<Consumer<ServerLevel>> list = List.copyOf(this.onMineEnter);
                consumer = serverLevel -> list.forEach(consumerx -> consumerx.accept(serverLevel));
            }

            Consumer<ServerLevel> consumer3;
            if (this.onMineLeave.isEmpty()) {
                consumer3 = serverLevel -> {};
            } else {
                List<Consumer<ServerLevel>> list2 = List.copyOf(this.onMineLeave);
                consumer3 = serverLevel -> list2.forEach(consumerx -> consumerx.accept(serverLevel));
            }

            Consumer<ServerLevel> consumer5;
            if (this.onMineEnter.isEmpty()) {
                consumer5 = serverLevel -> {};
            } else {
                List<Consumer<ServerLevel>> list3 = List.copyOf(this.onMineTick);
                consumer5 = serverLevel -> list3.forEach(consumerx -> consumerx.accept(serverLevel));
            }

            WorldEffect worldEffect = new WorldEffect(
                this.key,
                component,
                component2,
                component3,
                this.itemModel,
                this.components,
                this.unlockMode,
                this.unlockedBy,
                this.unlockedAfter,
                this.requiredUnlockCount,
                this.inSets,
                this.incompatibleWith,
                this.xpModifier,
                this.randomWeight,
                this.randomizationMode,
                this.multiplayerOnly,
                consumer,
                consumer3,
                consumer5
            );
            this.inSets.forEach(worldEffectSet -> worldEffectSet.register(worldEffect));
            return worldEffect;
        }
    }
}

