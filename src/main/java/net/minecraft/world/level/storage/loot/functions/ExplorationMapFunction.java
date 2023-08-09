package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Function6;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.StructureTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;

public class ExplorationMapFunction extends LootItemConditionalFunction {
    public static final TagKey<Structure> DEFAULT_DESTINATION;
    public static final MapDecoration.Type DEFAULT_DECORATION;
    public static final byte DEFAULT_ZOOM = 2;
    public static final int DEFAULT_SEARCH_RADIUS = 50;
    public static final boolean DEFAULT_SKIP_EXISTING = true;
    public static final Codec<ExplorationMapFunction> CODEC;
    private final TagKey<Structure> destination;
    private final MapDecoration.Type mapDecoration;
    private final byte zoom;
    private final int searchRadius;
    private final boolean skipKnownStructures;

    ExplorationMapFunction(List<LootItemCondition> list, TagKey<Structure> tagKey, MapDecoration.Type type, byte b, int i, boolean bl) {
        super(list);
        this.destination = tagKey;
        this.mapDecoration = type;
        this.zoom = b;
        this.searchRadius = i;
        this.skipKnownStructures = bl;
    }

    public LootItemFunctionType getType() {
        return LootItemFunctions.EXPLORATION_MAP;
    }

    public Set<LootContextParam<?>> getReferencedContextParams() {
        return ImmutableSet.of(LootContextParams.ORIGIN);
    }

    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        if (!itemStack.is(Items.MAP)) {
            return itemStack;
        } else {
            Vec3 vec3 = (Vec3)lootContext.getParamOrNull(LootContextParams.ORIGIN);
            if (vec3 != null) {
                ServerLevel serverLevel = lootContext.getLevel();
                BlockPos blockPos = serverLevel.findNearestMapStructure(this.destination, BlockPos.containing(vec3), this.searchRadius, this.skipKnownStructures);
                if (blockPos != null) {
                    ItemStack itemStack2 = MapItem.create(serverLevel, blockPos.getX(), blockPos.getZ(), this.zoom, true, true);
                    MapItem.renderBiomePreviewMap(serverLevel, itemStack2);
                    MapItemSavedData.addTargetDecoration(itemStack2, blockPos, "+", this.mapDecoration);
                    return itemStack2;
                }
            }

            return itemStack;
        }
    }

    public static Builder makeExplorationMap() {
        return new Builder();
    }

    static {
        DEFAULT_DESTINATION = StructureTags.ON_TREASURE_MAPS;
        DEFAULT_DECORATION = MapDecoration.Type.MANSION;
        CODEC = RecordCodecBuilder.create((instance) -> {
            return commonFields(instance).and(instance.group(ExtraCodecs.strictOptionalField(TagKey.codec(Registries.STRUCTURE), "destination", DEFAULT_DESTINATION).forGetter((explorationMapFunction) -> {
                return explorationMapFunction.destination;
            }), MapDecoration.Type.CODEC.optionalFieldOf("decoration", DEFAULT_DECORATION).forGetter((explorationMapFunction) -> {
                return explorationMapFunction.mapDecoration;
            }), ExtraCodecs.strictOptionalField(Codec.BYTE, "zoom", (byte)2).forGetter((explorationMapFunction) -> {
                return explorationMapFunction.zoom;
            }), ExtraCodecs.strictOptionalField(Codec.INT, "search_radius", 50).forGetter((explorationMapFunction) -> {
                return explorationMapFunction.searchRadius;
            }), ExtraCodecs.strictOptionalField(Codec.BOOL, "skip_existing_chunks", true).forGetter((explorationMapFunction) -> {
                return explorationMapFunction.skipKnownStructures;
            }))).apply(instance, (Function6)(ExplorationMapFunction::new));
        });
    }

    public static class Builder extends LootItemConditionalFunction.Builder<Builder> {
        private TagKey<Structure> destination;
        private MapDecoration.Type mapDecoration;
        private byte zoom;
        private int searchRadius;
        private boolean skipKnownStructures;

        public Builder() {
            this.destination = ExplorationMapFunction.DEFAULT_DESTINATION;
            this.mapDecoration = ExplorationMapFunction.DEFAULT_DECORATION;
            this.zoom = 2;
            this.searchRadius = 50;
            this.skipKnownStructures = true;
        }

        protected Builder getThis() {
            return this;
        }

        public Builder setDestination(TagKey<Structure> tagKey) {
            this.destination = tagKey;
            return this;
        }

        public Builder setMapDecoration(MapDecoration.Type type) {
            this.mapDecoration = type;
            return this;
        }

        public Builder setZoom(byte b) {
            this.zoom = b;
            return this;
        }

        public Builder setSearchRadius(int i) {
            this.searchRadius = i;
            return this;
        }

        public Builder setSkipKnownStructures(boolean bl) {
            this.skipKnownStructures = bl;
            return this;
        }

        public LootItemFunction build() {
            return new ExplorationMapFunction(this.getConditions(), this.destination, this.mapDecoration, this.zoom, this.searchRadius, this.skipKnownStructures);
        }
    }
}

