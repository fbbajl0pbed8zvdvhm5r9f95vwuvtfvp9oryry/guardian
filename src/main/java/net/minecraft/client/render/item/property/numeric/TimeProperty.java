package net.minecraft.client.render.item.property.numeric;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.random.Random;

@Environment(EnvType.CLIENT)
public class TimeProperty extends NeedleAngleState implements NumericProperty {
    public static final MapCodec<TimeProperty> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                Codec.BOOL.optionalFieldOf("wobble", true).forGetter(NeedleAngleState::hasWobble),
                Codec.BOOL.optionalFieldOf("natural_only", true).forGetter(property -> property.naturalOnly)
            )
            .apply(instance, TimeProperty::new)
    );
    private final boolean naturalOnly;
    private final Random random = Random.create();
    private final NeedleAngleState.Angler angler;

    public TimeProperty(boolean wobble, boolean naturalOnly) {
        super(wobble);
        this.naturalOnly = naturalOnly;
        this.angler = this.createAngler(0.9F);
    }

    @Override
    protected float getAngle(ItemStack stack, ClientWorld world, int seed, Entity user) {
        float g;
        if (this.naturalOnly && !world.getDimension().natural()) {
            g = this.random.nextFloat();
        } else {
            g = world.getSkyAngle(1.0F);
        }

        long l = world.getTime();
        if (this.angler.shouldUpdate(l)) {
            this.angler.update(l, g);
        }

        return this.angler.getAngle();
    }

    @Override
    public MapCodec<TimeProperty> getCodec() {
        return CODEC;
    }
}

