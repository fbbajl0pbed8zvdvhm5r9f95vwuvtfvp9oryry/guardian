package net.minecraft;

import java.util.concurrent.CompletableFuture;
import net.minecraft.tag.RequiredTagList;
import net.minecraft.tag.TagGroup;

class class_3505$class_5751<T> {
    private final RequiredTagList<T> field_28313;
    private final CompletableFuture<? extends TagGroup<T>> field_28314;

    private class_3505$class_5751(RequiredTagList<T> requiredTagList, CompletableFuture<? extends TagGroup<T>> completableFuture) {
        this.field_28313 = requiredTagList;
        this.field_28314 = completableFuture;
    }

    public void method_33183(class_5415$class_5749 lvt1) {
        lvt1.method_33172(this.field_28313.getRegistryKey(), (TagGroup<T>)this.field_28314.join());
    }
}

