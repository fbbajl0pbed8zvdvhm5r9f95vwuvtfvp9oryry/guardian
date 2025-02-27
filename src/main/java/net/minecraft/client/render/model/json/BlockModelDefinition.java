package net.minecraft.client.render.model.json;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_10895;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.model.BlockStateModel;
import net.minecraft.state.State;
import net.minecraft.state.StateManager;
import net.minecraft.util.dynamic.Codecs;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public record BlockModelDefinition(Optional<BlockModelDefinition.class_10888> simpleModels, Optional<BlockModelDefinition.Serialized> multipartModel) {
    static final Logger LOGGER = LogUtils.getLogger();
    public static final Codec<BlockModelDefinition> CODEC = RecordCodecBuilder.<BlockModelDefinition>create(
            instance -> instance.group(
                    BlockModelDefinition.class_10888.field_57938.optionalFieldOf("variants").forGetter(BlockModelDefinition::simpleModels),
                    BlockModelDefinition.Serialized.CODEC.optionalFieldOf("multipart").forGetter(BlockModelDefinition::multipartModel)
                )
                .apply(instance, BlockModelDefinition::new)
        )
        .validate(
            modelDefinition -> modelDefinition.simpleModels().isEmpty() && modelDefinition.multipartModel().isEmpty()
                ? DataResult.error(() -> "Neither 'variants' nor 'multipart' found")
                : DataResult.success(modelDefinition)
        );

    public Map<BlockState, BlockStateModel.UnbakedGrouped> parse(StateManager<Block, BlockState> stateManager, Supplier<String> idSupplier) {
        Map<BlockState, BlockStateModel.UnbakedGrouped> map = new IdentityHashMap<>();
        this.simpleModels.ifPresent(record -> record.method_68508(stateManager, idSupplier, (blockState, unbakedGrouped) -> {
            BlockStateModel.UnbakedGrouped unbakedGrouped2 = map.put(blockState, unbakedGrouped);
            if (unbakedGrouped2 != null) {
                throw new IllegalArgumentException("Overlapping definition on state: " + blockState);
            }
        }));
        this.multipartModel.ifPresent(serialized -> {
            List<BlockState> list = stateManager.getStates();
            BlockStateModel.UnbakedGrouped unbakedGrouped = serialized.toModel(stateManager);

            for (BlockState blockState : list) {
                map.putIfAbsent(blockState, unbakedGrouped);
            }
        });
        return map;
    }

    @Environment(EnvType.CLIENT)
    public record Serialized(List<MultipartModelComponent> selectors) {
        public static final Codec<BlockModelDefinition.Serialized> CODEC = Codecs.nonEmptyList(MultipartModelComponent.CODEC.listOf())
            .xmap(BlockModelDefinition.Serialized::new, BlockModelDefinition.Serialized::selectors);

        public class_10895.MultipartUnbakedModel toModel(StateManager<Block, BlockState> stateManager) {
            Builder<class_10895.Selector<BlockStateModel.Unbaked>> builder = ImmutableList.builderWithExpectedSize(this.selectors.size());

            for (MultipartModelComponent multipartModelComponent : this.selectors) {
                builder.add(new class_10895.Selector<>(multipartModelComponent.init(stateManager), multipartModelComponent.model()));
            }

            return new class_10895.MultipartUnbakedModel(builder.build());
        }
    }

    @Environment(EnvType.CLIENT)
    public record class_10888(Map<String, BlockStateModel.Unbaked> models) {
        public static final Codec<BlockModelDefinition.class_10888> field_57938 = Codecs.nonEmptyMap(
                Codec.unboundedMap(Codec.STRING, BlockStateModel.Unbaked.CODEC)
            )
            .xmap(BlockModelDefinition.class_10888::new, BlockModelDefinition.class_10888::models);

        public void method_68508(
            StateManager<Block, BlockState> stateManager, Supplier<String> supplier, BiConsumer<BlockState, BlockStateModel.UnbakedGrouped> biConsumer
        ) {
            this.models
                .forEach(
                    (string, unbaked) -> {
                        try {
                            Predicate<State<Block, BlockState>> predicate = BlockPropertiesPredicate.parse(stateManager, string);
                            BlockStateModel.UnbakedGrouped unbakedGrouped = unbaked.cached();

                            for (BlockState blockState : stateManager.getStates()) {
                                if (predicate.test(blockState)) {
                                    biConsumer.accept(blockState, unbakedGrouped);
                                }
                            }
                        } catch (Exception exception) {
                            BlockModelDefinition.LOGGER
                                .warn("Exception loading blockstate definition: '{}' for variant: '{}': {}", supplier.get(), string, exception.getMessage());
                        }
                    }
                );
        }
    }
}

