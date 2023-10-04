package net.minecraft.network.chat;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Encoder;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class HoverEvent {
    public static final Codec<HoverEvent> CODEC;
    private final TypedHoverEvent<?> event;

    public <T> HoverEvent(Action<T> action, T object) {
        this(new TypedHoverEvent(action, object));
    }

    private HoverEvent(TypedHoverEvent<?> typedHoverEvent) {
        this.event = typedHoverEvent;
    }

    public Action<?> getAction() {
        return this.event.action;
    }

    @Nullable
    public <T> T getValue(Action<T> action) {
        return this.event.action == action ? action.cast(this.event.value) : null;
    }

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else {
            return object != null && this.getClass() == object.getClass() ? ((HoverEvent)object).event.equals(this.event) : false;
        }
    }

    public String toString() {
        return this.event.toString();
    }

    public int hashCode() {
        return this.event.hashCode();
    }

    static {
        CODEC = Codec.either(HoverEvent.TypedHoverEvent.CODEC.codec(), HoverEvent.TypedHoverEvent.LEGACY_CODEC.codec()).xmap((either) -> {
            return new HoverEvent((TypedHoverEvent)either.map((typedHoverEvent) -> {
                return typedHoverEvent;
            }, (typedHoverEvent) -> {
                return typedHoverEvent;
            }));
        }, (hoverEvent) -> {
            return Either.left(hoverEvent.event);
        });
    }

    private static record TypedHoverEvent<T>(Action<T> action, T value) {
        public static final MapCodec<TypedHoverEvent<?>> CODEC;
        public static final MapCodec<TypedHoverEvent<?>> LEGACY_CODEC;

        TypedHoverEvent(Action<T> action, T object) {
            this.action = action;
            this.value = object;
        }

        public Action<T> action() {
            return this.action;
        }

        public T value() {
            return this.value;
        }

        static {
            CODEC = HoverEvent.Action.CODEC.dispatchMap("action", TypedHoverEvent::action, (action) -> {
                return action.codec;
            });
            LEGACY_CODEC = HoverEvent.Action.CODEC.dispatchMap("action", TypedHoverEvent::action, (action) -> {
                return action.legacyCodec;
            });
        }
    }

    public static class Action<T> implements StringRepresentable {
        public static final Action<Component> SHOW_TEXT;
        public static final Action<ItemStackInfo> SHOW_ITEM;
        public static final Action<EntityTooltipInfo> SHOW_ENTITY;
        public static final Codec<Action<?>> UNSAFE_CODEC;
        public static final Codec<Action<?>> CODEC;
        private final String name;
        private final boolean allowFromServer;
        final Codec<TypedHoverEvent<T>> codec;
        final Codec<TypedHoverEvent<T>> legacyCodec;

        public Action(String string, boolean bl, Codec<T> codec, Function<Component, DataResult<T>> function) {
            this.name = string;
            this.allowFromServer = bl;
            this.codec = codec.xmap((object) -> {
                return new TypedHoverEvent(this, object);
            }, (typedHoverEvent) -> {
                return typedHoverEvent.value;
            }).fieldOf("contents").codec();
            this.legacyCodec = Codec.of(Encoder.error("Can't encode in legacy format"), ComponentSerialization.CODEC.flatMap(function).map((object) -> {
                return new TypedHoverEvent(this, object);
            }));
        }

        public boolean isAllowedFromServer() {
            return this.allowFromServer;
        }

        public String getSerializedName() {
            return this.name;
        }

        T cast(Object object) {
            return object;
        }

        public String toString() {
            return "<action " + this.name + ">";
        }

        private static DataResult<Action<?>> filterForSerialization(@Nullable Action<?> action) {
            if (action == null) {
                return DataResult.error(() -> {
                    return "Unknown action";
                });
            } else {
                return !action.isAllowedFromServer() ? DataResult.error(() -> {
                    return "Action not allowed: " + action;
                }) : DataResult.success(action, Lifecycle.stable());
            }
        }

        static {
            SHOW_TEXT = new Action("show_text", true, ComponentSerialization.CODEC, DataResult::success);
            SHOW_ITEM = new Action("show_item", true, HoverEvent.ItemStackInfo.CODEC, ItemStackInfo::legacyCreate);
            SHOW_ENTITY = new Action("show_entity", true, HoverEvent.EntityTooltipInfo.CODEC, EntityTooltipInfo::legacyCreate);
            UNSAFE_CODEC = StringRepresentable.fromValues(() -> {
                return new Action[]{SHOW_TEXT, SHOW_ITEM, SHOW_ENTITY};
            });
            CODEC = ExtraCodecs.validate(UNSAFE_CODEC, Action::filterForSerialization);
        }
    }

    public static class ItemStackInfo {
        public static final Codec<ItemStackInfo> FULL_CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(BuiltInRegistries.ITEM.byNameCodec().fieldOf("id").forGetter((itemStackInfo) -> {
                return itemStackInfo.item;
            }), ExtraCodecs.strictOptionalField(Codec.INT, "count", 1).forGetter((itemStackInfo) -> {
                return itemStackInfo.count;
            }), ExtraCodecs.strictOptionalField(TagParser.AS_CODEC, "tag").forGetter((itemStackInfo) -> {
                return itemStackInfo.tag;
            })).apply(instance, (Function3)(ItemStackInfo::new));
        });
        public static final Codec<ItemStackInfo> CODEC;
        private final Item item;
        private final int count;
        private final Optional<CompoundTag> tag;
        @Nullable
        private ItemStack itemStack;

        ItemStackInfo(Item item, int i, @Nullable CompoundTag compoundTag) {
            this(item, i, Optional.ofNullable(compoundTag));
        }

        ItemStackInfo(Item item, int i, Optional<CompoundTag> optional) {
            this.item = item;
            this.count = i;
            this.tag = optional;
        }

        public ItemStackInfo(ItemStack itemStack) {
            this(itemStack.getItem(), itemStack.getCount(), itemStack.getTag() != null ? Optional.of(itemStack.getTag().copy()) : Optional.empty());
        }

        public boolean equals(Object object) {
            if (this == object) {
                return true;
            } else if (object != null && this.getClass() == object.getClass()) {
                ItemStackInfo itemStackInfo = (ItemStackInfo)object;
                return this.count == itemStackInfo.count && this.item.equals(itemStackInfo.item) && this.tag.equals(itemStackInfo.tag);
            } else {
                return false;
            }
        }

        public int hashCode() {
            int i = this.item.hashCode();
            i = 31 * i + this.count;
            i = 31 * i + this.tag.hashCode();
            return i;
        }

        public ItemStack getItemStack() {
            if (this.itemStack == null) {
                this.itemStack = new ItemStack(this.item, this.count);
                Optional var10000 = this.tag;
                ItemStack var10001 = this.itemStack;
                Objects.requireNonNull(var10001);
                var10000.ifPresent(var10001::setTag);
            }

            return this.itemStack;
        }

        private static DataResult<ItemStackInfo> legacyCreate(Component component) {
            try {
                CompoundTag compoundTag = TagParser.parseTag(component.getString());
                return DataResult.success(new ItemStackInfo(ItemStack.of(compoundTag)));
            } catch (CommandSyntaxException var2) {
                return DataResult.error(() -> {
                    return "Failed to parse item tag: " + var2.getMessage();
                });
            }
        }

        static {
            CODEC = Codec.either(BuiltInRegistries.ITEM.byNameCodec(), FULL_CODEC).xmap((either) -> {
                return (ItemStackInfo)either.map((item) -> {
                    return new ItemStackInfo(item, 1, Optional.empty());
                }, (itemStackInfo) -> {
                    return itemStackInfo;
                });
            }, Either::right);
        }
    }

    public static class EntityTooltipInfo {
        public static final Codec<EntityTooltipInfo> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(BuiltInRegistries.ENTITY_TYPE.byNameCodec().fieldOf("type").forGetter((entityTooltipInfo) -> {
                return entityTooltipInfo.type;
            }), UUIDUtil.LENIENT_CODEC.fieldOf("id").forGetter((entityTooltipInfo) -> {
                return entityTooltipInfo.id;
            }), ExtraCodecs.strictOptionalField(ComponentSerialization.CODEC, "name").forGetter((entityTooltipInfo) -> {
                return entityTooltipInfo.name;
            })).apply(instance, (Function3)(EntityTooltipInfo::new));
        });
        public final EntityType<?> type;
        public final UUID id;
        public final Optional<Component> name;
        @Nullable
        private List<Component> linesCache;

        public EntityTooltipInfo(EntityType<?> entityType, UUID uUID, @Nullable Component component) {
            this(entityType, uUID, Optional.ofNullable(component));
        }

        public EntityTooltipInfo(EntityType<?> entityType, UUID uUID, Optional<Component> optional) {
            this.type = entityType;
            this.id = uUID;
            this.name = optional;
        }

        public static DataResult<EntityTooltipInfo> legacyCreate(Component component) {
            try {
                CompoundTag compoundTag = TagParser.parseTag(component.getString());
                Component component2 = Component.Serializer.fromJson(compoundTag.getString("name"));
                EntityType<?> entityType = (EntityType)BuiltInRegistries.ENTITY_TYPE.get(new ResourceLocation(compoundTag.getString("type")));
                UUID uUID = UUID.fromString(compoundTag.getString("id"));
                return DataResult.success(new EntityTooltipInfo(entityType, uUID, component2));
            } catch (Exception var5) {
                return DataResult.error(() -> {
                    return "Failed to parse tooltip: " + var5.getMessage();
                });
            }
        }

        public List<Component> getTooltipLines() {
            if (this.linesCache == null) {
                this.linesCache = new ArrayList();
                Optional var10000 = this.name;
                List var10001 = this.linesCache;
                Objects.requireNonNull(var10001);
                var10000.ifPresent(var10001::add);
                this.linesCache.add(Component.translatable("gui.entity_tooltip.type", this.type.getDescription()));
                this.linesCache.add(Component.literal(this.id.toString()));
            }

            return this.linesCache;
        }

        public boolean equals(Object object) {
            if (this == object) {
                return true;
            } else if (object != null && this.getClass() == object.getClass()) {
                EntityTooltipInfo entityTooltipInfo = (EntityTooltipInfo)object;
                return this.type.equals(entityTooltipInfo.type) && this.id.equals(entityTooltipInfo.id) && this.name.equals(entityTooltipInfo.name);
            } else {
                return false;
            }
        }

        public int hashCode() {
            int i = this.type.hashCode();
            i = 31 * i + this.id.hashCode();
            i = 31 * i + this.name.hashCode();
            return i;
        }
    }
}

