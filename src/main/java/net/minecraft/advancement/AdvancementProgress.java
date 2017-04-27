package net.minecraft.advancement;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.criterion.Criterion;
import net.minecraft.advancement.criterion.CriterionProgress;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.JsonUtils;

public class AdvancementProgress implements Comparable<AdvancementProgress> {
    private final Map<String, CriterionProgress> criteria = Maps.newHashMap();
    private String[][] requirements = new String[0][];

    public void set(Map<String, Criterion> map, String[][] strings) {
        Set<String> set = map.keySet();
        Iterator<Entry<String, CriterionProgress>> iterator = this.criteria.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry<String, CriterionProgress> entry = iterator.next();
            if (!set.contains(entry.getKey())) {
                iterator.remove();
            }
        }

        for (String string : set) {
            if (!this.criteria.containsKey(string)) {
                this.criteria.put(string, new CriterionProgress(this));
            }
        }

        this.requirements = strings;
    }

    public boolean isComplete() {
        for (String[] strings : this.requirements) {
            boolean bl = true;

            for (String string : strings) {
                CriterionProgress criterionProgress = this.getCriterion(string);
                if (criterionProgress == null || !criterionProgress.isComplete()) {
                    bl = false;
                    break;
                }
            }

            if (bl) {
                return true;
            }
        }

        return false;
    }

    public boolean hasProgress() {
        for (CriterionProgress criterionProgress : this.criteria.values()) {
            if (criterionProgress.isComplete()) {
                return true;
            }
        }

        return false;
    }

    public boolean add(String string) {
        CriterionProgress criterionProgress = this.criteria.get(string);
        if (criterionProgress != null && !criterionProgress.isComplete()) {
            criterionProgress.add();
            return true;
        } else {
            return false;
        }
    }

    public boolean remove(String string) {
        CriterionProgress criterionProgress = this.criteria.get(string);
        if (criterionProgress != null && criterionProgress.isComplete()) {
            criterionProgress.remove();
            return true;
        } else {
            return false;
        }
    }

    @Override
    public String toString() {
        return "AdvancementProgress{criteria=" + this.criteria + ", requirements=" + Arrays.deepToString(this.requirements) + '}';
    }

    public void serialize(PacketByteBuf packetByteBuf) {
        packetByteBuf.writeVarInt(this.criteria.size());

        for (Entry<String, CriterionProgress> entry : this.criteria.entrySet()) {
            packetByteBuf.writeString(entry.getKey());
            entry.getValue().serialize(packetByteBuf);
        }
    }

    public static AdvancementProgress deserialize(PacketByteBuf packetByteBuf) {
        AdvancementProgress advancementProgress = new AdvancementProgress();
        int i = packetByteBuf.readVarInt();

        for (int j = 0; j < i; j++) {
            advancementProgress.criteria.put(packetByteBuf.readString(32767), CriterionProgress.deserialize(packetByteBuf, advancementProgress));
        }

        return advancementProgress;
    }

    @Nullable
    public CriterionProgress getCriterion(String string) {
        return this.criteria.get(string);
    }

    @Environment(EnvType.CLIENT)
    public float getProgress() {
        if (this.criteria.isEmpty()) {
            return 0.0F;
        }

        float f = 0.0F;

        for (String[] strings : this.requirements) {
            float g = strings.length;
            float h = 0.0F;

            for (String string : strings) {
                CriterionProgress criterionProgress = this.getCriterion(string);
                if (criterionProgress != null && criterionProgress.isComplete()) {
                    h++;
                }
            }

            if (h / g > f) {
                f = h / g;
            }
        }

        return f;
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public String getProgressText() {
        if (this.criteria.isEmpty()) {
            return null;
        }

        float f = -1.0F;
        int i = 0;
        int j = 0;

        for (String[] strings : this.requirements) {
            int k = strings.length;
            int l = 0;

            for (String string : strings) {
                CriterionProgress criterionProgress = this.getCriterion(string);
                if (criterionProgress != null && criterionProgress.isComplete()) {
                    l++;
                }
            }

            float g = (float)l / k;
            if (g > f) {
                f = g;
                i = l;
                j = k;
            }
        }

        return j <= 1 ? null : i + "/" + j;
    }

    public Iterable<String> getIncompleteCriteria() {
        List<String> list = Lists.newArrayList();

        for (Entry<String, CriterionProgress> entry : this.criteria.entrySet()) {
            if (!entry.getValue().isComplete()) {
                list.add(entry.getKey());
            }
        }

        return list;
    }

    public Iterable<String> getCompleteCriteria() {
        List<String> list = Lists.newArrayList();

        for (Entry<String, CriterionProgress> entry : this.criteria.entrySet()) {
            if (entry.getValue().isComplete()) {
                list.add(entry.getKey());
            }
        }

        return list;
    }

    @Nullable
    public Date getDateOfFirstProgress() {
        Date date = null;

        for (CriterionProgress criterionProgress : this.criteria.values()) {
            if (criterionProgress.isComplete() && (date == null || criterionProgress.getDateObtained().before(date))) {
                date = criterionProgress.getDateObtained();
            }
        }

        return date;
    }

    public int compareTo(AdvancementProgress advancementProgress) {
        Date date = this.getDateOfFirstProgress();
        Date date2 = advancementProgress.getDateOfFirstProgress();
        if (date == null && date2 != null) {
            return 1;
        } else if (date != null && date2 == null) {
            return -1;
        } else {
            return date == null && date2 == null ? 0 : date.compareTo(date2);
        }
    }

    public static class Serializer implements JsonDeserializer<AdvancementProgress>, JsonSerializer<AdvancementProgress> {
        public JsonElement serialize(AdvancementProgress advancementProgress, Type type, JsonSerializationContext jsonSerializationContext) {
            JsonObject jsonObject = new JsonObject();
            JsonObject jsonObject2 = new JsonObject();

            for (Entry<String, CriterionProgress> entry : advancementProgress.criteria.entrySet()) {
                CriterionProgress criterionProgress = entry.getValue();
                if (criterionProgress.isComplete()) {
                    jsonObject2.add(entry.getKey(), criterionProgress.toJson());
                }
            }

            if (!jsonObject2.entrySet().isEmpty()) {
                jsonObject.add("criteria", jsonObject2);
            }

            jsonObject.addProperty("done", advancementProgress.isComplete());
            return jsonObject;
        }

        public AdvancementProgress deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "advancement");
            JsonObject jsonObject2 = JsonUtils.getJsonObjectOrDefault(jsonObject, "criteria", new JsonObject());
            AdvancementProgress advancementProgress = new AdvancementProgress();

            for (Entry<String, JsonElement> entry : jsonObject2.entrySet()) {
                String string = entry.getKey();
                advancementProgress.criteria.put(string, CriterionProgress.fromJson(advancementProgress, JsonUtils.asString(entry.getValue(), string)));
            }

            return advancementProgress;
        }
    }
}

