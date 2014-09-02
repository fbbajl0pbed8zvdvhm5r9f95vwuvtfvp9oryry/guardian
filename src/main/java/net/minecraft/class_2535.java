package net.minecraft;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.render.model.BasicBakedModel;
import net.minecraft.client.render.model.TexturedBakedQuad;
import net.minecraft.client.render.model.json.BlockModel;
import net.minecraft.client.texture.Sprite;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class class_2535 {
    private final List field_11331 = Lists.newArrayList();
    private final List field_11332 = Lists.newArrayListWithCapacity(6);
    private final boolean field_11333;
    private Sprite field_11334;
    private boolean field_11335;
    private class_4801 field_11336;

    public class_2535(BlockModel var1) {
        this(var1.hasAmbientOcclusion(), var1.hasDepth(), new class_4801(var1.method_21810(), var1.method_21811(), var1.method_21812(), var1.method_21813()));
    }

    public class_2535(BakedModel var1, Sprite var2) {
        this(var1.useAmbientOcclusion(), var1.hasDepth(), var1.method_10377());
        this.field_11334 = var1.getParticleSprite();

        for (Direction var6 : Direction.values()) {
            this.method_10422(var1, var2, var6);
        }

        this.method_10421(var1, var2);
    }

    private void method_10422(BakedModel var1, Sprite var2, Direction var3) {
        for (BakedQuad var5 : var1.getByDirection(var3)) {
            this.method_10423(var3, new TexturedBakedQuad(var5, var2));
        }
    }

    private void method_10421(BakedModel var1, Sprite var2) {
        for (BakedQuad var4 : var1.getQuads()) {
            this.method_10419(new TexturedBakedQuad(var4, var2));
        }
    }

    private class_2535(boolean var1, boolean var2, class_4801 var3) {
        for (Direction var7 : Direction.values()) {
            this.field_11332.add(Lists.newArrayList());
        }

        this.field_11333 = var1;
        this.field_11335 = var2;
        this.field_11336 = var3;
    }

    public class_2535 method_10423(Direction var1, BakedQuad var2) {
        ((List)this.field_11332.get(var1.ordinal())).add(var2);
        return this;
    }

    public class_2535 method_10419(BakedQuad var1) {
        this.field_11331.add(var1);
        return this;
    }

    public class_2535 method_10420(Sprite var1) {
        this.field_11334 = var1;
        return this;
    }

    public BakedModel method_10424() {
        if (this.field_11334 == null) {
            throw new RuntimeException("Missing particle!");
        } else {
            return new BasicBakedModel(this.field_11331, this.field_11332, this.field_11333, this.field_11335, this.field_11334, this.field_11336);
        }
    }
}

