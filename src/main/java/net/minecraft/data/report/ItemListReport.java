package net.minecraft.data.report;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.file.Path;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.HashCache;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_3564615;
import net.minecraft.util.registry.DefaultedIdRegistry;
import net.minecraft.util.registry.Registry;

public class ItemListReport implements DataProvider {
    private static final Gson f_1850418 = new GsonBuilder().setPrettyPrinting().create();
    private final DataGenerator generator;

    public ItemListReport(DataGenerator dataGenerator) {
        this.generator = dataGenerator;
    }

    @Override
    public void run(HashCache hashCache) throws IOException {
        JsonObject jsonObject = new JsonObject();
        Registry.REGISTRY.keySet().forEach(identifier -> jsonObject.add(identifier.toString(), m_8975029(Registry.REGISTRY.getOrDefault(identifier))));
        Path path = this.generator.getOutput().resolve("reports/registries.json");
        DataProvider.m_3404755(f_1850418, hashCache, jsonObject, path);
    }

    private static <T> JsonElement m_8975029(C_3564615<T> c_3564615) {
        JsonObject jsonObject = new JsonObject();
        if (c_3564615 instanceof DefaultedIdRegistry) {
            Identifier identifier = ((DefaultedIdRegistry)c_3564615).m_0551904();
            jsonObject.addProperty("default", identifier.toString());
        }

        int i = Registry.REGISTRY.getId(c_3564615);
        jsonObject.addProperty("protocol_id", i);
        JsonObject jsonObject2 = new JsonObject();

        for (Identifier identifier2 : c_3564615.keySet()) {
            T object = c_3564615.getOrDefault(identifier2);
            int j = c_3564615.getId(object);
            JsonObject jsonObject3 = new JsonObject();
            jsonObject3.addProperty("protocol_id", j);
            jsonObject2.add(identifier2.toString(), jsonObject3);
        }

        jsonObject.add("entries", jsonObject2);
        return jsonObject;
    }

    @Override
    public String getName() {
        return "Registry Dump";
    }
}

