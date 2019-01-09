package net.minecraft.client.render.model.block;

import com.google.common.collect.Maps;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemProperty;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class ItemOverride {
    private final Identifier model;
    private final Map<Identifier, Float> predicates;

    public ItemOverride(Identifier identifier, Map<Identifier, Float> map) {
        this.model = identifier;
        this.predicates = map;
    }

    public Identifier getModel() {
        return this.model;
    }

    boolean test(ItemStack itemStack, @Nullable World world, @Nullable LivingEntity livingEntity) {
        Item item = itemStack.getItem();

        for (Entry<Identifier, Float> entry : this.predicates.entrySet()) {
            ItemProperty itemProperty = item.getProperty(entry.getKey());
            if (itemProperty == null || itemProperty.apply(itemStack, world, livingEntity) < entry.getValue()) {
                return false;
            }
        }

        return true;
    }

    @Environment(EnvType.CLIENT)
    public static class Serializer implements JsonDeserializer<ItemOverride> {
        protected Serializer() {
        }

        public ItemOverride deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = jsonElement.getAsJsonObject();
            Identifier identifier = new Identifier(JsonUtils.getString(jsonObject, "model"));
            Map<Identifier, Float> map = this.deserializePredicates(jsonObject);
            return new ItemOverride(identifier, map);
        }

        protected Map<Identifier, Float> deserializePredicates(JsonObject jsonObject) {
            Map<Identifier, Float> map = Maps.newLinkedHashMap();
            JsonObject jsonObject2 = JsonUtils.getJsonObject(jsonObject, "predicate");

            for (Entry<String, JsonElement> entry : jsonObject2.entrySet()) {
                map.put(new Identifier(entry.getKey()), JsonUtils.asFloat(entry.getValue(), entry.getKey()));
            }

            return map;
        }
    }
}

