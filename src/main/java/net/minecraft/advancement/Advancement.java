package net.minecraft.advancement;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.criterion.Criterion;
import net.minecraft.advancement.criterion.CriterionTriggerInstance;
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Formatting;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.JsonUtils;
import org.apache.commons.lang3.ArrayUtils;

public class Advancement {
    private final Advancement parent;
    private final AdvancementInfo info;
    private final AdvancementRewards rewards;
    private final Identifier id;
    private final Map<String, Criterion> criteria;
    private final String[][] requirements;
    private final Set<Advancement> children = Sets.newLinkedHashSet();
    private final Text displayName;

    public Advancement(
        Identifier identifier,
        @Nullable Advancement advancement,
        @Nullable AdvancementInfo advancementInfo,
        AdvancementRewards advancementRewards,
        Map<String, Criterion> map,
        String[][] strings
    ) {
        this.id = identifier;
        this.info = advancementInfo;
        this.criteria = ImmutableMap.copyOf(map);
        this.parent = advancement;
        this.rewards = advancementRewards;
        this.requirements = strings;
        if (advancement != null) {
            advancement.addChild(this);
        }

        if (advancementInfo == null) {
            this.displayName = new LiteralText(identifier.toString());
        } else {
            Text text = advancementInfo.getTitle();
            Formatting formatting = advancementInfo.getFrameType().getColor();
            Text text2 = text.deepCopy().setFormatting(formatting).append("\n").append(advancementInfo.getDescription());
            Text text3 = text.deepCopy().withStyle(style -> style.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, text2)));
            this.displayName = new LiteralText("[").append(text3).append("]").setFormatting(formatting);
        }
    }

    public Advancement.Builder builder() {
        return new Advancement.Builder(this.parent == null ? null : this.parent.getId(), this.info, this.rewards, this.criteria, this.requirements);
    }

    @Nullable
    public Advancement getParent() {
        return this.parent;
    }

    @Nullable
    public AdvancementInfo getInfo() {
        return this.info;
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
            + this.info
            + ", rewards="
            + this.rewards
            + ", criteria="
            + this.criteria
            + ", requirements="
            + Arrays.deepToString(this.requirements)
            + '}';
    }

    public Iterable<Advancement> getChildren() {
        return this.children;
    }

    public Map<String, Criterion> getCriteria() {
        return this.criteria;
    }

    @Environment(EnvType.CLIENT)
    public int getRequirementCount() {
        return this.requirements.length;
    }

    public void addChild(Advancement advancement) {
        this.children.add(advancement);
    }

    public Identifier getId() {
        return this.id;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof Advancement)) {
            return false;
        }

        Advancement advancement = (Advancement)object;
        return this.id.equals(advancement.id);
    }

    @Override
    public int hashCode() {
        return this.id.hashCode();
    }

    public String[][] getRequirements() {
        return this.requirements;
    }

    public Text getDisplayName() {
        return this.displayName;
    }

    public static class Builder {
        private Identifier parentId;
        private Advancement parent;
        private AdvancementInfo info;
        private AdvancementRewards rewards = AdvancementRewards.EMPTY;
        private Map<String, Criterion> criteria = Maps.newLinkedHashMap();
        private String[][] requirements;
        private RequirementsStrategy strategy = RequirementsStrategy.AND;

        private Builder(
            @Nullable Identifier identifier,
            @Nullable AdvancementInfo advancementInfo,
            AdvancementRewards advancementRewards,
            Map<String, Criterion> map,
            String[][] strings
        ) {
            this.parentId = identifier;
            this.info = advancementInfo;
            this.rewards = advancementRewards;
            this.criteria = map;
            this.requirements = strings;
        }

        private Builder() {
        }

        public static Advancement.Builder create() {
            return new Advancement.Builder();
        }

        public Advancement.Builder parent(Advancement advancement) {
            this.parent = advancement;
            return this;
        }

        public Advancement.Builder parentId(Identifier identifier) {
            this.parentId = identifier;
            return this;
        }

        public Advancement.Builder m_18956229(
            ItemStack itemStack, Text text, Text text2, @Nullable Identifier identifier, FrameType frameType, boolean bl, boolean bl2, boolean bl3
        ) {
            return this.info(new AdvancementInfo(itemStack, text, text2, identifier, frameType, bl, bl2, bl3));
        }

        public Advancement.Builder info(
            ItemLike itemLike, Text text, Text text2, @Nullable Identifier identifier, FrameType frameType, boolean bl, boolean bl2, boolean bl3
        ) {
            return this.info(new AdvancementInfo(new ItemStack(itemLike.asItem()), text, text2, identifier, frameType, bl, bl2, bl3));
        }

        public Advancement.Builder info(AdvancementInfo advancementInfo) {
            this.info = advancementInfo;
            return this;
        }

        public Advancement.Builder rewards(AdvancementRewards.Builder builder) {
            return this.rewards(builder.build());
        }

        public Advancement.Builder rewards(AdvancementRewards advancementRewards) {
            this.rewards = advancementRewards;
            return this;
        }

        public Advancement.Builder criterion(String string, CriterionTriggerInstance criterionTriggerInstance) {
            return this.criterion(string, new Criterion(criterionTriggerInstance));
        }

        public Advancement.Builder criterion(String string, Criterion criterion) {
            if (this.criteria.containsKey(string)) {
                throw new IllegalArgumentException("Duplicate criterion " + string);
            }

            this.criteria.put(string, criterion);
            return this;
        }

        public Advancement.Builder strategy(RequirementsStrategy requirementsStrategy) {
            this.strategy = requirementsStrategy;
            return this;
        }

        public boolean isValid(Function<Identifier, Advancement> function) {
            if (this.parentId == null) {
                return true;
            }

            if (this.parent == null) {
                this.parent = function.apply(this.parentId);
            }

            return this.parent != null;
        }

        public Advancement build(Identifier identifier) {
            if (!this.isValid(identifierx -> null)) {
                throw new IllegalStateException("Tried to build incomplete advancement!");
            }

            if (this.requirements == null) {
                this.requirements = this.strategy.createRequirements(this.criteria.keySet());
            }

            return new Advancement(identifier, this.parent, this.info, this.rewards, this.criteria, this.requirements);
        }

        public Advancement build(Consumer<Advancement> consumer, String string) {
            Advancement advancement = this.build(new Identifier(string));
            consumer.accept(advancement);
            return advancement;
        }

        public JsonObject toJson() {
            if (this.requirements == null) {
                this.requirements = this.strategy.createRequirements(this.criteria.keySet());
            }

            JsonObject jsonObject = new JsonObject();
            if (this.parent != null) {
                jsonObject.addProperty("parent", this.parent.getId().toString());
            } else if (this.parentId != null) {
                jsonObject.addProperty("parent", this.parentId.toString());
            }

            if (this.info != null) {
                jsonObject.add("display", this.info.toJson());
            }

            jsonObject.add("rewards", this.rewards.toJson());
            JsonObject jsonObject2 = new JsonObject();

            for (Entry<String, Criterion> entry : this.criteria.entrySet()) {
                jsonObject2.add(entry.getKey(), entry.getValue().toJson());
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
            return jsonObject;
        }

        public void serialize(PacketByteBuf packetByteBuf) {
            if (this.parentId == null) {
                packetByteBuf.writeBoolean(false);
            } else {
                packetByteBuf.writeBoolean(true);
                packetByteBuf.writeIdentifier(this.parentId);
            }

            if (this.info == null) {
                packetByteBuf.writeBoolean(false);
            } else {
                packetByteBuf.writeBoolean(true);
                this.info.serialize(packetByteBuf);
            }

            Criterion.serialize(this.criteria, packetByteBuf);
            packetByteBuf.writeVarInt(this.requirements.length);

            for (String[] strings : this.requirements) {
                packetByteBuf.writeVarInt(strings.length);

                for (String string : strings) {
                    packetByteBuf.writeString(string);
                }
            }
        }

        @Override
        public String toString() {
            return "Task Advancement{parentId="
                + this.parentId
                + ", display="
                + this.info
                + ", rewards="
                + this.rewards
                + ", criteria="
                + this.criteria
                + ", requirements="
                + Arrays.deepToString(this.requirements)
                + '}';
        }

        public static Advancement.Builder fromJson(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            Identifier identifier = jsonObject.has("parent") ? new Identifier(JsonUtils.getString(jsonObject, "parent")) : null;
            AdvancementInfo advancementInfo = jsonObject.has("display")
                ? AdvancementInfo.deserialize(JsonUtils.getJsonObject(jsonObject, "display"), jsonDeserializationContext)
                : null;
            AdvancementRewards advancementRewards = JsonUtils.deserializeOrDefault(
                jsonObject, "rewards", AdvancementRewards.EMPTY, jsonDeserializationContext, AdvancementRewards.class
            );
            Map<String, Criterion> map = Criterion.deserializeCriteria(JsonUtils.getJsonObject(jsonObject, "criteria"), jsonDeserializationContext);
            if (map.isEmpty()) {
                throw new JsonSyntaxException("Advancement criteria cannot be empty");
            }

            JsonArray jsonArray = JsonUtils.getJsonArrayOrDefault(jsonObject, "requirements", new JsonArray());
            String[][] strings = new String[jsonArray.size()][];

            for (int i = 0; i < jsonArray.size(); i++) {
                JsonArray jsonArray2 = JsonUtils.asJsonArray(jsonArray.get(i), "requirements[" + i + "]");
                strings[i] = new String[jsonArray2.size()];

                for (int j = 0; j < jsonArray2.size(); j++) {
                    strings[i][j] = JsonUtils.asString(jsonArray2.get(j), "requirements[" + i + "][" + j + "]");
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

            return new Advancement.Builder(identifier, advancementInfo, advancementRewards, map, strings);
        }

        public static Advancement.Builder deserialize(PacketByteBuf packetByteBuf) {
            Identifier identifier = packetByteBuf.readBoolean() ? packetByteBuf.readIdentifier() : null;
            AdvancementInfo advancementInfo = packetByteBuf.readBoolean() ? AdvancementInfo.deserialize(packetByteBuf) : null;
            Map<String, Criterion> map = Criterion.deserializeCriteria(packetByteBuf);
            String[][] strings = new String[packetByteBuf.readVarInt()][];

            for (int i = 0; i < strings.length; i++) {
                strings[i] = new String[packetByteBuf.readVarInt()];

                for (int j = 0; j < strings[i].length; j++) {
                    strings[i][j] = packetByteBuf.readString(32767);
                }
            }

            return new Advancement.Builder(identifier, advancementInfo, AdvancementRewards.EMPTY, map, strings);
        }

        public Map<String, Criterion> getCriteria() {
            return this.criteria;
        }
    }
}

