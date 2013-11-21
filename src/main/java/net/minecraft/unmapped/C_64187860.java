package net.minecraft.unmapped;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class C_64187860 {
    static final ExecutorService f_29340829 = Executors.newFixedThreadPool(10, new C_64187860__C_81639190("Realms", null));
}

