package net.minecraft.tag;

import java.util.stream.Collectors;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityType;
import net.minecraft.fluid.Fluid;
import net.minecraft.item.Item;

/**
 * A class containing the single static instance of {@link TagManager} on the server.
 */
public class ServerTagManagerHolder {
    private static volatile TagManager tagManager = TagManager.create(
        TagGroup.create(BlockTags.method_31072().stream().collect(Collectors.toMap(Tag.Identified::getId, identified -> (Tag<Block>)identified))),
        TagGroup.create(ItemTags.method_31074().stream().collect(Collectors.toMap(Tag.Identified::getId, identified -> (Tag<Item>)identified))),
        TagGroup.create(FluidTags.all().stream().collect(Collectors.toMap(Tag.Identified::getId, identified -> (Tag<Fluid>)identified))),
        TagGroup.create(EntityTypeTags.method_31073().stream().collect(Collectors.toMap(Tag.Identified::getId, identified -> (Tag<EntityType<?>>)identified)))
    );

    public static TagManager getTagManager() {
        return tagManager;
    }

    public static void setTagManager(TagManager tagManager) {
        ServerTagManagerHolder.tagManager = tagManager;
    }
}

