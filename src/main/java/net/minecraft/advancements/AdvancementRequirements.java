package net.minecraft.advancements;

import com.google.common.collect.Sets;
import com.google.gson.JsonArray;
import com.google.gson.JsonSyntaxException;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.GsonHelper;

public record AdvancementRequirements(String[][] requirements) {
    public static final AdvancementRequirements EMPTY = new AdvancementRequirements(new String[0][]);

    public AdvancementRequirements(FriendlyByteBuf buffer) {
        this(read(buffer));
    }

    private static String[][] read(FriendlyByteBuf buffer) {
        String[][] strings = new String[buffer.readVarInt()][];

        for (int i = 0; i < strings.length; i++) {
            strings[i] = new String[buffer.readVarInt()];

            for (int j = 0; j < strings[i].length; j++) {
                strings[i][j] = buffer.readUtf();
            }
        }

        return strings;
    }

    public void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.requirements.length);

        for (String[] strings : this.requirements) {
            buffer.writeVarInt(strings.length);

            for (String string : strings) {
                buffer.writeUtf(string);
            }
        }
    }

    public static AdvancementRequirements allOf(Collection<String> requirements) {
        return new AdvancementRequirements(requirements.stream().map(string -> new String[]{string}).toArray(String[][]::new));
    }

    public static AdvancementRequirements anyOf(Collection<String> criteria) {
        return new AdvancementRequirements(new String[][]{criteria.toArray(String[]::new)});
    }

    public int size() {
        return this.requirements.length;
    }

    public boolean test(Predicate<String> predicate) {
        if (this.requirements.length == 0) {
            return false;
        }

        for (String[] strings : this.requirements) {
            if (!anyMatch(strings, predicate)) {
                return false;
            }
        }

        return true;
    }

    public int count(Predicate<String> filter) {
        int i = 0;

        for (String[] strings : this.requirements) {
            if (anyMatch(strings, filter)) {
                i++;
            }
        }

        return i;
    }

    private static boolean anyMatch(String[] requirement, Predicate<String> predicate) {
        for (String string : requirement) {
            if (predicate.test(string)) {
                return true;
            }
        }

        return false;
    }

    public static AdvancementRequirements fromJson(JsonArray json, Set<String> criteria) {
        String[][] strings = new String[json.size()][];
        Set<String> set = new ObjectOpenHashSet<>();

        for (int i = 0; i < json.size(); i++) {
            JsonArray jsonArray = GsonHelper.convertToJsonArray(json.get(i), "requirements[" + i + "]");
            if (jsonArray.isEmpty() && criteria.isEmpty()) {
                throw new JsonSyntaxException("Requirement entry cannot be empty");
            }

            strings[i] = new String[jsonArray.size()];

            for (int j = 0; j < jsonArray.size(); j++) {
                String string = GsonHelper.convertToString(jsonArray.get(j), "requirements[" + i + "][" + j + "]");
                strings[i][j] = string;
                set.add(string);
            }
        }

        if (!criteria.equals(set)) {
            Set<String> set2 = Sets.difference(criteria, set);
            Set<String> set3 = Sets.difference(set, criteria);
            throw new JsonSyntaxException(
                "Advancement completion requirements did not exactly match specified criteria. Missing: " + set2 + ". Unknown: " + set3
            );
        } else {
            return new AdvancementRequirements(strings);
        }
    }

    public JsonArray toJson() {
        JsonArray jsonArray = new JsonArray();

        for (String[] strings : this.requirements) {
            JsonArray jsonArray2 = new JsonArray();
            Arrays.stream(strings).forEach(jsonArray2::add);
            jsonArray.add(jsonArray2);
        }

        return jsonArray;
    }

    public boolean isEmpty() {
        return this.requirements.length == 0;
    }

    @Override
    public String toString() {
        return Arrays.deepToString(this.requirements);
    }

    public Set<String> names() {
        Set<String> set = new ObjectOpenHashSet<>();

        for (String[] strings : this.requirements) {
            Collections.addAll(set, strings);
        }

        return set;
    }

    public interface Strategy {
        AdvancementRequirements.Strategy AND = AdvancementRequirements::allOf;
        AdvancementRequirements.Strategy OR = AdvancementRequirements::anyOf;

        AdvancementRequirements create(Collection<String> criteria);
    }
}

