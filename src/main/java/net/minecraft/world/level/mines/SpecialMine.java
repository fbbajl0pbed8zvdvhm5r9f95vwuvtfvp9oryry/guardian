package net.minecraft.world.level.mines;

import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.MineCraftingMenu;
import net.minecraft.world.level.UnlockCondition;

public record SpecialMine(
    String key,
    Component name,
    Component description,
    List<WorldEffect> requiredEffects,
    List<List<WorldEffect>> randomEffects,
    List<UnlockCondition> unlockedBy,
    List<SpecialMine> unlockedAfter,
    int extraRandom
) {
    public static final Codec<SpecialMine> CODEC = BuiltInRegistries.SPECIAL_MINE.byNameCodec();
    public static final StreamCodec<RegistryFriendlyByteBuf, SpecialMine> STREAM_CODEC = ByteBufCodecs.registry(Registries.SPECIAL_MINE);

    public static SpecialMine.Builder builder(String string) {
        return new SpecialMine.Builder(string);
    }

    public List<WorldEffect> instantiate(ServerLevel serverLevel) {
        RandomSource randomSource = serverLevel.getRandom();
        List<WorldEffect> list = new ArrayList<>(this.requiredEffects);

        for (List<WorldEffect> list2 : this.randomEffects) {
            ArrayList<WorldEffect> arrayList = new ArrayList<>(list2);
            WorldEffect worldEffect = null;

            while (worldEffect == null && !arrayList.isEmpty()) {
                worldEffect = Util.getRandom(arrayList, randomSource);
                if (!worldEffect.isValidWith(list)) {
                    arrayList.remove(worldEffect);
                    worldEffect = null;
                }
            }

            if (worldEffect != null) {
                list.add(worldEffect);
            }
        }

        for (int i = 0; i < this.extraRandom; i++) {
            MineCraftingMenu.getRandomEffect(serverLevel, list, Set.of()).ifPresent(list::add);
        }

        return list;
    }

    public static class Builder {
        private final String key;
        private Style nameStyle = Style.EMPTY.withColor(ChatFormatting.BLUE);
        private final List<WorldEffect> requiredEffects = new ArrayList<>();
        private final List<List<WorldEffect>> randomEffects = new ArrayList<>();
        private final List<UnlockCondition> unlockedBy = new ArrayList<>();
        private final List<SpecialMine> unlockedAfter = new ArrayList<>();
        private int extraRandom = 0;

        public Builder(String string) {
            this.key = string;
        }

        public SpecialMine.Builder withNameStyle(Style style) {
            this.nameStyle = style;
            return this;
        }

        public SpecialMine.Builder withRequiredEffects(WorldEffect... worldEffects) {
            this.requiredEffects.addAll(List.of(worldEffects));
            return this;
        }

        public SpecialMine.Builder withOneOf(WorldEffect... worldEffects) {
            this.randomEffects.add(List.of(worldEffects));
            return this;
        }

        public SpecialMine.Builder withOneOf(WorldEffectSet worldEffectSet) {
            this.randomEffects.add(worldEffectSet.effects());
            return this;
        }

        public SpecialMine.Builder withRandomEffects(int i) {
            this.extraRandom = i;
            return this;
        }

        public SpecialMine.Builder addUnlockedBy(UnlockCondition... unlockConditions) {
            this.unlockedBy.addAll(List.of(unlockConditions));
            return this;
        }

        public SpecialMine.Builder unlockedAfter(SpecialMine... specialMines) {
            this.unlockedAfter.addAll(List.of(specialMines));
            return this;
        }

        public SpecialMine register() {
            SpecialMine specialMine = this.build();
            if (specialMine.unlockedBy.isEmpty()) {
                if (!this.unlockedAfter.isEmpty()) {
                    throw new IllegalStateException("Missing unlock condition for special mine " + this.key);
                }

                SpecialMines.DEFAULT_UNLOCKED.add(specialMine);
            }

            return Registry.register(BuiltInRegistries.SPECIAL_MINE, specialMine.key, specialMine);
        }

        private SpecialMine build() {
            Component component = Component.translatable("mine." + this.key + ".name").withStyle(this.nameStyle);
            Component component2 = Component.translatable("mine." + this.key + ".description");
            return new SpecialMine(
                this.key, component, component2, this.requiredEffects, this.randomEffects, this.unlockedBy, this.unlockedAfter, this.extraRandom
            );
        }
    }
}

