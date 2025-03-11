package net.minecraft;

import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.component.Component;
import net.minecraft.component.ComponentChanges;
import net.minecraft.component.ComponentType;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.RegistryKeys;

public record class_10936(Map<ComponentType<?>, Integer> addedComponents, Set<ComponentType<?>> removedComponents) {
    public static final PacketCodec<RegistryByteBuf, class_10936> field_58175 = PacketCodec.tuple(
        PacketCodecs.map(HashMap::new, PacketCodecs.registryValue(RegistryKeys.DATA_COMPONENT_TYPE), PacketCodecs.INTEGER, 256),
        class_10936::addedComponents,
        PacketCodecs.collection(HashSet::new, PacketCodecs.registryValue(RegistryKeys.DATA_COMPONENT_TYPE), 256),
        class_10936::removedComponents,
        class_10936::new
    );

    public static class_10936 method_68848(ComponentChanges componentChanges, class_10936.class_10937 function) {
        ComponentChanges.AddedRemovedPair addedRemovedPair = componentChanges.toAddedRemovedPair();
        Map<ComponentType<?>, Integer> map = new IdentityHashMap<>(addedRemovedPair.added().size());
        addedRemovedPair.added().forEach(component -> map.put(component.type(), function.apply((Component<?>)component)));
        return new class_10936(map, addedRemovedPair.removed());
    }

    public boolean method_68849(ComponentChanges componentChanges, class_10936.class_10937 function) {
        ComponentChanges.AddedRemovedPair addedRemovedPair = componentChanges.toAddedRemovedPair();
        if (!addedRemovedPair.removed().equals(this.removedComponents)) {
            return false;
        }

        if (this.addedComponents.size() != addedRemovedPair.added().size()) {
            return false;
        }

        for (Component<?> component : addedRemovedPair.added()) {
            Integer integer = this.addedComponents.get(component.type());
            if (integer == null) {
                return false;
            }

            Integer integer2 = function.apply(component);
            if (!integer2.equals(integer)) {
                return false;
            }
        }

        return true;
    }

    @FunctionalInterface
    public interface class_10937 extends Function<Component<?>, Integer> {
    }
}

