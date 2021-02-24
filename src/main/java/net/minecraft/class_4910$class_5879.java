package net.minecraft;

import com.google.gson.JsonElement;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import net.minecraft.block.Block;
import net.minecraft.data.client.model.Texture;
import net.minecraft.util.Identifier;

@FunctionalInterface
interface class_4910$class_5879 {
    Identifier create(Block block, Texture texture, BiConsumer<Identifier, Supplier<JsonElement>> biConsumer);
}

