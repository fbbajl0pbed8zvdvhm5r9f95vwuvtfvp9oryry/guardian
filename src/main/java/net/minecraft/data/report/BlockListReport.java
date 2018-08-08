package net.minecraft.data.report;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.HashCache;
import net.minecraft.resource.Identifier;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.Property;
import net.minecraft.util.Utils;
import net.minecraft.util.registry.Registry;

public class BlockListReport implements DataProvider {
    private final DataGenerator generator;

    public BlockListReport(DataGenerator dataGenerator) {
        this.generator = dataGenerator;
    }

    @Override
    public void run(HashCache hashCache) throws IOException {
        JsonObject jsonObject = new JsonObject();

        for (Block block : Registry.BLOCK) {
            Identifier identifier = Registry.BLOCK.getKey(block);
            JsonObject jsonObject2 = new JsonObject();
            StateDefinition<Block, BlockState> stateDefinition = block.stateDefinition();
            if (!stateDefinition.properties().isEmpty()) {
                JsonObject jsonObject3 = new JsonObject();

                for (Property<?> property : stateDefinition.properties()) {
                    JsonArray jsonArray = new JsonArray();

                    for (Comparable<?> comparable : property.values()) {
                        jsonArray.add(Utils.getValueName(property, comparable));
                    }

                    jsonObject3.add(property.getName(), jsonArray);
                }

                jsonObject2.add("properties", jsonObject3);
            }

            JsonArray jsonArray2 = new JsonArray();

            for (BlockState blockState : stateDefinition.all()) {
                JsonObject jsonObject4 = new JsonObject();
                JsonObject jsonObject5 = new JsonObject();

                for (Property<?> property2 : stateDefinition.properties()) {
                    jsonObject5.addProperty(property2.getName(), Utils.getValueName(property2, blockState.get(property2)));
                }

                if (jsonObject5.size() > 0) {
                    jsonObject4.add("properties", jsonObject5);
                }

                jsonObject4.addProperty("id", Block.serialize(blockState));
                if (blockState == block.defaultState()) {
                    jsonObject4.addProperty("default", true);
                }

                jsonArray2.add(jsonObject4);
            }

            jsonObject2.add("states", jsonArray2);
            jsonObject.add(identifier.toString(), jsonObject2);
        }

        Path path = this.generator.getOutput().resolve("reports/blocks.json");
        Files.createDirectories(path.getParent());

        try (BufferedWriter bufferedWriter = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            String string = new GsonBuilder().setPrettyPrinting().create().toJson(jsonObject);
            bufferedWriter.write(string);
        }
    }

    @Override
    public String getName() {
        return "Block List";
    }
}

