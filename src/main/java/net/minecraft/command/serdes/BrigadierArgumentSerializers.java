package net.minecraft.command.serdes;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.resource.Identifier;

public class BrigadierArgumentSerializers {
    public static void init() {
        ArgumentSerializers.register(new Identifier("brigadier:bool"), BoolArgumentType.class, new EmptyArgumentSerializer<>(BoolArgumentType::bool));
        ArgumentSerializers.register(new Identifier("brigadier:float"), FloatArgumentType.class, new FloatArgumentSerializer());
        ArgumentSerializers.register(new Identifier("brigadier:double"), DoubleArgumentType.class, new DoubleArgumentSerializer());
        ArgumentSerializers.register(new Identifier("brigadier:integer"), IntegerArgumentType.class, new IntegerArgumentSerializer());
        ArgumentSerializers.register(new Identifier("brigadier:string"), StringArgumentType.class, new StringArgumentSerializer());
    }

    public static byte minMaxFlags(boolean bl, boolean bl2) {
        byte b = 0;
        if (bl) {
            b = (byte)(b | 1);
        }

        if (bl2) {
            b = (byte)(b | 2);
        }

        return b;
    }

    public static boolean hasMin(byte b) {
        return (b & 1) != 0;
    }

    public static boolean hasMax(byte b) {
        return (b & 2) != 0;
    }
}

