package net.minecraft.commands.functions;

import com.mojang.brigadier.CommandDispatcher;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.commands.FunctionInstantiationException;
import net.minecraft.commands.execution.UnboundEntryAction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;

public record PlainTextFunction<T>(ResourceLocation id, List<UnboundEntryAction<T>> entries) implements CommandFunction<T>, InstantiatedFunction<T> {
    public PlainTextFunction(ResourceLocation resourceLocation, List<UnboundEntryAction<T>> list) {
        this.id = resourceLocation;
        this.entries = list;
    }

    public InstantiatedFunction<T> instantiate(@Nullable CompoundTag compoundTag, CommandDispatcher<T> commandDispatcher, T object) throws FunctionInstantiationException {
        return this;
    }

    public ResourceLocation id() {
        return this.id;
    }

    public List<UnboundEntryAction<T>> entries() {
        return this.entries;
    }
}

