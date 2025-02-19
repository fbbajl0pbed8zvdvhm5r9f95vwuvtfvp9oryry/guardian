package net.minecraft.client.render.model.json;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelBakeSettings;
import net.minecraft.util.Identifier;
import net.minecraft.util.dynamic.Codecs;
import net.minecraft.util.math.AxisRotation;

@Environment(EnvType.CLIENT)
public record ModelVariant(Identifier modelId, ModelVariant.ModelState modelState, int weight) {
    public static final Codec<ModelVariant> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                Identifier.CODEC.fieldOf("model").forGetter(ModelVariant::modelId),
                ModelVariant.ModelState.CODEC.forGetter(ModelVariant::modelState),
                Codecs.POSITIVE_INT.optionalFieldOf("weight", 1).forGetter(ModelVariant::weight)
            )
            .apply(instance, ModelVariant::new)
    );

    public ModelVariant(Identifier model) {
        this(model, ModelVariant.ModelState.variantType, 1);
    }

    public ModelVariant withRotationX(AxisRotation amount) {
        return this.setState(this.modelState.setRotationX(amount));
    }

    public ModelVariant withRotationY(AxisRotation amount) {
        return this.setState(this.modelState.setRotationY(amount));
    }

    public ModelVariant withUVLock(boolean uvLock) {
        return this.setState(this.modelState.setUVLock(uvLock));
    }

    public ModelVariant withModel(Identifier modelId) {
        return new ModelVariant(modelId, this.modelState, this.weight);
    }

    public ModelVariant setState(ModelVariant.ModelState modelState) {
        return new ModelVariant(this.modelId, modelState, this.weight);
    }

    public ModelVariant withWeight(int weight) {
        return new ModelVariant(this.modelId, this.modelState, weight);
    }

    public ModelVariant with(ModelVariantOperator variantOperator) {
        return variantOperator.apply(this);
    }

    @Environment(EnvType.CLIENT)
    public record ModelState(AxisRotation x, AxisRotation y, boolean uvLock) {
        public static final MapCodec<ModelVariant.ModelState> CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    AxisRotation.CODEC.optionalFieldOf("x", AxisRotation.R0).forGetter(ModelVariant.ModelState::x),
                    AxisRotation.CODEC.optionalFieldOf("y", AxisRotation.R0).forGetter(ModelVariant.ModelState::y),
                    Codec.BOOL.optionalFieldOf("uvlock", false).forGetter(ModelVariant.ModelState::uvLock)
                )
                .apply(instance, ModelVariant.ModelState::new)
        );
        public static final ModelVariant.ModelState variantType = new ModelVariant.ModelState(AxisRotation.R0, AxisRotation.R0, false);

        public ModelBakeSettings asModelBakeSettings() {
            net.minecraft.client.render.model.ModelRotation modelRotation = net.minecraft.client.render.model.ModelRotation.rotate(this.x, this.y);
            return this.uvLock ? modelRotation.getUVModel() : modelRotation;
        }

        public ModelVariant.ModelState setRotationX(AxisRotation amount) {
            return new ModelVariant.ModelState(amount, this.y, this.uvLock);
        }

        public ModelVariant.ModelState setRotationY(AxisRotation amount) {
            return new ModelVariant.ModelState(this.x, amount, this.uvLock);
        }

        public ModelVariant.ModelState setUVLock(boolean uvLock) {
            return new ModelVariant.ModelState(this.x, this.y, uvLock);
        }
    }
}

