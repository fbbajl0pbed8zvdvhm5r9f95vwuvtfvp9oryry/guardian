package net.minecraft.world.level.block;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class TorchBlock extends BaseTorchBlock {
    protected static final MapCodec<SimpleParticleType> PARTICLE_OPTIONS_FIELD;
    public static final MapCodec<TorchBlock> CODEC;
    protected final SimpleParticleType flameParticle;

    public MapCodec<? extends TorchBlock> codec() {
        return CODEC;
    }

    protected TorchBlock(SimpleParticleType simpleParticleType, BlockBehaviour.Properties properties) {
        super(properties);
        this.flameParticle = simpleParticleType;
    }

    public void animateTick(BlockState blockState, Level level, BlockPos blockPos, RandomSource randomSource) {
        double d = (double)blockPos.getX() + 0.5;
        double e = (double)blockPos.getY() + 0.7;
        double f = (double)blockPos.getZ() + 0.5;
        level.addParticle(ParticleTypes.SMOKE, d, e, f, 0.0, 0.0, 0.0);
        level.addParticle(this.flameParticle, d, e, f, 0.0, 0.0, 0.0);
    }

    static {
        PARTICLE_OPTIONS_FIELD = BuiltInRegistries.PARTICLE_TYPE.byNameCodec().comapFlatMap((particleType) -> {
            DataResult var10000;
            if (particleType instanceof SimpleParticleType simpleParticleType) {
                var10000 = DataResult.success(simpleParticleType);
            } else {
                var10000 = DataResult.error(() -> {
                    return "Not a SimpleParticleType: " + particleType;
                });
            }

            return var10000;
        }, (simpleParticleType) -> {
            return simpleParticleType;
        }).fieldOf("particle_options");
        CODEC = RecordCodecBuilder.mapCodec((instance) -> {
            return instance.group(PARTICLE_OPTIONS_FIELD.forGetter((torchBlock) -> {
                return torchBlock.flameParticle;
            }), propertiesCodec()).apply(instance, (BiFunction)(TorchBlock::new));
        });
    }
}

