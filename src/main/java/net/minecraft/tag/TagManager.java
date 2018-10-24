package net.minecraft.tag;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityType;
import net.minecraft.fluid.Fluid;
import net.minecraft.item.Item;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;
import net.minecraft.unmapped.C_9856223;
import net.minecraft.util.registry.Registry;

public class TagManager implements ResourceReloadListener {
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

    @Override
    public void reload(ResourceManager resourceManager) {
        this.clear();
        this.blockTags.load(resourceManager);
        this.itemTags.load(resourceManager);
        this.fluidTags.load(resourceManager);
        this.f_5560188.load(resourceManager);
        BlockTags.reset(this.blockTags);
        ItemTags.reset(this.itemTags);
        FluidTags.reset(this.fluidTags);
        C_9856223.m_1710197(this.f_5560188);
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
}

