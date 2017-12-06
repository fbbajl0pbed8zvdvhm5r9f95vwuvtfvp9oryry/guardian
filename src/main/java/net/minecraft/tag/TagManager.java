package net.minecraft.tag;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;

public class TagManager implements ResourceReloadListener {
    private final TagCollection<Block> blockTags = new TagCollection<>(Block.REGISTRY, "tags/blocks");
    private final TagCollection<Item> itemTags = new TagCollection<>(Item.REGISTRY, "tags/items");

    public TagCollection<Block> getBlockTags() {
        return this.blockTags;
    }

    public TagCollection<Item> getItemTags() {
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
        this.blockTags.m_76686831(packetByteBuf);
        this.itemTags.m_76686831(packetByteBuf);
    }

    public static TagManager deserialize(PacketByteBuf packetByteBuf) {
        TagManager tagManager = new TagManager();
        tagManager.getBlockTags().m_41042709(packetByteBuf);
        tagManager.getItemTags().m_41042709(packetByteBuf);
        return tagManager;
    }
}

