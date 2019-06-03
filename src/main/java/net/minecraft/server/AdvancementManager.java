package net.minecraft.server;

import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.util.Collection;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementNode;
import net.minecraft.advancement.AdvancementRewards;
import net.minecraft.advancement.Advancements;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.unmapped.C_74621486;
import net.minecraft.unmapped.C_79338360;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.LowercaseEnumTypeAdapterFactory;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AdvancementManager extends C_79338360 {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = new GsonBuilder()
        .registerTypeHierarchyAdapter(Advancement.Builder.class, (JsonDeserializer<Advancement.Builder>)(jsonElement, type, jsonDeserializationContext) -> {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "advancement");
            return Advancement.Builder.fromJson(jsonObject, jsonDeserializationContext);
        })
        .registerTypeAdapter(AdvancementRewards.class, new AdvancementRewards.Deserializer())
        .registerTypeHierarchyAdapter(Text.class, new Text.Serializer())
        .registerTypeHierarchyAdapter(Style.class, new Style.Serializer())
        .registerTypeAdapterFactory(new LowercaseEnumTypeAdapterFactory())
        .create();
    private Advancements ADVANCEMENTS = new Advancements();

    public AdvancementManager() {
        super(GSON, "advancements");
    }

    protected void m_55996770(Map<Identifier, JsonObject> map, ResourceManager resourceManager, C_74621486 c_74621486) {
        Map<Identifier, Advancement.Builder> map2 = Maps.newHashMap();
        map.forEach((identifier, jsonObject) -> {
            try {
                Advancement.Builder builder = GSON.fromJson(jsonObject, Advancement.Builder.class);
                map2.put(identifier, builder);
            } catch (JsonParseException | IllegalArgumentException runtimeException) {
                LOGGER.error("Parsing error loading custom advancement {}: {}", identifier, runtimeException.getMessage());
            }
        });
        Advancements advancements = new Advancements();
        advancements.add(map2);

        for (Advancement advancement : advancements.getRoots()) {
            if (advancement.getInfo() != null) {
                AdvancementNode.run(advancement);
            }
        }

        this.ADVANCEMENTS = advancements;
    }

    @Nullable
    public Advancement get(Identifier identifier) {
        return this.ADVANCEMENTS.get(identifier);
    }

    public Collection<Advancement> getAll() {
        return this.ADVANCEMENTS.getAll();
    }
}

