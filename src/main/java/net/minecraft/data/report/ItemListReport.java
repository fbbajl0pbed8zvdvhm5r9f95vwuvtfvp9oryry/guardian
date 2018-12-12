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
import net.minecraft.unmapped.C_06803903;
import net.minecraft.util.registry.DefaultedIdRegistry;
import net.minecraft.util.registry.Registry;

public class ItemListReport implements DataProvider {
    private static final Gson f_06253093 = new GsonBuilder().setPrettyPrinting().create();
    private final DataGenerator generator;

    public ItemListReport(DataGenerator dataGenerator) {
        this.generator = dataGenerator;
    }

    @Override
    public void run(HashCache hashCache) throws IOException {
        JsonObject jsonObject = new JsonObject();
        Registry.REGISTRY.keySet().forEach(identifier -> jsonObject.add(identifier.toString(), m_45143487(Registry.REGISTRY.getOrDefault(identifier))));
        Path path = this.generator.getOutput().resolve("reports/registries.json");
        DataProvider.m_28809866(f_06253093, hashCache, jsonObject, path);
    }

    private static <T> JsonElement m_45143487(C_06803903<T> c_06803903) {
        JsonObject jsonObject = new JsonObject();
        if (c_06803903 instanceof DefaultedIdRegistry) {
            Identifier identifier = ((DefaultedIdRegistry)c_06803903).m_72737322();
            jsonObject.addProperty("default", identifier.toString());
        }

        int i = Registry.REGISTRY.getId(c_06803903);
        jsonObject.addProperty("protocol_id", i);
        JsonObject jsonObject2 = new JsonObject();

        for (Identifier identifier2 : c_06803903.keySet()) {
            T object = c_06803903.getOrDefault(identifier2);
            int j = c_06803903.getId(object);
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

