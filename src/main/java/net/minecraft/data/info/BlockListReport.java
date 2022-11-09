package net.minecraft.data.info;

import com.google.common.collect.UnmodifiableIterator;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.concurrent.CompletableFuture;
import net.minecraft.Util;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;

public class BlockListReport implements DataProvider {
    private final PackOutput output;

    public BlockListReport(PackOutput packOutput) {
        this.output = packOutput;
    }

    public CompletableFuture<?> run(CachedOutput cachedOutput) {
        JsonObject jsonObject = new JsonObject();
        Iterator var3 = BuiltInRegistries.BLOCK.iterator();

        while(var3.hasNext()) {
            Block block = (Block)var3.next();
            ResourceLocation resourceLocation = BuiltInRegistries.BLOCK.getKey(block);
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

        Path path = this.output.getOutputFolder(PackOutput.Target.REPORTS).resolve("blocks.json");
        return DataProvider.saveStable(cachedOutput, jsonObject, path);
    }

    public final String getName() {
        return "Block List";
    }
}

