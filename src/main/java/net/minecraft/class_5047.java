package net.minecraft;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_5047 {
    static final ExecutorService field_22791 = Executors.newFixedThreadPool(10, new class_5049("Realms", null));
}

