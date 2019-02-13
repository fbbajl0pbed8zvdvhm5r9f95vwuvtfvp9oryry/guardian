package net.minecraft.tag;

import com.mojang.datafixers.util.Pair;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityType;
import net.minecraft.fluid.Fluid;
import net.minecraft.item.Item;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;
import net.minecraft.unmapped.C_41742216;
import net.minecraft.unmapped.C_74621486;
import net.minecraft.util.registry.Registry;

public class TagManager implements ResourceReloadListener {
    private final SerializableTagCollection<Block> blockTags = new SerializableTagCollection<>(Registry.BLOCK, "tags/blocks", "block");
    private final SerializableTagCollection<Item> itemTags = new SerializableTagCollection<>(Registry.ITEM, "tags/items", "item");
    private final SerializableTagCollection<Fluid> fluidTags = new SerializableTagCollection<>(Registry.FLUID, "tags/fluids", "fluid");
    private final SerializableTagCollection<EntityType<?>> f_49744485 = new SerializableTagCollection<>(
        Registry.ENTITY_TYPE, "tags/entity_types", "entity_type"
    );

    public SerializableTagCollection<Block> getBlockTags() {
        return this.blockTags;
    }

    public SerializableTagCollection<Item> getItemTags() {
        return this.itemTags;
    }

    public SerializableTagCollection<Fluid> getFluidTags() {
        return this.fluidTags;
    }

    public SerializableTagCollection<EntityType<?>> m_09216215() {
        return this.f_49744485;
    }

    public void clear() {
        this.blockTags.clear();
        this.itemTags.clear();
        this.fluidTags.clear();
        this.f_49744485.clear();
    }

    public void serialize(PacketByteBuf packetByteBuf) {
        this.blockTags.serialize(packetByteBuf);
        this.itemTags.serialize(packetByteBuf);
        this.fluidTags.serialize(packetByteBuf);
        this.f_49744485.serialize(packetByteBuf);
    }

    public static TagManager deserialize(PacketByteBuf packetByteBuf) {
        TagManager tagManager = new TagManager();
        tagManager.getBlockTags().deserialize(packetByteBuf);
        tagManager.getItemTags().deserialize(packetByteBuf);
        tagManager.getFluidTags().deserialize(packetByteBuf);
        tagManager.m_09216215().deserialize(packetByteBuf);
        return tagManager;
    }

    @Override
    public CompletableFuture<Void> m_24588393(
        ResourceReloadListener.C_61012229 c_61012229,
        ResourceManager resourceManager,
        C_74621486 c_74621486,
        C_74621486 c_746214862,
        Executor executor,
        Executor executor2
    ) {
        CompletableFuture<Map<Identifier, Tag.Builder<Block>>> completableFuture = this.blockTags.load(resourceManager, executor);
        CompletableFuture<Map<Identifier, Tag.Builder<Item>>> completableFuture2 = this.itemTags.load(resourceManager, executor);
        CompletableFuture<Map<Identifier, Tag.Builder<Fluid>>> completableFuture3 = this.fluidTags.load(resourceManager, executor);
        CompletableFuture<Map<Identifier, Tag.Builder<EntityType<?>>>> completableFuture4 = this.f_49744485.load(resourceManager, executor);
        return completableFuture.thenCombine(completableFuture2, Pair::of)
            .thenCombine(
                completableFuture3.thenCombine(completableFuture4, Pair::of),
                (pair, pair2) -> new TagManager.C_54933457(
                    (Map<Identifier, Tag.Builder<Block>>)pair.getFirst(),
                    (Map<Identifier, Tag.Builder<Item>>)pair.getSecond(),
                    (Map<Identifier, Tag.Builder<Fluid>>)pair2.getFirst(),
                    (Map<Identifier, Tag.Builder<EntityType<?>>>)pair2.getSecond()
                )
            )
            .thenCompose(c_61012229::m_66684198)
            .thenAcceptAsync(c_54933457 -> {
                this.clear();
                this.blockTags.m_13503122(c_54933457.f_94216360);
                this.itemTags.m_13503122(c_54933457.f_88280583);
                this.fluidTags.m_13503122(c_54933457.f_71690049);
                this.f_49744485.m_13503122(c_54933457.f_58931515);
                BlockTags.reset(this.blockTags);
                ItemTags.reset(this.itemTags);
                FluidTags.reset(this.fluidTags);
                C_41742216.m_87991946(this.f_49744485);
            }, executor2);
    }

    public static class C_54933457 {
        final Map<Identifier, Tag.Builder<Block>> f_94216360;
        final Map<Identifier, Tag.Builder<Item>> f_88280583;
        final Map<Identifier, Tag.Builder<Fluid>> f_71690049;
        final Map<Identifier, Tag.Builder<EntityType<?>>> f_58931515;

        public C_54933457(
            Map<Identifier, Tag.Builder<Block>> map,
            Map<Identifier, Tag.Builder<Item>> map2,
            Map<Identifier, Tag.Builder<Fluid>> map3,
            Map<Identifier, Tag.Builder<EntityType<?>>> map4
        ) {
            this.f_94216360 = map;
            this.f_88280583 = map2;
            this.f_71690049 = map3;
            this.f_58931515 = map4;
        }
    }
}

