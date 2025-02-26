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
import net.minecraft.class_1087$class_10892;
import net.minecraft.class_10895;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.model.BakedModel;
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

    public Map<BlockState, BakedModel.GroupableModel> parse(StateManager<Block, BlockState> stateManager, Supplier<String> idSupplier) {
        Map<BlockState, BakedModel.GroupableModel> map = new IdentityHashMap<>();
        this.simpleModels.ifPresent(record -> record.method_68508(stateManager, idSupplier, (blockState, groupableModel) -> {
            BakedModel.GroupableModel groupableModel2 = map.put(blockState, groupableModel);
            if (groupableModel2 != null) {
                throw new IllegalArgumentException("Overlapping definition on state: " + blockState);
            }
        }));
        this.multipartModel.ifPresent(serialized -> {
            List<BlockState> list = stateManager.getStates();
            BakedModel.GroupableModel groupableModel = serialized.toModel(stateManager);

            for (BlockState blockState : list) {
                map.putIfAbsent(blockState, groupableModel);
            }
        });
        return map;
    }

    @Environment(EnvType.CLIENT)
    public record Serialized(List<MultipartModelComponent> selectors) {
        public static final Codec<BlockModelDefinition.Serialized> CODEC = Codecs.nonEmptyList(MultipartModelComponent.CODEC.listOf())
            .xmap(BlockModelDefinition.Serialized::new, BlockModelDefinition.Serialized::selectors);

        public class_10895.MultipartUnbakedModel toModel(StateManager<Block, BlockState> stateManager) {
            Builder<class_10895.Selector<class_1087$class_10892>> builder = ImmutableList.builderWithExpectedSize(this.selectors.size());

            for (MultipartModelComponent multipartModelComponent : this.selectors) {
                builder.add(new class_10895.Selector<>(multipartModelComponent.init(stateManager), multipartModelComponent.model()));
            }

            return new class_10895.MultipartUnbakedModel(builder.build());
        }
    }

    @Environment(EnvType.CLIENT)
    public record class_10888(Map<String, class_1087$class_10892> models) {
        public static final Codec<BlockModelDefinition.class_10888> field_57938 = Codecs.nonEmptyMap(
                Codec.unboundedMap(Codec.STRING, class_1087$class_10892.field_57944)
            )
            .xmap(BlockModelDefinition.class_10888::new, BlockModelDefinition.class_10888::models);

        public void method_68508(
            StateManager<Block, BlockState> stateManager, Supplier<String> supplier, BiConsumer<BlockState, BakedModel.GroupableModel> biConsumer
        ) {
            this.models
                .forEach(
                    (string, resolvableModel) -> {
                        try {
                            Predicate<State<Block, BlockState>> predicate = BlockPropertiesPredicate.parse(stateManager, string);
                            BakedModel.GroupableModel groupableModel = resolvableModel.method_68515();

                            for (BlockState blockState : stateManager.getStates()) {
                                if (predicate.test(blockState)) {
                                    biConsumer.accept(blockState, groupableModel);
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

