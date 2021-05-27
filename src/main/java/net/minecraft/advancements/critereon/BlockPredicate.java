package net.minecraft.advancements.critereon;

import com.google.common.collect.ImmutableSet;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import java.util.Iterator;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.SerializationTags;
import net.minecraft.tags.Tag;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class BlockPredicate {
    public static final BlockPredicate ANY;
    @Nullable
    private final Tag<Block> tag;
    @Nullable
    private final Set<Block> blocks;
    private final StatePropertiesPredicate properties;
    private final NbtPredicate nbt;

    public BlockPredicate(@Nullable Tag<Block> tag, @Nullable Set<Block> set, StatePropertiesPredicate statePropertiesPredicate, NbtPredicate nbtPredicate) {
        this.tag = tag;
        this.blocks = set;
        this.properties = statePropertiesPredicate;
        this.nbt = nbtPredicate;
    }

    public boolean matches(ServerLevel serverLevel, BlockPos blockPos) {
        if (this == ANY) {
            return true;
        } else if (!serverLevel.isLoaded(blockPos)) {
            return false;
        } else {
            BlockState blockState = serverLevel.getBlockState(blockPos);
            if (this.tag != null && !blockState.is(this.tag)) {
                return false;
            } else if (this.blocks != null && !this.blocks.contains(blockState.getBlock())) {
                return false;
            } else if (!this.properties.matches(blockState)) {
                return false;
            } else {
                if (this.nbt != NbtPredicate.ANY) {
                    BlockEntity blockEntity = serverLevel.getBlockEntity(blockPos);
                    if (blockEntity == null || !this.nbt.matches((net.minecraft.nbt.Tag)blockEntity.save(new CompoundTag()))) {
                        return false;
                    }
                }

                return true;
            }
        }
    }

    public static BlockPredicate fromJson(@Nullable JsonElement jsonElement) {
        if (jsonElement != null && !jsonElement.isJsonNull()) {
            JsonObject jsonObject = GsonHelper.convertToJsonObject(jsonElement, "block");
            NbtPredicate nbtPredicate = NbtPredicate.fromJson(jsonObject.get("nbt"));
            Set<Block> set = null;
            JsonArray jsonArray = GsonHelper.getAsJsonArray(jsonObject, "blocks", (JsonArray)null);
            if (jsonArray != null) {
                ImmutableSet.Builder<Block> builder = ImmutableSet.builder();
                Iterator var6 = jsonArray.iterator();

                while(var6.hasNext()) {
                    JsonElement jsonElement2 = (JsonElement)var6.next();
                    ResourceLocation resourceLocation = new ResourceLocation(GsonHelper.convertToString(jsonElement2, "block"));
                    builder.add((Object)((Block)Registry.BLOCK.getOptional(resourceLocation).orElseThrow(() -> {
                        return new JsonSyntaxException("Unknown block id '" + resourceLocation + "'");
                    })));
                }

                set = builder.build();
            }

            Tag<Block> tag = null;
            if (jsonObject.has("tag")) {
                ResourceLocation resourceLocation2 = new ResourceLocation(GsonHelper.getAsString(jsonObject, "tag"));
                tag = SerializationTags.getInstance().getTagOrThrow(Registry.BLOCK_REGISTRY, resourceLocation2, (resourceLocationx) -> {
                    return new JsonSyntaxException("Unknown block tag '" + resourceLocationx + "'");
                });
            }

            StatePropertiesPredicate statePropertiesPredicate = StatePropertiesPredicate.fromJson(jsonObject.get("state"));
            return new BlockPredicate(tag, set, statePropertiesPredicate, nbtPredicate);
        } else {
            return ANY;
        }
    }

    public JsonElement serializeToJson() {
        if (this == ANY) {
            return JsonNull.INSTANCE;
        } else {
            JsonObject jsonObject = new JsonObject();
            if (this.blocks != null) {
                JsonArray jsonArray = new JsonArray();
                Iterator var3 = this.blocks.iterator();

                while(var3.hasNext()) {
                    Block block = (Block)var3.next();
                    jsonArray.add(Registry.BLOCK.getKey(block).toString());
                }

                jsonObject.add("blocks", jsonArray);
            }

            if (this.tag != null) {
                jsonObject.addProperty("tag", SerializationTags.getInstance().getIdOrThrow(Registry.BLOCK_REGISTRY, this.tag, () -> {
                    return new IllegalStateException("Unknown block tag");
                }).toString());
            }

            jsonObject.add("nbt", this.nbt.serializeToJson());
            jsonObject.add("state", this.properties.serializeToJson());
            return jsonObject;
        }
    }

    static {
        ANY = new BlockPredicate((Tag)null, (Set)null, StatePropertiesPredicate.ANY, NbtPredicate.ANY);
    }

    public static class Builder {
        @Nullable
        private Set<Block> blocks;
        @Nullable
        private Tag<Block> tag;
        private StatePropertiesPredicate properties;
        private NbtPredicate nbt;

        private Builder() {
            this.properties = StatePropertiesPredicate.ANY;
            this.nbt = NbtPredicate.ANY;
        }

        public static Builder block() {
            return new Builder();
        }

        public Builder of(Block... blocks) {
            this.blocks = ImmutableSet.copyOf((Object[])blocks);
            return this;
        }

        public Builder of(Iterable<Block> iterable) {
            this.blocks = ImmutableSet.copyOf(iterable);
            return this;
        }

        public Builder of(Tag<Block> tag) {
            this.tag = tag;
            return this;
        }

        public Builder hasNbt(CompoundTag compoundTag) {
            this.nbt = new NbtPredicate(compoundTag);
            return this;
        }

        public Builder setProperties(StatePropertiesPredicate statePropertiesPredicate) {
            this.properties = statePropertiesPredicate;
            return this;
        }

        public BlockPredicate build() {
            return new BlockPredicate(this.tag, this.blocks, this.properties, this.nbt);
        }
    }
}

