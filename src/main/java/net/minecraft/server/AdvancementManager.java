package net.minecraft.server;

import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementNode;
import net.minecraft.advancement.AdvancementRewards;
import net.minecraft.advancement.Advancements;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.IdentifierException;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.unmapped.C_75610005;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.LowercaseEnumTypeAdapterFactory;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AdvancementManager implements C_75610005 {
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
    private static final Advancements ADVANCEMENTS = new Advancements();
    public static final int PATH_PREFIX_LENGTH = "advancements/".length();
    public static final int PATH_SUFFIX_LENGTH = ".json".length();
    private boolean error;

    private Map<Identifier, Advancement.Builder> loadCustom(ResourceManager resourceManager) {
        Map<Identifier, Advancement.Builder> map = Maps.newHashMap();

        for (Identifier identifier : resourceManager.listResources("advancements", stringx -> stringx.endsWith(".json"))) {
            String string = identifier.getPath();
            Identifier identifier2 = new Identifier(identifier.getNamespace(), string.substring(PATH_PREFIX_LENGTH, string.length() - PATH_SUFFIX_LENGTH));

            try (Resource resource = resourceManager.getResource(identifier)) {
                Advancement.Builder builder = JsonUtils.fromJson(GSON, IOUtils.toString(resource.asStream(), StandardCharsets.UTF_8), Advancement.Builder.class);
                if (builder == null) {
                    LOGGER.error("Couldn't load custom advancement {} from {} as it's empty or null", identifier2, identifier);
                } else {
                    map.put(identifier2, builder);
                }
            } catch (JsonParseException | IllegalArgumentException | IdentifierException runtimeException) {
                LOGGER.error("Parsing error loading custom advancement {}: {}", identifier2, runtimeException.getMessage());
                this.error = true;
            } catch (IOException iOException) {
                LOGGER.error("Couldn't read custom advancement {} from {}", identifier2, identifier, iOException);
                this.error = true;
            }
        }

        return map;
    }

    @Nullable
    public Advancement get(Identifier identifier) {
        return ADVANCEMENTS.get(identifier);
    }

    public Collection<Advancement> getAll() {
        return ADVANCEMENTS.getAll();
    }

    @Override
    public void m_94505059(ResourceManager resourceManager) {
        this.error = false;
        ADVANCEMENTS.clear();
        Map<Identifier, Advancement.Builder> map = this.loadCustom(resourceManager);
        ADVANCEMENTS.add(map);

        for (Advancement advancement : ADVANCEMENTS.getRoots()) {
            if (advancement.getInfo() != null) {
                AdvancementNode.run(advancement);
            }
        }
    }
}

