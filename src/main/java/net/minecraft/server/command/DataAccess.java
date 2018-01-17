package net.minecraft.server.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.command.argument.NbtPathArgument;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.text.Text;

public interface DataAccess {
    void setData(NbtCompound nbtCompound) throws CommandSyntaxException;

    NbtCompound getData() throws CommandSyntaxException;

    Text getSuccessForModified();

    Text getSuccessForPrint(NbtElement nbtElement);

    Text getSuccessForPrint(NbtPathArgument.NbtPath nbtPath, double d, int i);
}

