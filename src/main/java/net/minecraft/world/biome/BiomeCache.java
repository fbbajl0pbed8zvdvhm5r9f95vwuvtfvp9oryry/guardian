package net.minecraft.world.biome;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.collection.LongObjectStorage;
import net.minecraft.world.LayeredBiomeSource;

public class BiomeCache {
    private final LayeredBiomeSource biomeSource;
    private long field_4666;
    private LongObjectStorage field_4667 = new LongObjectStorage();
    private List slots = Lists.newArrayList();

    public BiomeCache(LayeredBiomeSource var1) {
        this.biomeSource = var1;
    }

    public class_1173 method_3841(int var1, int var2) {
        var1 >>= 4;
        var2 >>= 4;
        long var3 = var1 & 4294967295L | (var2 & 4294967295L) << 32;
        class_1173 var5 = (class_1173)this.field_4667.get(var3);
        if (var5 == null) {
            var5 = new class_1173(this, var1, var2);
            this.field_4667.set(var3, var5);
            this.slots.add(var5);
        }

        var5.field_4674 = MinecraftServer.getTimeMillis();
        return var5;
    }

    public Biome method_3843(int var1, int var2, Biome var3) {
        Biome var4 = this.method_3841(var1, var2).method_3845(var1, var2);
        return var4 == null ? var3 : var4;
    }

    public void method_3840() {
        long var1 = MinecraftServer.getTimeMillis();
        long var3 = var1 - this.field_4666;
        if (var3 > 7500L || var3 < 0L) {
            this.field_4666 = var1;

            for (int var5 = 0; var5 < this.slots.size(); var5++) {
                class_1173 var6 = (class_1173)this.slots.get(var5);
                long var7 = var1 - var6.field_4674;
                if (var7 > 30000L || var7 < 0L) {
                    this.slots.remove(var5--);
                    long var9 = var6.field_4672 & 4294967295L | (var6.field_4673 & 4294967295L) << 32;
                    this.field_4667.remove(var9);
                }
            }
        }
    }

    public Biome[] method_3844(int var1, int var2) {
        return this.method_3841(var1, var2).field_4671;
    }
}

