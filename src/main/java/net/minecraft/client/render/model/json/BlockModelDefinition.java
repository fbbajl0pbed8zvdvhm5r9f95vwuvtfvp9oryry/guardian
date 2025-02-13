package net.minecraft.client.render.model.json;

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
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.MultipartUnbakedModel;
import net.minecraft.state.State;
import net.minecraft.state.StateManager;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public record BlockModelDefinition(Map<String, WeightedUnbakedModel> variantMap, Optional<MultipartUnbakedModel.Serialized> multipartModel) {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final Codec<BlockModelDefinition> CODEC = RecordCodecBuilder.<BlockModelDefinition>create(
            instance -> instance.group(
                    Codec.unboundedMap(Codec.STRING, WeightedUnbakedModel.CODEC)
                        .optionalFieldOf("variants", Map.of())
                        .forGetter(BlockModelDefinition::variantMap),
                    MultipartUnbakedModel.Serialized.CODEC.optionalFieldOf("multipart").forGetter(BlockModelDefinition::multipartModel)
                )
                .apply(instance, BlockModelDefinition::new)
        )
        .validate(
            modelDefinition -> modelDefinition.variantMap().isEmpty() && modelDefinition.multipartModel().isEmpty()
                ? DataResult.error(() -> "Neither 'variants' nor 'multipart' found")
                : DataResult.success(modelDefinition)
        );

    public Map<BlockState, BakedModel.GroupableModel> parse(StateManager<Block, BlockState> stateManager, Supplier<String> idSupplier) {
        Map<BlockState, BakedModel.GroupableModel> map = new IdentityHashMap<>();
        List<BlockState> list = stateManager.getStates();
        MultipartUnbakedModel multipartUnbakedModel;
        if (this.multipartModel.isPresent()) {
            multipartUnbakedModel = this.multipartModel.get().toModel(stateManager);
            list.forEach(state -> map.put(state, multipartUnbakedModel));
        } else {
            multipartUnbakedModel = null;
        }

        this.variantMap.forEach((variant, model) -> {
            try {
                Predicate<State<Block, BlockState>> predicate = BlockPropertiesPredicate.parse(stateManager, variant);

                for (BlockState blockState : list) {
                    if (predicate.test(blockState)) {
                        BakedModel.GroupableModel groupableModel = map.put(blockState, model);
                        if (groupableModel != null && groupableModel != multipartUnbakedModel) {
                            String string = this.variantMap.entrySet().stream().filter(entry -> entry.getValue() == groupableModel).findFirst().get().getKey();
                            throw new IllegalArgumentException("Overlapping definition with: " + string);
                        }
                    }
                }
            } catch (Exception exception) {
                LOGGER.warn("Exception loading blockstate definition: '{}' for variant: '{}': {}", idSupplier.get(), variant, exception.getMessage());
            }
        });
        return map;
    }
}

