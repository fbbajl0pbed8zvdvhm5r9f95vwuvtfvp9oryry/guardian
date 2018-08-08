package net.minecraft.data.report;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.HashCache;
import net.minecraft.item.Item;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;

public class ItemListReport implements DataProvider {
    private final DataGenerator generator;

    public ItemListReport(DataGenerator dataGenerator) {
        this.generator = dataGenerator;
    }

    @Override
    public void run(HashCache hashCache) throws IOException {
        JsonObject jsonObject = new JsonObject();

        for (Item item : Registry.ITEM) {
            Identifier identifier = Registry.ITEM.getKey(item);
            JsonObject jsonObject2 = new JsonObject();
            jsonObject2.addProperty("protocol_id", Item.getId(item));
            jsonObject.add(identifier.toString(), jsonObject2);
        }

        Path path = this.generator.getOutput().resolve("reports/items.json");
        Files.createDirectories(path.getParent());

        try (BufferedWriter bufferedWriter = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            String string = new GsonBuilder().setPrettyPrinting().create().toJson(jsonObject);
            bufferedWriter.write(string);
        }
    }

    @Override
    public String getName() {
        return "Item List";
    }
}

