package net.minecraft.tag;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityType;
import net.minecraft.fluid.Fluid;
import net.minecraft.item.Item;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;
import net.minecraft.unmapped.C_5142493;
import net.minecraft.unmapped.C_9856223;
import net.minecraft.util.registry.Registry;

public class TagManager implements ResourceReloadListener<TagManager.C_8471039> {
    private final SerializableTagCollection<Block> blockTags = new SerializableTagCollection<>(Registry.BLOCK, "tags/blocks", "block");
    private final SerializableTagCollection<Item> itemTags = new SerializableTagCollection<>(Registry.ITEM, "tags/items", "item");
    private final SerializableTagCollection<Fluid> fluidTags = new SerializableTagCollection<>(Registry.FLUID, "tags/fluids", "fluid");
    private final SerializableTagCollection<EntityType<?>> f_5560188 = new SerializableTagCollection<>(Registry.ENTITY_TYPE, "tags/entity_types", "entity_type");

    public SerializableTagCollection<Block> getBlockTags() {
        return this.blockTags;
    }

    public SerializableTagCollection<Item> getItemTags() {
        return this.itemTags;
    }

    public SerializableTagCollection<Fluid> getFluidTags() {
        return this.fluidTags;
    }

    public SerializableTagCollection<EntityType<?>> m_7078913() {
        return this.f_5560188;
    }

    public void clear() {
        this.blockTags.clear();
        this.itemTags.clear();
        this.fluidTags.clear();
        this.f_5560188.clear();
    }

    public void serialize(PacketByteBuf packetByteBuf) {
        this.blockTags.serialize(packetByteBuf);
        this.itemTags.serialize(packetByteBuf);
        this.fluidTags.serialize(packetByteBuf);
        this.f_5560188.serialize(packetByteBuf);
    }

    public static TagManager deserialize(PacketByteBuf packetByteBuf) {
        TagManager tagManager = new TagManager();
        tagManager.getBlockTags().deserialize(packetByteBuf);
        tagManager.getItemTags().deserialize(packetByteBuf);
        tagManager.getFluidTags().deserialize(packetByteBuf);
        tagManager.m_7078913().deserialize(packetByteBuf);
        return tagManager;
    }

    @Override
    public CompletableFuture<TagManager.C_8471039> m_4229852(ResourceManager resourceManager, C_5142493 c_5142493) {
        CompletableFuture<Map<Identifier, Tag.Builder<Block>>> completableFuture = this.blockTags.load(resourceManager);
        CompletableFuture<Map<Identifier, Tag.Builder<Item>>> completableFuture2 = this.itemTags.load(resourceManager);
        CompletableFuture<Map<Identifier, Tag.Builder<Fluid>>> completableFuture3 = this.fluidTags.load(resourceManager);
        CompletableFuture<Map<Identifier, Tag.Builder<EntityType<?>>>> completableFuture4 = this.f_5560188.load(resourceManager);
        return CompletableFuture.allOf(completableFuture, completableFuture2, completableFuture3, completableFuture4)
            .thenApply(
                void_ -> new TagManager.C_8471039(completableFuture.join(), completableFuture2.join(), completableFuture3.join(), completableFuture4.join())
            );
    }

    public void m_1532676(ResourceManager resourceManager, TagManager.C_8471039 c_8471039, C_5142493 c_5142493) {
        this.clear();
        this.blockTags.m_3229119(c_8471039.f_8789267);
        this.itemTags.m_3229119(c_8471039.f_1677280);
        this.fluidTags.m_3229119(c_8471039.f_2252565);
        this.f_5560188.m_3229119(c_8471039.f_7811951);
        BlockTags.reset(this.blockTags);
        ItemTags.reset(this.itemTags);
        FluidTags.reset(this.fluidTags);
        C_9856223.m_1710197(this.f_5560188);
    }

    public static class C_8471039 {
        final Map<Identifier, Tag.Builder<Block>> f_8789267;
        final Map<Identifier, Tag.Builder<Item>> f_1677280;
        final Map<Identifier, Tag.Builder<Fluid>> f_2252565;
        final Map<Identifier, Tag.Builder<EntityType<?>>> f_7811951;

        public C_8471039(
            Map<Identifier, Tag.Builder<Block>> map,
            Map<Identifier, Tag.Builder<Item>> map2,
            Map<Identifier, Tag.Builder<Fluid>> map3,
            Map<Identifier, Tag.Builder<EntityType<?>>> map4
        ) {
            this.f_8789267 = map;
            this.f_1677280 = map2;
            this.f_2252565 = map3;
            this.f_7811951 = map4;
        }
    }
}

