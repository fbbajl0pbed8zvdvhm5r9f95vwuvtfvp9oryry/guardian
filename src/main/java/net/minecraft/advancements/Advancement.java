package net.minecraft.advancements;

import com.google.common.collect.ImmutableMap;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public record Advancement(
    Optional<ResourceLocation> parent,
    Optional<DisplayInfo> display,
    AdvancementRewards rewards,
    Map<String, Criterion<?>> criteria,
    AdvancementRequirements requirements,
    boolean sendsTelemetryEvent,
    Optional<Component> name
) {
    public Advancement(
        Optional<ResourceLocation> parent,
        Optional<DisplayInfo> display,
        AdvancementRewards rewards,
        Map<String, Criterion<?>> criteria,
        AdvancementRequirements requirements,
        boolean sendsTelemetryEvent
    ) {
        this(parent, display, rewards, Map.copyOf(criteria), requirements, sendsTelemetryEvent, display.map(Advancement::decorateName));
    }

    private static Component decorateName(DisplayInfo display) {
        Component component = display.getTitle();
        ChatFormatting chatFormatting = display.getFrame().getChatColor();
        Component component2 = ComponentUtils.mergeStyles(component.copy(), Style.EMPTY.withColor(chatFormatting))
            .append("\n")
            .append(display.getDescription());
        Component component3 = component.copy().withStyle(style -> style.withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, component2)));
        return ComponentUtils.wrapInSquareBrackets(component3).withStyle(chatFormatting);
    }

    public static Component name(AdvancementHolder advancement) {
        return advancement.value().name().orElseGet(() -> Component.literal(advancement.id().toString()));
    }

    public JsonObject serializeToJson() {
        JsonObject jsonObject = new JsonObject();
        this.parent.ifPresent(resourceLocation -> jsonObject.addProperty("parent", resourceLocation.toString()));
        this.display.ifPresent(displayInfo -> jsonObject.add("display", displayInfo.serializeToJson()));
        jsonObject.add("rewards", this.rewards.serializeToJson());
        JsonObject jsonObject2 = new JsonObject();

        for (Entry<String, Criterion<?>> entry : this.criteria.entrySet()) {
            jsonObject2.add(entry.getKey(), entry.getValue().serializeToJson());
        }

        jsonObject.add("criteria", jsonObject2);
        jsonObject.add("requirements", this.requirements.toJson());
        jsonObject.addProperty("sends_telemetry_event", this.sendsTelemetryEvent);
        return jsonObject;
    }

    public static Advancement fromJson(JsonObject json, DeserializationContext deserializationContext) {
        Optional<ResourceLocation> optional = json.has("parent") ? Optional.of(new ResourceLocation(GsonHelper.getAsString(json, "parent"))) : Optional.empty();
        Optional<DisplayInfo> optional2 = json.has("display")
            ? Optional.of(DisplayInfo.fromJson(GsonHelper.getAsJsonObject(json, "display")))
            : Optional.empty();
        AdvancementRewards advancementRewards = json.has("rewards")
            ? AdvancementRewards.deserialize(GsonHelper.getAsJsonObject(json, "rewards"))
            : AdvancementRewards.EMPTY;
        Map<String, Criterion<?>> map = Criterion.criteriaFromJson(GsonHelper.getAsJsonObject(json, "criteria"), deserializationContext);
        if (map.isEmpty()) {
            throw new JsonSyntaxException("Advancement criteria cannot be empty");
        }

        JsonArray jsonArray = GsonHelper.getAsJsonArray(json, "requirements", new JsonArray());
        AdvancementRequirements advancementRequirements;
        if (jsonArray.isEmpty()) {
            advancementRequirements = AdvancementRequirements.allOf(map.keySet());
        } else {
            advancementRequirements = AdvancementRequirements.fromJson(jsonArray, map.keySet());
        }

        boolean bl = GsonHelper.getAsBoolean(json, "sends_telemetry_event", false);
        return new Advancement(optional, optional2, advancementRewards, map, advancementRequirements, bl);
    }

    public void write(FriendlyByteBuf buffer) {
        buffer.writeOptional(this.parent, FriendlyByteBuf::writeResourceLocation);
        buffer.writeOptional(this.display, (friendlyByteBuf, displayInfo) -> displayInfo.serializeToNetwork(friendlyByteBuf));
        this.requirements.write(buffer);
        buffer.writeBoolean(this.sendsTelemetryEvent);
    }

    public static Advancement read(FriendlyByteBuf buffer) {
        return new Advancement(
            buffer.readOptional(FriendlyByteBuf::readResourceLocation),
            buffer.readOptional(DisplayInfo::fromNetwork),
            AdvancementRewards.EMPTY,
            Map.of(),
            new AdvancementRequirements(buffer),
            buffer.readBoolean()
        );
    }

    public boolean isRoot() {
        return this.parent.isEmpty();
    }

    public static class Builder {
        private Optional<ResourceLocation> parent = Optional.empty();
        private Optional<DisplayInfo> display = Optional.empty();
        private AdvancementRewards rewards = AdvancementRewards.EMPTY;
        private final ImmutableMap.Builder<String, Criterion<?>> criteria = ImmutableMap.builder();
        private Optional<AdvancementRequirements> requirements = Optional.empty();
        private AdvancementRequirements.Strategy requirementsStrategy = AdvancementRequirements.Strategy.AND;
        private boolean sendsTelemetryEvent;

        public static Advancement.Builder advancement() {
            return new Advancement.Builder().sendsTelemetryEvent();
        }

        public static Advancement.Builder recipeAdvancement() {
            return new Advancement.Builder();
        }

        public Advancement.Builder parent(AdvancementHolder parent) {
            this.parent = Optional.of(parent.id());
            return this;
        }

        @Deprecated(forRemoval = true)
        public Advancement.Builder parent(ResourceLocation parentId) {
            this.parent = Optional.of(parentId);
            return this;
        }

        public Advancement.Builder display(
            ItemStack stack,
            Component title,
            Component description,
            @Nullable ResourceLocation background,
            FrameType frame,
            boolean showToast,
            boolean announceToChat,
            boolean hidden
        ) {
            return this.display(new DisplayInfo(stack, title, description, background, frame, showToast, announceToChat, hidden));
        }

        public Advancement.Builder display(
            ItemLike item,
            Component title,
            Component description,
            @Nullable ResourceLocation background,
            FrameType frame,
            boolean showToast,
            boolean announceToChat,
            boolean hidden
        ) {
            return this.display(new DisplayInfo(new ItemStack(item.asItem()), title, description, background, frame, showToast, announceToChat, hidden));
        }

        public Advancement.Builder display(DisplayInfo display) {
            this.display = Optional.of(display);
            return this;
        }

        public Advancement.Builder rewards(AdvancementRewards.Builder rewardsBuilder) {
            return this.rewards(rewardsBuilder.build());
        }

        public Advancement.Builder rewards(AdvancementRewards rewards) {
            this.rewards = rewards;
            return this;
        }

        public Advancement.Builder addCriterion(String key, Criterion<?> criterion) {
            this.criteria.put(key, criterion);
            return this;
        }

        public Advancement.Builder requirements(AdvancementRequirements.Strategy requirementsStrategy) {
            this.requirementsStrategy = requirementsStrategy;
            return this;
        }

        public Advancement.Builder requirements(AdvancementRequirements requirements) {
            this.requirements = Optional.of(requirements);
            return this;
        }

        public Advancement.Builder sendsTelemetryEvent() {
            this.sendsTelemetryEvent = true;
            return this;
        }

        public AdvancementHolder build(ResourceLocation id) {
            Map<String, Criterion<?>> map = this.criteria.buildOrThrow();
            AdvancementRequirements advancementRequirements = this.requirements.orElseGet(() -> this.requirementsStrategy.create(map.keySet()));
            return new AdvancementHolder(id, new Advancement(this.parent, this.display, this.rewards, map, advancementRequirements, this.sendsTelemetryEvent));
        }

        public AdvancementHolder save(Consumer<AdvancementHolder> output, String id) {
            AdvancementHolder advancementHolder = this.build(new ResourceLocation(id));
            output.accept(advancementHolder);
            return advancementHolder;
        }
    }
}

