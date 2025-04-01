package net.minecraft.server.players;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.Pair;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.core.ClientAsset;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemExchangeValue;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.UnlockCondition;
import net.minecraft.world.level.mines.CustomIcons;

public record PlayerUnlock(
    String key,
    Optional<Holder<PlayerUnlock>> parent,
    List<Holder<PlayerUnlock>> disables,
    DisplayInfo display,
    Consumer<ServerPlayer> activation,
    Consumer<ServerPlayer> onMineEnter,
    List<UnlockCondition> madeVisibleBy,
    PlayerUnlock.UnlockVisibility defaultVisibility,
    Map<TagKey<Item>, Float> experienceFactorForItemTag,
    Map<Item, Float> experienceFactorForItem,
    int unlockPrice,
    String exclusiveKey
) {
    public static final Codec<Holder<PlayerUnlock>> CODEC = BuiltInRegistries.PLAYER_UNLOCK.holderByNameCodec();

    public static PlayerUnlock.Builder root(String string) {
        return new PlayerUnlock.Builder(
            string, Optional.empty(), Optional.of(new ClientAsset(ResourceLocation.withDefaultNamespace("unlock_backgrounds/" + string)))
        );
    }

    public static PlayerUnlock.Builder child(String string, Holder<PlayerUnlock> holder) {
        return new PlayerUnlock.Builder(string, Optional.of(holder), Optional.empty());
    }

    public static Holder<PlayerUnlock> getRoot(Holder<PlayerUnlock> holder) {
        Holder<PlayerUnlock> holder2 = holder;

        while (true) {
            Optional<Holder<PlayerUnlock>> optional = holder2.value().parent();
            if (optional.isEmpty()) {
                return holder2;
            }

            holder2 = optional.get();
        }
    }

    public static class Builder {
        private final String key;
        private final Optional<Holder<PlayerUnlock>> parent;
        private final DisplayInfo.Builder display;
        private final List<Consumer<ServerPlayer>> activation = new ArrayList<>();
        private final List<Consumer<ServerPlayer>> onMineEnter = new ArrayList<>();
        private final List<UnlockCondition> madeVisibleBy = new ArrayList<>();
        private final List<Holder<PlayerUnlock>> disables = new ArrayList<>();
        private final Map<TagKey<Item>, Float> experienceFactorForItemTag = new HashMap<>();
        private final Map<Item, Float> experienceFactorForItem = new HashMap<>();
        private PlayerUnlock.UnlockVisibility defaultVisibility = PlayerUnlock.UnlockVisibility.VISIBLE;
        int unlockPrice = 1;
        private String exclusiveKey = "";

        public Builder(String string, Optional<Holder<PlayerUnlock>> optional, Optional<ClientAsset> optional2) {
            this.key = string;
            this.parent = optional;
            this.display = new DisplayInfo.Builder()
                .withTitle(Component.translatable("unlocks.unlock." + string + ".name"))
                .withDescription(Component.translatable("unlocks.unlock." + string + ".description"))
                .withHint(Component.translatable("unlocks.unlock." + string + ".hint"))
                .withType(AdvancementType.TASK)
                .withAnnounceChat(true)
                .withHidden(false)
                .withShowToast(false);
            optional2.ifPresent(clientAsset -> this.display.withBackground(clientAsset));
        }

        public PlayerUnlock.Builder withIcon(Supplier<ItemStack> supplier) {
            this.display.withIcon(supplier.get().copy());
            return this;
        }

        public PlayerUnlock.Builder withIcon(Item item) {
            this.display.withIcon(item.getDefaultInstance());
            return this;
        }

        public PlayerUnlock.Builder withCustomIcon(String string) {
            ItemStack itemStack = new ItemStack(Items.STONE);
            itemStack.set(DataComponents.ITEM_MODEL, CustomIcons.register(string));
            this.display.withIcon(itemStack);
            return this;
        }

        public PlayerUnlock.Builder withTitle(Component component) {
            this.display.withTitle(component);
            return this;
        }

        public PlayerUnlock.Builder becomesVisibleWhen(UnlockCondition... unlockConditions) {
            this.madeVisibleBy.addAll(List.of(unlockConditions));
            return this;
        }

        public PlayerUnlock.Builder withVisibility(PlayerUnlock.UnlockVisibility unlockVisibility) {
            this.defaultVisibility = unlockVisibility;
            return this;
        }

        public PlayerUnlock.Builder withPrice(int i) {
            this.unlockPrice = i;
            return this;
        }

        public PlayerUnlock.Builder withExclusiveApplication(String string) {
            this.exclusiveKey = string;
            return this;
        }

        public PlayerUnlock.Builder whenActivated(Consumer<ServerPlayer> consumer) {
            this.activation.add(consumer);
            return this;
        }

        public PlayerUnlock.Builder givesAttributeModifier(Holder<Attribute> holder, double d, AttributeModifier.Operation operation) {
            this.whenActivated(serverPlayer -> {
                AttributeInstance attributeInstance = serverPlayer.getAttribute(holder);
                if (attributeInstance != null) {
                    ResourceLocation resourceLocation = ResourceLocation.withDefaultNamespace("unlock_" + this.key);
                    attributeInstance.removeModifier(resourceLocation);
                    attributeInstance.addPermanentModifier(new AttributeModifier(resourceLocation, d, operation));
                }
            });
            return this;
        }

        public PlayerUnlock.Builder onMineEnter(Consumer<ServerPlayer> consumer) {
            this.onMineEnter.add(consumer);
            return this;
        }

        public PlayerUnlock.Builder givesItemInMine(Item... items) {
            List<Item> list = Arrays.asList(items);
            this.onMineEnter(serverPlayer -> list.forEach(item -> {
                ItemStack itemStack = item.getDefaultInstance();
                itemStack.set(DataComponents.EXCHANGE_VALUE, new ItemExchangeValue(0.0F));
                serverPlayer.addOrDropItem(itemStack);
            }));
            return this;
        }

        public PlayerUnlock.Builder modifyExperienceGainForItem(TagKey<Item> tagKey, float f) {
            this.experienceFactorForItemTag.computeIfPresent(tagKey, (tagKeyx, float_) -> float_ * f);
            this.experienceFactorForItemTag.putIfAbsent(tagKey, f);
            return this;
        }

        public PlayerUnlock.Builder modifyExperienceGainForItem(Item item, float f) {
            this.experienceFactorForItem.computeIfPresent(item, (itemx, float_) -> float_ * f);
            this.experienceFactorForItem.putIfAbsent(item, f);
            return this;
        }

        public PlayerUnlock.Builder givesItemStackInMine(ItemStack... itemStacks) {
            List<ItemStack> list = new ArrayList<>();

            for (ItemStack itemStack : itemStacks) {
                list.add(itemStack.copy());
            }

            this.onMineEnter(serverPlayer -> list.forEach(itemStackx -> {
                itemStackx.set(DataComponents.EXCHANGE_VALUE, new ItemExchangeValue(0.0F));
                serverPlayer.addOrDropItem(itemStackx.copy());
            }));
            return this;
        }

        public PlayerUnlock.Builder givesItemStackInMine(Function<ServerPlayer, ItemStack> function) {
            this.onMineEnter(serverPlayer -> {
                ItemStack itemStack = function.apply(serverPlayer).copy();
                itemStack.set(DataComponents.EXCHANGE_VALUE, new ItemExchangeValue(0.0F));
                serverPlayer.addOrDropItem(itemStack);
            });
            return this;
        }

        @SafeVarargs
        public final PlayerUnlock.Builder givesEnchantedItemInMine(Item item, Pair<ResourceKey<Enchantment>, Integer>... pairs) {
            List<Pair<ResourceKey<Enchantment>, Integer>> list = Arrays.asList(pairs);
            this.onMineEnter(serverPlayer -> {
                ItemStack itemStack = item.getDefaultInstance();
                itemStack.set(DataComponents.EXCHANGE_VALUE, new ItemExchangeValue(0.0F));

                for (Pair<ResourceKey<Enchantment>, Integer> pair : list) {
                    Optional<Holder.Reference<Enchantment>> optional = serverPlayer.serverLevel().registryAccess().get(pair.first());
                    optional.ifPresent(reference -> itemStack.enchant(reference, pair.second()));
                }

                serverPlayer.addOrDropItem(itemStack);
            });
            return this;
        }

        public PlayerUnlock.Builder givesEffectInMine(Holder<MobEffect> holder, int i) {
            return this.givesEffectInMine(holder, i, 0);
        }

        public PlayerUnlock.Builder givesEffectInMine(Holder<MobEffect> holder, int i, int j) {
            MobEffectInstance mobEffectInstance = new MobEffectInstance(holder, i == -1 ? -1 : i * 20, j);
            this.onMineEnter(serverPlayer -> serverPlayer.addEffect(mobEffectInstance, null));
            return this;
        }

        public PlayerUnlock.Builder givesPetInWorld(EntityType<?> entityType) {
            this.whenActivated(serverPlayer -> PetUpgrades.addPet(entityType));
            this.onMineEnter(serverPlayer -> PetUpgrades.getPet(entityType, serverPlayer));
            return this;
        }

        public PlayerUnlock.Builder upgradePet(EntityType<?> entityType, Class<? extends TamableAnimal> class_, Consumer<TamableAnimal> consumer) {
            this.whenActivated(serverPlayer -> PetUpgrades.addUpgrade(entityType, consumer));
            this.onMineEnter(serverPlayer -> PetUpgrades.upgradePet(entityType, class_, serverPlayer));
            return this;
        }

        @SafeVarargs
        public final PlayerUnlock.Builder disablesOtherUnlock(Holder<PlayerUnlock>... holders) {
            this.disables.addAll(List.of(holders));
            return this;
        }

        private PlayerUnlock build() {
            Consumer<ServerPlayer> consumer;
            if (this.activation.isEmpty()) {
                consumer = serverPlayer -> {};
            } else {
                List<Consumer<ServerPlayer>> list = List.copyOf(this.activation);
                consumer = serverPlayer -> list.forEach(consumerx -> consumerx.accept(serverPlayer));
            }

            Consumer<ServerPlayer> consumer3;
            if (this.onMineEnter.isEmpty()) {
                consumer3 = serverPlayer -> {};
            } else {
                List<Consumer<ServerPlayer>> list2 = List.copyOf(this.onMineEnter);
                consumer3 = serverPlayer -> list2.forEach(consumerx -> consumerx.accept(serverPlayer));
            }

            return new PlayerUnlock(
                this.key,
                this.parent,
                this.disables,
                this.display.build(),
                consumer,
                consumer3,
                this.madeVisibleBy,
                this.defaultVisibility,
                this.experienceFactorForItemTag,
                this.experienceFactorForItem,
                this.unlockPrice,
                this.exclusiveKey
            );
        }

        public Holder<PlayerUnlock> register() {
            return Registry.registerForHolder(BuiltInRegistries.PLAYER_UNLOCK, ResourceLocation.withDefaultNamespace(this.key), this.build());
        }
    }

    public enum UnlockVisibility implements StringRepresentable {
        VISIBLE,
        INVISIBLE,
        MYSTERY;

        public static StreamCodec<ByteBuf, PlayerUnlock.UnlockVisibility> STREAM_CODEC = ByteBufCodecs.idMapper(i -> values()[i], Enum::ordinal);

        @Override
        public String getSerializedName() {
            return this.name();
        }
    }
}

