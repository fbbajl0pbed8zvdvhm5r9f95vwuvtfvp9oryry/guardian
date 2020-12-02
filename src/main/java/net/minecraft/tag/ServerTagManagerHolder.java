package net.minecraft.tag;

import java.util.stream.Collectors;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityType;
import net.minecraft.fluid.Fluid;
import net.minecraft.item.Item;
import net.minecraft.world.event.GameEvent;

/**
 * A class containing the single static instance of {@link TagManager} on the server.
 */
public class ServerTagManagerHolder {
    private static volatile TagManager tagManager = TagManager.create(
        TagGroup.create(BlockTags.getRequiredTags().stream().collect(Collectors.toMap(Tag.Identified::getId, identified -> (Tag<Block>)identified))),
        TagGroup.create(ItemTags.getRequiredTags().stream().collect(Collectors.toMap(Tag.Identified::getId, identified -> (Tag<Item>)identified))),
        TagGroup.create(FluidTags.getRequiredTags().stream().collect(Collectors.toMap(Tag.Identified::getId, identified -> (Tag<Fluid>)identified))),
        TagGroup.create(
            EntityTypeTags.getRequiredTags().stream().collect(Collectors.toMap(Tag.Identified::getId, identified -> (Tag<EntityType<?>>)identified))
        ),
        TagGroup.create(GameEventTags.getRequiredTags().stream().collect(Collectors.toMap(Tag.Identified::getId, identified -> (Tag<GameEvent>)identified)))
    );

    public static TagManager getTagManager() {
        return tagManager;
    }

    public static void setTagManager(TagManager tagManager) {
        ServerTagManagerHolder.tagManager = tagManager;
    }
}

