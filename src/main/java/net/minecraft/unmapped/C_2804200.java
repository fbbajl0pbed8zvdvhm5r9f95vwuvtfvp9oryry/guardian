package net.minecraft.unmapped;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class C_2804200 {
    static final ExecutorService f_7567162 = Executors.newFixedThreadPool(10, new C_8843576("Realms", null));
}

