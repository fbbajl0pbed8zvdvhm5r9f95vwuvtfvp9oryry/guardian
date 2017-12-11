package net.minecraft.tag;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;

public class TagManager implements ResourceReloadListener {
    private final SerializableTagCollection<Block> blockTags = new SerializableTagCollection<>(Block.REGISTRY, "tags/blocks", "block");
    private final SerializableTagCollection<Item> itemTags = new SerializableTagCollection<>(Item.REGISTRY, "tags/items", "item");

    public SerializableTagCollection<Block> getBlockTags() {
        return this.blockTags;
    }

    public SerializableTagCollection<Item> getItemTags() {
        return this.itemTags;
    }

    public void clear() {
        this.blockTags.clear();
        this.itemTags.clear();
    }

    @Override
    public void reload(ResourceManager resourceManager) {
        this.clear();
        this.blockTags.load(resourceManager);
        this.itemTags.load(resourceManager);
        BlockTags.reset(this.blockTags);
        ItemTags.reset(this.itemTags);
    }

    public void serialize(PacketByteBuf packetByteBuf) {
        this.blockTags.serialize(packetByteBuf);
        this.itemTags.serialize(packetByteBuf);
    }

    public static TagManager deserialize(PacketByteBuf packetByteBuf) {
        TagManager tagManager = new TagManager();
        tagManager.getBlockTags().deserialize(packetByteBuf);
        tagManager.getItemTags().deserialize(packetByteBuf);
        return tagManager;
    }
}

