package net.minecraft.util;

import java.util.function.Function;
import javax.annotation.Nullable;

public class SingleKeyCache<K, V> {
    private final Function<K, V> computeValue;
    @Nullable
    private K cacheKey = (K)null;
    @Nullable
    private V cachedValue;

    public SingleKeyCache(Function<K, V> function) {
        this.computeValue = function;
    }

    public V getValue(K param1) {
        // $VF: Couldn't be decompiled
        // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
        //
        // Bytecode:
        // 00: aload 0
        // 01: getfield net/minecraft/util/SingleKeyCache.cachedValue Ljava/lang/Object;
        // 04: ifnull 12
        // 07: aload 0
        // 08: getfield net/minecraft/util/SingleKeyCache.cacheKey Ljava/lang/Object;
        // 0b: aload 1
        // 0c: invokestatic java/util/Objects.equals (Ljava/lang/Object;Ljava/lang/Object;)Z
        // 0f: ifne 25
        // 12: aload 0
        // 13: aload 0
        // 14: getfield net/minecraft/util/SingleKeyCache.computeValue Ljava/util/function/Function;
        // 17: aload 1
        // 18: invokeinterface java/util/function/Function.apply (Ljava/lang/Object;)Ljava/lang/Object; 2
        // 1d: putfield net/minecraft/util/SingleKeyCache.cachedValue Ljava/lang/Object;
        // 20: aload 0
        // 21: aload 1
        // 22: putfield net/minecraft/util/SingleKeyCache.cacheKey Ljava/lang/Object;
        // 25: aload 0
        // 26: getfield net/minecraft/util/SingleKeyCache.cachedValue Ljava/lang/Object;
        // 29: areturn
    }
}

