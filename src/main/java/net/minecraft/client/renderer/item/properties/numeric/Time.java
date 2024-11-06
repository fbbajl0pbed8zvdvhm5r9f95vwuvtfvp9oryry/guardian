package net.minecraft.client.renderer.item.properties.numeric;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

@Environment(EnvType.CLIENT)
public class Time extends NeedleDirectionHelper implements RangeSelectItemModelProperty {
    public static final MapCodec<Time> MAP_CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                Codec.BOOL.optionalFieldOf("wobble", true).forGetter(NeedleDirectionHelper::wobble),
                Codec.BOOL.optionalFieldOf("natural_only", true).forGetter(time -> time.naturalOnly)
            )
            .apply(instance, Time::new)
    );
    private final boolean naturalOnly;
    private final RandomSource randomSource = RandomSource.create();
    private final NeedleDirectionHelper.Wobbler wobbler;

    public Time(boolean bl, boolean bl2) {
        super(bl);
        this.naturalOnly = bl2;
        this.wobbler = this.newWobbler(0.9F);
    }

    @Override
    protected float calculate(ItemStack itemStack, ClientLevel clientLevel, int i, Entity entity) {
        float g;
        if (this.naturalOnly && !clientLevel.dimensionType().natural()) {
            g = this.randomSource.nextFloat();
        } else {
            g = clientLevel.getTimeOfDay(1.0F);
        }

        long l = clientLevel.getGameTime();
        if (this.wobbler.shouldUpdate(l)) {
            this.wobbler.update(l, g);
        }

        return this.wobbler.rotation();
    }

    @Override
    public MapCodec<Time> type() {
        return MAP_CODEC;
    }
}

