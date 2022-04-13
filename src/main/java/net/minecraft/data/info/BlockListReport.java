package net.minecraft.data.info;

import com.google.common.collect.UnmodifiableIterator;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Iterator;
import net.minecraft.Util;
import net.minecraft.core.Registry;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;

public class BlockListReport implements DataProvider {
    private static final Gson GSON = (new GsonBuilder()).setPrettyPrinting().create();
    private final DataGenerator generator;

    public BlockListReport(DataGenerator dataGenerator) {
        this.generator = dataGenerator;
    }

    public void run(CachedOutput cachedOutput) throws IOException {
        JsonObject jsonObject = new JsonObject();
        Iterator var3 = Registry.BLOCK.iterator();

        while(var3.hasNext()) {
            Block block = (Block)var3.next();
            ResourceLocation resourceLocation = Registry.BLOCK.getKey(block);
            JsonObject jsonObject2 = new JsonObject();
            StateDefinition<Block, BlockState> stateDefinition = block.getStateDefinition();
            if (!stateDefinition.getProperties().isEmpty()) {
                JsonObject jsonObject3 = new JsonObject();
                Iterator var9 = stateDefinition.getProperties().iterator();

                while(true) {
                    if (!var9.hasNext()) {
                        jsonObject2.add("properties", jsonObject3);
                        break;
                    }

                    Property<?> property = (Property)var9.next();
                    JsonArray jsonArray = new JsonArray();
                    Iterator var12 = property.getPossibleValues().iterator();

                    while(var12.hasNext()) {
                        Comparable<?> comparable = (Comparable)var12.next();
                        jsonArray.add(Util.getPropertyName(property, comparable));
                    }

                    jsonObject3.add(property.getName(), jsonArray);
                }
            }

            JsonArray jsonArray2 = new JsonArray();

            JsonObject jsonObject4;
            for(UnmodifiableIterator var17 = stateDefinition.getPossibleStates().iterator(); var17.hasNext(); jsonArray2.add((JsonElement)jsonObject4)) {
                BlockState blockState = (BlockState)var17.next();
                jsonObject4 = new JsonObject();
                JsonObject jsonObject5 = new JsonObject();
                Iterator var21 = stateDefinition.getProperties().iterator();

                while(var21.hasNext()) {
                    Property<?> property2 = (Property)var21.next();
                    jsonObject5.addProperty(property2.getName(), Util.getPropertyName(property2, blockState.getValue(property2)));
                }

                if (jsonObject5.size() > 0) {
                    jsonObject4.add("properties", jsonObject5);
                }

                jsonObject4.addProperty("id", (Number)Block.getId(blockState));
                if (blockState == block.defaultBlockState()) {
                    jsonObject4.addProperty("default", true);
                }
            }

            jsonObject2.add("states", jsonArray2);
            jsonObject.add(resourceLocation.toString(), jsonObject2);
        }

        Path path = this.generator.getOutputFolder().resolve("reports/blocks.json");
        DataProvider.save(GSON, cachedOutput, jsonObject, path);
    }

    public String getName() {
        return "Block List";
    }
}

