package net.minecraft.command.serdes;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.unmapped.C_65593784;

public class BrigadierArgumentSerializers {
    public static void init() {
        ArgumentSerializers.register("brigadier:bool", BoolArgumentType.class, new EmptyArgumentSerializer<>(BoolArgumentType::bool));
        ArgumentSerializers.register("brigadier:float", FloatArgumentType.class, new FloatArgumentSerializer());
        ArgumentSerializers.register("brigadier:double", DoubleArgumentType.class, new DoubleArgumentSerializer());
        ArgumentSerializers.register("brigadier:integer", IntegerArgumentType.class, new IntegerArgumentSerializer());
        ArgumentSerializers.register("brigadier:long", LongArgumentType.class, new C_65593784());
        ArgumentSerializers.register("brigadier:string", StringArgumentType.class, new StringArgumentSerializer());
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

