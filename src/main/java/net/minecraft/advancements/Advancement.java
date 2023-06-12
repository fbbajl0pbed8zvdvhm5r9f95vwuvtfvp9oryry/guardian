package net.minecraft.advancements;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.function.Function;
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
import org.apache.commons.lang3.ArrayUtils;

public class Advancement {
    @Nullable
    private final Advancement parent;
    @Nullable
    private final DisplayInfo display;
    private final AdvancementRewards rewards;
    private final ResourceLocation id;
    private final Map<String, Criterion> criteria;
    private final String[][] requirements;
    private final Set<Advancement> children = Sets.newLinkedHashSet();
    private final Component chatComponent;
    private final boolean sendsTelemetryEvent;

    public Advancement(
        ResourceLocation id,
        @Nullable Advancement parent,
        @Nullable DisplayInfo display,
        AdvancementRewards rewards,
        Map<String, Criterion> criteria,
        String[][] requirements,
        boolean sendsTelemetryEvent
    ) {
        this.id = id;
        this.display = display;
        this.criteria = ImmutableMap.copyOf(criteria);
        this.parent = parent;
        this.rewards = rewards;
        this.requirements = requirements;
        this.sendsTelemetryEvent = sendsTelemetryEvent;
        if (parent != null) {
            parent.addChild(this);
        }

        if (display == null) {
            this.chatComponent = Component.literal(id.toString());
        } else {
            Component component = display.getTitle();
            ChatFormatting chatFormatting = display.getFrame().getChatColor();
            Component component2 = ComponentUtils.mergeStyles(component.copy(), Style.EMPTY.withColor(chatFormatting))
                .append("\n")
                .append(display.getDescription());
            Component component3 = component.copy().withStyle(style -> style.withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, component2)));
            this.chatComponent = ComponentUtils.wrapInSquareBrackets(component3).withStyle(chatFormatting);
        }
    }

    /**
     * Deconstructs this advancement into a {@link net.minecraft.advancements.Advancement#Builder}.
     */
    public Advancement.Builder deconstruct() {
        return new Advancement.Builder(
            this.parent == null ? null : this.parent.getId(), this.display, this.rewards, this.criteria, this.requirements, this.sendsTelemetryEvent
        );
    }

    /**
     * @return The parent advancement to display in the advancements screen or {@code null} to signify this is a root advancement.
     */
    @Nullable
    public Advancement getParent() {
        return this.parent;
    }

    public Advancement getRoot() {
        return getRoot(this);
    }

    public static Advancement getRoot(Advancement advancement) {
        Advancement advancement2 = advancement;

        while (true) {
            Advancement advancement3 = advancement2.getParent();
            if (advancement3 == null) {
                return advancement2;
            }

            advancement2 = advancement3;
        }
    }

    /**
     * @return Display information for this advancement, or {@code null} if this advancement is invisible.
     */
    @Nullable
    public DisplayInfo getDisplay() {
        return this.display;
    }

    public boolean sendsTelemetryEvent() {
        return this.sendsTelemetryEvent;
    }

    public AdvancementRewards getRewards() {
        return this.rewards;
    }

    @Override
    public String toString() {
        return "SimpleAdvancement{id="
            + this.getId()
            + ", parent="
            + (this.parent == null ? "null" : this.parent.getId())
            + ", display="
            + this.display
            + ", rewards="
            + this.rewards
            + ", criteria="
            + this.criteria
            + ", requirements="
            + Arrays.deepToString(this.requirements)
            + ", sendsTelemetryEvent="
            + this.sendsTelemetryEvent
            + "}";
    }

    /**
     * @return An iterable through this advancement's children.
     */
    public Iterable<Advancement> getChildren() {
        return this.children;
    }

    /**
     * @return A map of criteria required to complete this advancement. Keys represent the criteria names and values are the {@link net.minecraft.advancements.Criterion} instances.
     */
    public Map<String, Criterion> getCriteria() {
        return this.criteria;
    }

    /**
     * @return How many requirements this advancement has.
     */
    public int getMaxCriteraRequired() {
        return this.requirements.length;
    }

    /**
     * Add the provided {@code child} as a child of this advancement.
     */
    public void addChild(Advancement child) {
        this.children.add(child);
    }

    /**
     * @return The ID of this advancement.
     */
    public ResourceLocation getId() {
        return this.id;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        } else {
            return !(other instanceof Advancement advancement) ? false : this.id.equals(advancement.id);
        }
    }

    @Override
    public int hashCode() {
        return this.id.hashCode();
    }

    public String[][] getRequirements() {
        return this.requirements;
    }

    /**
     * @return The {@link net.minecraft.network.chat.Component} that is shown in the chat message sent after this advancement is completed.
     */
    public Component getChatComponent() {
        return this.chatComponent;
    }

    public static class Builder {
        @Nullable
        private ResourceLocation parentId;
        @Nullable
        private Advancement parent;
        @Nullable
        private DisplayInfo display;
        private AdvancementRewards rewards = AdvancementRewards.EMPTY;
        private Map<String, Criterion> criteria = Maps.newLinkedHashMap();
        @Nullable
        private String[][] requirements;
        private RequirementsStrategy requirementsStrategy = RequirementsStrategy.AND;
        private final boolean sendsTelemetryEvent;

        Builder(
            @Nullable ResourceLocation parentId,
            @Nullable DisplayInfo display,
            AdvancementRewards rewards,
            Map<String, Criterion> criteria,
            String[][] requirements,
            boolean sendsTelemetryEvent
        ) {
            this.parentId = parentId;
            this.display = display;
            this.rewards = rewards;
            this.criteria = criteria;
            this.requirements = requirements;
            this.sendsTelemetryEvent = sendsTelemetryEvent;
        }

        private Builder(boolean sendsTelemetryEvent) {
            this.sendsTelemetryEvent = sendsTelemetryEvent;
        }

        public static Advancement.Builder advancement() {
            return new Advancement.Builder(true);
        }

        public static Advancement.Builder recipeAdvancement() {
            return new Advancement.Builder(false);
        }

        public Advancement.Builder parent(Advancement parent) {
            this.parent = parent;
            return this;
        }

        public Advancement.Builder parent(ResourceLocation parentId) {
            this.parentId = parentId;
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
            this.display = display;
            return this;
        }

        public Advancement.Builder rewards(AdvancementRewards.Builder rewardsBuilder) {
            return this.rewards(rewardsBuilder.build());
        }

        public Advancement.Builder rewards(AdvancementRewards rewards) {
            this.rewards = rewards;
            return this;
        }

        public Advancement.Builder addCriterion(String key, CriterionTriggerInstance criterion) {
            return this.addCriterion(key, new Criterion(criterion));
        }

        public Advancement.Builder addCriterion(String key, Criterion criterion) {
            if (this.criteria.containsKey(key)) {
                throw new IllegalArgumentException("Duplicate criterion " + key);
            }

            this.criteria.put(key, criterion);
            return this;
        }

        public Advancement.Builder requirements(RequirementsStrategy strategy) {
            this.requirementsStrategy = strategy;
            return this;
        }

        public Advancement.Builder requirements(String[][] requirements) {
            this.requirements = requirements;
            return this;
        }

        /**
         * Tries to resolve the parent of this advancement, if possible. Returns {@code true} on success.
         */
        public boolean canBuild(Function<ResourceLocation, Advancement> parentLookup) {
            if (this.parentId == null) {
                return true;
            }

            if (this.parent == null) {
                this.parent = parentLookup.apply(this.parentId);
            }

            return this.parent != null;
        }

        public Advancement build(ResourceLocation id) {
            if (!this.canBuild(parentId -> null)) {
                throw new IllegalStateException("Tried to build incomplete advancement!");
            }

            if (this.requirements == null) {
                this.requirements = this.requirementsStrategy.createRequirements(this.criteria.keySet());
            }

            return new Advancement(id, this.parent, this.display, this.rewards, this.criteria, this.requirements, this.sendsTelemetryEvent);
        }

        public Advancement save(Consumer<Advancement> consumer, String id) {
            Advancement advancement = this.build(new ResourceLocation(id));
            consumer.accept(advancement);
            return advancement;
        }

        public JsonObject serializeToJson() {
            if (this.requirements == null) {
                this.requirements = this.requirementsStrategy.createRequirements(this.criteria.keySet());
            }

            JsonObject jsonObject = new JsonObject();
            if (this.parent != null) {
                jsonObject.addProperty("parent", this.parent.getId().toString());
            } else if (this.parentId != null) {
                jsonObject.addProperty("parent", this.parentId.toString());
            }

            if (this.display != null) {
                jsonObject.add("display", this.display.serializeToJson());
            }

            jsonObject.add("rewards", this.rewards.serializeToJson());
            JsonObject jsonObject2 = new JsonObject();

            for (Entry<String, Criterion> entry : this.criteria.entrySet()) {
                jsonObject2.add(entry.getKey(), entry.getValue().serializeToJson());
            }

            jsonObject.add("criteria", jsonObject2);
            JsonArray jsonArray = new JsonArray();

            for (String[] strings : this.requirements) {
                JsonArray jsonArray2 = new JsonArray();

                for (String string : strings) {
                    jsonArray2.add(string);
                }

                jsonArray.add(jsonArray2);
            }

            jsonObject.add("requirements", jsonArray);
            jsonObject.addProperty("sends_telemetry_event", this.sendsTelemetryEvent);
            return jsonObject;
        }

        public void serializeToNetwork(FriendlyByteBuf buffer) {
            if (this.requirements == null) {
                this.requirements = this.requirementsStrategy.createRequirements(this.criteria.keySet());
            }

            buffer.writeNullable(this.parentId, FriendlyByteBuf::writeResourceLocation);
            buffer.writeNullable(this.display, (friendlyByteBuf, displayInfo) -> displayInfo.serializeToNetwork(friendlyByteBuf));
            Criterion.serializeToNetwork(this.criteria, buffer);
            buffer.writeVarInt(this.requirements.length);

            for (String[] strings : this.requirements) {
                buffer.writeVarInt(strings.length);

                for (String string : strings) {
                    buffer.writeUtf(string);
                }
            }

            buffer.writeBoolean(this.sendsTelemetryEvent);
        }

        @Override
        public String toString() {
            return "Task Advancement{parentId="
                + this.parentId
                + ", display="
                + this.display
                + ", rewards="
                + this.rewards
                + ", criteria="
                + this.criteria
                + ", requirements="
                + Arrays.deepToString(this.requirements)
                + ", sends_telemetry_event="
                + this.sendsTelemetryEvent
                + "}";
        }

        public static Advancement.Builder fromJson(JsonObject json, DeserializationContext context) {
            ResourceLocation resourceLocation = json.has("parent") ? new ResourceLocation(GsonHelper.getAsString(json, "parent")) : null;
            DisplayInfo displayInfo = json.has("display") ? DisplayInfo.fromJson(GsonHelper.getAsJsonObject(json, "display")) : null;
            AdvancementRewards advancementRewards = json.has("rewards")
                ? AdvancementRewards.deserialize(GsonHelper.getAsJsonObject(json, "rewards"))
                : AdvancementRewards.EMPTY;
            Map<String, Criterion> map = Criterion.criteriaFromJson(GsonHelper.getAsJsonObject(json, "criteria"), context);
            if (map.isEmpty()) {
                throw new JsonSyntaxException("Advancement criteria cannot be empty");
            }

            JsonArray jsonArray = GsonHelper.getAsJsonArray(json, "requirements", new JsonArray());
            String[][] strings = new String[jsonArray.size()][];

            for (int i = 0; i < jsonArray.size(); i++) {
                JsonArray jsonArray2 = GsonHelper.convertToJsonArray(jsonArray.get(i), "requirements[" + i + "]");
                strings[i] = new String[jsonArray2.size()];

                for (int j = 0; j < jsonArray2.size(); j++) {
                    strings[i][j] = GsonHelper.convertToString(jsonArray2.get(j), "requirements[" + i + "][" + j + "]");
                }
            }

            if (strings.length == 0) {
                strings = new String[map.size()][];
                int k = 0;

                for (String string : map.keySet()) {
                    strings[k++] = new String[]{string};
                }
            }

            for (String[] strings2 : strings) {
                if (strings2.length == 0 && map.isEmpty()) {
                    throw new JsonSyntaxException("Requirement entry cannot be empty");
                }

                for (String string2 : strings2) {
                    if (!map.containsKey(string2)) {
                        throw new JsonSyntaxException("Unknown required criterion '" + string2 + "'");
                    }
                }
            }

            for (String string3 : map.keySet()) {
                boolean bl = false;

                for (String[] strings3 : strings) {
                    if (ArrayUtils.contains(strings3, string3)) {
                        bl = true;
                        break;
                    }
                }

                if (!bl) {
                    throw new JsonSyntaxException(
                        "Criterion '" + string3 + "' isn't a requirement for completion. This isn't supported behaviour, all criteria must be required."
                    );
                }
            }

            boolean bl2 = GsonHelper.getAsBoolean(json, "sends_telemetry_event", false);
            return new Advancement.Builder(resourceLocation, displayInfo, advancementRewards, map, strings, bl2);
        }

        public static Advancement.Builder fromNetwork(FriendlyByteBuf buffer) {
            ResourceLocation resourceLocation = buffer.readNullable(FriendlyByteBuf::readResourceLocation);
            DisplayInfo displayInfo = buffer.readNullable(DisplayInfo::fromNetwork);
            Map<String, Criterion> map = Criterion.criteriaFromNetwork(buffer);
            String[][] strings = new String[buffer.readVarInt()][];

            for (int i = 0; i < strings.length; i++) {
                strings[i] = new String[buffer.readVarInt()];

                for (int j = 0; j < strings[i].length; j++) {
                    strings[i][j] = buffer.readUtf();
                }
            }

            boolean bl = buffer.readBoolean();
            return new Advancement.Builder(resourceLocation, displayInfo, AdvancementRewards.EMPTY, map, strings, bl);
        }

        public Map<String, Criterion> getCriteria() {
            return this.criteria;
        }
    }
}

