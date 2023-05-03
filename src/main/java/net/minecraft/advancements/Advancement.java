package net.minecraft.advancements;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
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

    public Advancement(ResourceLocation resourceLocation, @Nullable Advancement advancement, @Nullable DisplayInfo displayInfo, AdvancementRewards advancementRewards, Map<String, Criterion> map, String[][] strings, boolean bl) {
        this.id = resourceLocation;
        this.display = displayInfo;
        this.criteria = ImmutableMap.copyOf(map);
        this.parent = advancement;
        this.rewards = advancementRewards;
        this.requirements = strings;
        this.sendsTelemetryEvent = bl;
        if (advancement != null) {
            advancement.addChild(this);
        }

        if (displayInfo == null) {
            this.chatComponent = Component.literal(resourceLocation.toString());
        } else {
            Component component = displayInfo.getTitle();
            ChatFormatting chatFormatting = displayInfo.getFrame().getChatColor();
            Component component2 = ComponentUtils.mergeStyles(component.copy(), Style.EMPTY.withColor(chatFormatting)).append("\n").append(displayInfo.getDescription());
            Component component3 = component.copy().withStyle((style) -> {
                return style.withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, component2));
            });
            this.chatComponent = ComponentUtils.wrapInSquareBrackets(component3).withStyle(chatFormatting);
        }

    }

    public Builder deconstruct() {
        return new Builder(this.parent == null ? null : this.parent.getId(), this.display, this.rewards, this.criteria, this.requirements, this.sendsTelemetryEvent);
    }

    @Nullable
    public Advancement getParent() {
        return this.parent;
    }

    public Advancement getRoot() {
        return getRoot(this);
    }

    public static Advancement getRoot(Advancement advancement) {
        Advancement advancement2 = advancement;

        while(true) {
            Advancement advancement3 = advancement2.getParent();
            if (advancement3 == null) {
                return advancement2;
            }

            advancement2 = advancement3;
        }
    }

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

    public String toString() {
        ResourceLocation var10000 = this.getId();
        return "SimpleAdvancement{id=" + var10000 + ", parent=" + (this.parent == null ? "null" : this.parent.getId()) + ", display=" + this.display + ", rewards=" + this.rewards + ", criteria=" + this.criteria + ", requirements=" + Arrays.deepToString(this.requirements) + ", sendsTelemetryEvent=" + this.sendsTelemetryEvent + "}";
    }

    public Iterable<Advancement> getChildren() {
        return this.children;
    }

    public Map<String, Criterion> getCriteria() {
        return this.criteria;
    }

    public int getMaxCriteraRequired() {
        return this.requirements.length;
    }

    public void addChild(Advancement advancement) {
        this.children.add(advancement);
    }

    public ResourceLocation getId() {
        return this.id;
    }

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (!(object instanceof Advancement)) {
            return false;
        } else {
            Advancement advancement = (Advancement)object;
            return this.id.equals(advancement.id);
        }
    }

    public int hashCode() {
        return this.id.hashCode();
    }

    public String[][] getRequirements() {
        return this.requirements;
    }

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
        private AdvancementRewards rewards;
        private Map<String, Criterion> criteria;
        @Nullable
        private String[][] requirements;
        private RequirementsStrategy requirementsStrategy;
        private final boolean sendsTelemetryEvent;

        Builder(@Nullable ResourceLocation resourceLocation, @Nullable DisplayInfo displayInfo, AdvancementRewards advancementRewards, Map<String, Criterion> map, String[][] strings, boolean bl) {
            this.rewards = AdvancementRewards.EMPTY;
            this.criteria = Maps.newLinkedHashMap();
            this.requirementsStrategy = RequirementsStrategy.AND;
            this.parentId = resourceLocation;
            this.display = displayInfo;
            this.rewards = advancementRewards;
            this.criteria = map;
            this.requirements = strings;
            this.sendsTelemetryEvent = bl;
        }

        private Builder(boolean bl) {
            this.rewards = AdvancementRewards.EMPTY;
            this.criteria = Maps.newLinkedHashMap();
            this.requirementsStrategy = RequirementsStrategy.AND;
            this.sendsTelemetryEvent = bl;
        }

        public static Builder advancement() {
            return new Builder(true);
        }

        public static Builder recipeAdvancement() {
            return new Builder(false);
        }

        public Builder parent(Advancement advancement) {
            this.parent = advancement;
            return this;
        }

        public Builder parent(ResourceLocation resourceLocation) {
            this.parentId = resourceLocation;
            return this;
        }

        public Builder display(ItemStack itemStack, Component component, Component component2, @Nullable ResourceLocation resourceLocation, FrameType frameType, boolean bl, boolean bl2, boolean bl3) {
            return this.display(new DisplayInfo(itemStack, component, component2, resourceLocation, frameType, bl, bl2, bl3));
        }

        public Builder display(ItemLike itemLike, Component component, Component component2, @Nullable ResourceLocation resourceLocation, FrameType frameType, boolean bl, boolean bl2, boolean bl3) {
            return this.display(new DisplayInfo(new ItemStack(itemLike.asItem()), component, component2, resourceLocation, frameType, bl, bl2, bl3));
        }

        public Builder display(DisplayInfo displayInfo) {
            this.display = displayInfo;
            return this;
        }

        public Builder rewards(AdvancementRewards.Builder builder) {
            return this.rewards(builder.build());
        }

        public Builder rewards(AdvancementRewards advancementRewards) {
            this.rewards = advancementRewards;
            return this;
        }

        public Builder addCriterion(String string, CriterionTriggerInstance criterionTriggerInstance) {
            return this.addCriterion(string, new Criterion(criterionTriggerInstance));
        }

        public Builder addCriterion(String string, Criterion criterion) {
            if (this.criteria.containsKey(string)) {
                throw new IllegalArgumentException("Duplicate criterion " + string);
            } else {
                this.criteria.put(string, criterion);
                return this;
            }
        }

        public Builder requirements(RequirementsStrategy requirementsStrategy) {
            this.requirementsStrategy = requirementsStrategy;
            return this;
        }

        public Builder requirements(String[][] strings) {
            this.requirements = strings;
            return this;
        }

        public boolean canBuild(Function<ResourceLocation, Advancement> function) {
            if (this.parentId == null) {
                return true;
            } else {
                if (this.parent == null) {
                    this.parent = (Advancement)function.apply(this.parentId);
                }

                return this.parent != null;
            }
        }

        public Advancement build(ResourceLocation resourceLocation) {
            if (!this.canBuild((resourceLocationx) -> {
                return null;
            })) {
                throw new IllegalStateException("Tried to build incomplete advancement!");
            } else {
                if (this.requirements == null) {
                    this.requirements = this.requirementsStrategy.createRequirements(this.criteria.keySet());
                }

                return new Advancement(resourceLocation, this.parent, this.display, this.rewards, this.criteria, this.requirements, this.sendsTelemetryEvent);
            }
        }

        public Advancement save(Consumer<Advancement> consumer, String string) {
            Advancement advancement = this.build(new ResourceLocation(string));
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
            Iterator var3 = this.criteria.entrySet().iterator();

            while(var3.hasNext()) {
                Map.Entry<String, Criterion> entry = (Map.Entry)var3.next();
                jsonObject2.add((String)entry.getKey(), ((Criterion)entry.getValue()).serializeToJson());
            }

            jsonObject.add("criteria", jsonObject2);
            JsonArray jsonArray = new JsonArray();
            String[][] var14 = this.requirements;
            int var5 = var14.length;

            for(int var6 = 0; var6 < var5; ++var6) {
                String[] strings = var14[var6];
                JsonArray jsonArray2 = new JsonArray();
                String[] var9 = strings;
                int var10 = strings.length;

                for(int var11 = 0; var11 < var10; ++var11) {
                    String string = var9[var11];
                    jsonArray2.add(string);
                }

                jsonArray.add((JsonElement)jsonArray2);
            }

            jsonObject.add("requirements", jsonArray);
            jsonObject.addProperty("sends_telemetry_event", this.sendsTelemetryEvent);
            return jsonObject;
        }

        public void serializeToNetwork(FriendlyByteBuf friendlyByteBuf) {
            if (this.requirements == null) {
                this.requirements = this.requirementsStrategy.createRequirements(this.criteria.keySet());
            }

            friendlyByteBuf.writeNullable(this.parentId, FriendlyByteBuf::writeResourceLocation);
            friendlyByteBuf.writeNullable(this.display, (friendlyByteBufx, displayInfo) -> {
                displayInfo.serializeToNetwork(friendlyByteBufx);
            });
            Criterion.serializeToNetwork(this.criteria, friendlyByteBuf);
            friendlyByteBuf.writeVarInt(this.requirements.length);
            String[][] var2 = this.requirements;
            int var3 = var2.length;

            for(int var4 = 0; var4 < var3; ++var4) {
                String[] strings = var2[var4];
                friendlyByteBuf.writeVarInt(strings.length);
                String[] var6 = strings;
                int var7 = strings.length;

                for(int var8 = 0; var8 < var7; ++var8) {
                    String string = var6[var8];
                    friendlyByteBuf.writeUtf(string);
                }
            }

            friendlyByteBuf.writeBoolean(this.sendsTelemetryEvent);
        }

        public String toString() {
            ResourceLocation var10000 = this.parentId;
            return "Task Advancement{parentId=" + var10000 + ", display=" + this.display + ", rewards=" + this.rewards + ", criteria=" + this.criteria + ", requirements=" + Arrays.deepToString(this.requirements) + ", sends_telemetry_event=" + this.sendsTelemetryEvent + "}";
        }

        public static Builder fromJson(JsonObject jsonObject, DeserializationContext deserializationContext) {
            ResourceLocation resourceLocation = jsonObject.has("parent") ? new ResourceLocation(GsonHelper.getAsString(jsonObject, "parent")) : null;
            DisplayInfo displayInfo = jsonObject.has("display") ? DisplayInfo.fromJson(GsonHelper.getAsJsonObject(jsonObject, "display")) : null;
            AdvancementRewards advancementRewards = jsonObject.has("rewards") ? AdvancementRewards.deserialize(GsonHelper.getAsJsonObject(jsonObject, "rewards")) : AdvancementRewards.EMPTY;
            Map<String, Criterion> map = Criterion.criteriaFromJson(GsonHelper.getAsJsonObject(jsonObject, "criteria"), deserializationContext);
            if (map.isEmpty()) {
                throw new JsonSyntaxException("Advancement criteria cannot be empty");
            } else {
                JsonArray jsonArray = GsonHelper.getAsJsonArray(jsonObject, "requirements", new JsonArray());
                String[][] strings = new String[jsonArray.size()][];

                int i;
                int j;
                for(i = 0; i < jsonArray.size(); ++i) {
                    JsonArray jsonArray2 = GsonHelper.convertToJsonArray(jsonArray.get(i), "requirements[" + i + "]");
                    strings[i] = new String[jsonArray2.size()];

                    for(j = 0; j < jsonArray2.size(); ++j) {
                        strings[i][j] = GsonHelper.convertToString(jsonArray2.get(j), "requirements[" + i + "][" + j + "]");
                    }
                }

                if (strings.length == 0) {
                    strings = new String[map.size()][];
                    i = 0;

                    String string;
                    for(Iterator var16 = map.keySet().iterator(); var16.hasNext(); strings[i++] = new String[]{string}) {
                        string = (String)var16.next();
                    }
                }

                String[][] var17 = strings;
                int var18 = strings.length;

                int var13;
                for(j = 0; j < var18; ++j) {
                    String[] strings2 = var17[j];
                    if (strings2.length == 0 && map.isEmpty()) {
                        throw new JsonSyntaxException("Requirement entry cannot be empty");
                    }

                    String[] var12 = strings2;
                    var13 = strings2.length;

                    for(int var14 = 0; var14 < var13; ++var14) {
                        String string2 = var12[var14];
                        if (!map.containsKey(string2)) {
                            throw new JsonSyntaxException("Unknown required criterion '" + string2 + "'");
                        }
                    }
                }

                Iterator var19 = map.keySet().iterator();

                String string3;
                boolean bl;
                do {
                    if (!var19.hasNext()) {
                        boolean bl2 = GsonHelper.getAsBoolean(jsonObject, "sends_telemetry_event", false);
                        return new Builder(resourceLocation, displayInfo, advancementRewards, map, strings, bl2);
                    }

                    string3 = (String)var19.next();
                    bl = false;
                    String[][] var23 = strings;
                    int var25 = strings.length;

                    for(var13 = 0; var13 < var25; ++var13) {
                        String[] strings3 = var23[var13];
                        if (ArrayUtils.contains(strings3, string3)) {
                            bl = true;
                            break;
                        }
                    }
                } while(bl);

                throw new JsonSyntaxException("Criterion '" + string3 + "' isn't a requirement for completion. This isn't supported behaviour, all criteria must be required.");
            }
        }

        public static Builder fromNetwork(FriendlyByteBuf friendlyByteBuf) {
            ResourceLocation resourceLocation = (ResourceLocation)friendlyByteBuf.readNullable(FriendlyByteBuf::readResourceLocation);
            DisplayInfo displayInfo = (DisplayInfo)friendlyByteBuf.readNullable(DisplayInfo::fromNetwork);
            Map<String, Criterion> map = Criterion.criteriaFromNetwork(friendlyByteBuf);
            String[][] strings = new String[friendlyByteBuf.readVarInt()][];

            for(int i = 0; i < strings.length; ++i) {
                strings[i] = new String[friendlyByteBuf.readVarInt()];

                for(int j = 0; j < strings[i].length; ++j) {
                    strings[i][j] = friendlyByteBuf.readUtf();
                }
            }

            boolean bl = friendlyByteBuf.readBoolean();
            return new Builder(resourceLocation, displayInfo, AdvancementRewards.EMPTY, map, strings, bl);
        }

        public Map<String, Criterion> getCriteria() {
            return this.criteria;
        }
    }
}

