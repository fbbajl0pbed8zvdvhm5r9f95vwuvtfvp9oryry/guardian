package net.minecraft;

import com.google.gson.JsonElement;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import net.minecraft.block.Block;
import net.minecraft.data.client.model.BlockStateSupplier;
import net.minecraft.data.client.model.Texture;
import net.minecraft.util.Identifier;

@FunctionalInterface
interface class_4910$class_5879 {
    BlockStateSupplier create(Block block, Identifier identifier, Texture texture, BiConsumer<Identifier, Supplier<JsonElement>> biConsumer);
}

