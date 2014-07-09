package net.minecraft.util;

import com.google.common.base.Function;
import java.util.Arrays;
import java.util.List;

class IterableBuilder__ArrayToListFunction implements Function {
    private IterableBuilder__ArrayToListFunction() {
    }

    public List apply(Object[] var1) {
        return Arrays.asList(var1);
    }
}

