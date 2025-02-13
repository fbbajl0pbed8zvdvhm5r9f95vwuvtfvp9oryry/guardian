package net.minecraft.client.renderer.block.model;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.block.model.multipart.MultiPart;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.StateHolder;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public record BlockModelDefinition(Map<String, MultiVariant> variants, Optional<MultiPart.Definition> multiPart) {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final Codec<BlockModelDefinition> CODEC = RecordCodecBuilder.<BlockModelDefinition>create(
            instance -> instance.group(
                    Codec.unboundedMap(Codec.STRING, MultiVariant.CODEC).optionalFieldOf("variants", Map.of()).forGetter(BlockModelDefinition::variants),
                    MultiPart.Definition.CODEC.optionalFieldOf("multipart").forGetter(BlockModelDefinition::multiPart)
                )
                .apply(instance, BlockModelDefinition::new)
        )
        .validate(
            blockModelDefinition -> blockModelDefinition.variants().isEmpty() && blockModelDefinition.multiPart().isEmpty()
                ? DataResult.error(() -> "Neither 'variants' nor 'multipart' found")
                : DataResult.success(blockModelDefinition)
        );

    public Map<BlockState, BlockStateModel.Unbaked> instantiate(StateDefinition<Block, BlockState> stateDefinition, Supplier<String> supplier) {
        Map<BlockState, BlockStateModel.Unbaked> map = new IdentityHashMap<>();
        List<BlockState> list = stateDefinition.getPossibleStates();
        MultiPart multiPart;
        if (this.multiPart.isPresent()) {
            multiPart = this.multiPart.get().instantiate(stateDefinition);
            list.forEach(blockState -> map.put(blockState, multiPart));
        } else {
            multiPart = null;
        }

        this.variants.forEach((string, multiVariant) -> {
            try {
                Predicate<StateHolder<Block, BlockState>> predicate = VariantSelector.predicate(stateDefinition, string);

                for (BlockState blockState : list) {
                    if (predicate.test(blockState)) {
                        BlockStateModel.Unbaked unbaked = map.put(blockState, multiVariant);
                        if (unbaked != null && unbaked != multiPart) {
                            String string2 = this.variants.entrySet().stream().filter(entry -> entry.getValue() == unbaked).findFirst().get().getKey();
                            throw new IllegalArgumentException("Overlapping definition with: " + string2);
                        }
                    }
                }
            } catch (Exception exception) {
                LOGGER.warn("Exception loading blockstate definition: '{}' for variant: '{}': {}", supplier.get(), string, exception.getMessage());
            }
        });
        return map;
    }
}

