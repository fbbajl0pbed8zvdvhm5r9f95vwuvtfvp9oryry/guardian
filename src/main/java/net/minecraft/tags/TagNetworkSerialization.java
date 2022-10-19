package net.minecraft.tags;

import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistrySynchronization;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.RegistryLayer;

public class TagNetworkSerialization {
    public static Map<ResourceKey<? extends Registry<?>>, NetworkPayload> serializeTagsToNetwork(LayeredRegistryAccess<RegistryLayer> layeredRegistryAccess) {
        return (Map)RegistrySynchronization.networkSafeRegistries(layeredRegistryAccess).map((registryEntry) -> {
            return Pair.of(registryEntry.key(), serializeToNetwork(registryEntry.value()));
        }).filter((pair) -> {
            return !((NetworkPayload)pair.getSecond()).isEmpty();
        }).collect(Collectors.toMap(Pair::getFirst, Pair::getSecond));
    }

    private static <T> NetworkPayload serializeToNetwork(Registry<T> registry) {
        Map<ResourceLocation, IntList> map = new HashMap();
        registry.getTags().forEach((pair) -> {
            HolderSet<T> holderSet = (HolderSet)pair.getSecond();
            IntList intList = new IntArrayList(holderSet.size());
            Iterator var5 = holderSet.iterator();

            while(var5.hasNext()) {
                Holder<T> holder = (Holder)var5.next();
                if (holder.kind() != Holder.Kind.REFERENCE) {
                    throw new IllegalStateException("Can't serialize unregistered value " + holder);
                }

                intList.add(registry.getId(holder.value()));
            }

            map.put(((TagKey)pair.getFirst()).location(), intList);
        });
        return new NetworkPayload(map);
    }

    public static <T> void deserializeTagsFromNetwork(ResourceKey<? extends Registry<T>> resourceKey, Registry<T> registry, NetworkPayload networkPayload, TagOutput<T> tagOutput) {
        networkPayload.tags.forEach((resourceLocation, intList) -> {
            TagKey<T> tagKey = TagKey.create(resourceKey, resourceLocation);
            IntStream var10000 = intList.intStream();
            Objects.requireNonNull(registry);
            List<Holder<T>> list = (List)var10000.mapToObj(registry::getHolder).flatMap(Optional::stream).collect(Collectors.toUnmodifiableList());
            tagOutput.accept(tagKey, list);
        });
    }

    public static final class NetworkPayload {
        final Map<ResourceLocation, IntList> tags;

        NetworkPayload(Map<ResourceLocation, IntList> map) {
            this.tags = map;
        }

        public void write(FriendlyByteBuf friendlyByteBuf) {
            friendlyByteBuf.writeMap(this.tags, FriendlyByteBuf::writeResourceLocation, FriendlyByteBuf::writeIntIdList);
        }

        public static NetworkPayload read(FriendlyByteBuf friendlyByteBuf) {
            return new NetworkPayload(friendlyByteBuf.readMap(FriendlyByteBuf::readResourceLocation, FriendlyByteBuf::readIntIdList));
        }

        public boolean isEmpty() {
            return this.tags.isEmpty();
        }
    }

    @FunctionalInterface
    public interface TagOutput<T> {
        void accept(TagKey<T> var1, List<Holder<T>> var2);
    }
}

