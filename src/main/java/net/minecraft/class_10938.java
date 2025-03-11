package net.minecraft;

import com.mojang.datafixers.DataFixUtils;
import java.util.Optional;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;

public interface class_10938 {
    class_10938 field_58176 = new class_10938() {
        @Override
        public String toString() {
            return "<empty>";
        }

        @Override
        public boolean method_68850(ItemStack itemStack, class_10936.class_10937 function) {
            return itemStack.isEmpty();
        }
    };
    PacketCodec<RegistryByteBuf, class_10938> field_58177 = PacketCodecs.optional(class_10938.class_10939.field_58178)
        .xmap(
            optional -> DataFixUtils.orElse((Optional<? extends class_10938>)optional, field_58176),
            lvt0 -> lvt0 instanceof class_10938.class_10939 record ? Optional.of(record) : Optional.empty()
        );

    boolean method_68850(ItemStack itemStack, class_10936.class_10937 function);

    static class_10938 method_68853(ItemStack itemStack, class_10936.class_10937 function) {
        return itemStack.isEmpty()
            ? field_58176
            : new class_10938.class_10939(
                itemStack.getRegistryEntry(), itemStack.getCount(), class_10936.method_68848(itemStack.getComponentChanges(), function)
            );
    }

    record class_10939(RegistryEntry<Item> item, int count, class_10936 components) implements class_10938 {
        public static final PacketCodec<RegistryByteBuf, class_10938.class_10939> field_58178 = PacketCodec.tuple(
            PacketCodecs.registryEntry(RegistryKeys.ITEM),
            class_10938.class_10939::item,
            PacketCodecs.VAR_INT,
            class_10938.class_10939::count,
            class_10936.field_58175,
            class_10938.class_10939::components,
            class_10938.class_10939::new
        );

        @Override
        public boolean method_68850(ItemStack itemStack, class_10936.class_10937 function) {
            if (this.count != itemStack.getCount()) {
                return false;
            } else {
                return !this.item.equals(itemStack.getRegistryEntry()) ? false : this.components.method_68849(itemStack.getComponentChanges(), function);
            }
        }
    }
}

