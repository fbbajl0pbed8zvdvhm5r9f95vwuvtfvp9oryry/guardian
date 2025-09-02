package net.minecraft.client.particle;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Queues;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11931;
import net.minecraft.class_11934;
import net.minecraft.class_11937;
import net.minecraft.class_11938;
import net.minecraft.class_11939;
import net.minecraft.class_11940;
import net.minecraft.class_11943;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleGroup;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.profiler.Profilers;

@Environment(EnvType.CLIENT)
public class ParticleManager {
    private static final List<ParticleTextureSheet> PARTICLE_TEXTURE_SHEETS = List.of(
        ParticleTextureSheet.SINGLE_QUADS, ParticleTextureSheet.ITEM_PICKUP, ParticleTextureSheet.ELDER_GUARDIANS
    );
    protected ClientWorld world;
    private final Map<ParticleTextureSheet, class_11938<?>> particles = Maps.newIdentityHashMap();
    private final Queue<EmitterParticle> newEmitterParticles = Queues.newArrayDeque();
    private final Queue<Particle> newParticles = Queues.newArrayDeque();
    private final Object2IntOpenHashMap<ParticleGroup> groupCounts = new Object2IntOpenHashMap<>();
    private final class_11939 field_62618;
    private final Random random = Random.create();

    public ParticleManager(ClientWorld clientWorld, class_11939 resourceReloader) {
        this.world = clientWorld;
        this.field_62618 = resourceReloader;
    }

    public void addEmitter(Entity entity, ParticleEffect parameters) {
        this.newEmitterParticles.add(new EmitterParticle(this.world, entity, parameters));
    }

    public void addEmitter(Entity entity, ParticleEffect parameters, int maxAge) {
        this.newEmitterParticles.add(new EmitterParticle(this.world, entity, parameters, maxAge));
    }

    @Nullable
    public Particle addParticle(ParticleEffect parameters, double x, double y, double z, double velocityX, double velocityY, double velocityZ) {
        Particle particle = this.createParticle(parameters, x, y, z, velocityX, velocityY, velocityZ);
        if (particle != null) {
            this.addParticle(particle);
            return particle;
        } else {
            return null;
        }
    }

    @Nullable
    private <T extends ParticleEffect> Particle createParticle(T parameters, double x, double y, double z, double velocityX, double velocityY, double velocityZ) {
        ParticleFactory<T> particleFactory = (ParticleFactory<T>)this.field_62618.method_74292().get(Registries.PARTICLE_TYPE.getRawId(parameters.getType()));
        return particleFactory == null ? null : particleFactory.createParticle(parameters, this.world, x, y, z, velocityX, velocityY, velocityZ, this.random);
    }

    public void addParticle(Particle particle) {
        Optional<ParticleGroup> optional = particle.getGroup();
        if (optional.isPresent()) {
            if (this.canAdd(optional.get())) {
                this.newParticles.add(particle);
                this.addTo(optional.get(), 1);
            }
        } else {
            this.newParticles.add(particle);
        }
    }

    public void tick() {
        this.particles.forEach((particleTextureSheet, lvt1) -> {
            Profilers.get().push(particleTextureSheet.name());
            lvt1.method_74287();
            Profilers.get().pop();
        });
        if (!this.newEmitterParticles.isEmpty()) {
            List<EmitterParticle> list = Lists.newArrayList();

            for (EmitterParticle emitterParticle : this.newEmitterParticles) {
                emitterParticle.tick();
                if (!emitterParticle.isAlive()) {
                    list.add(emitterParticle);
                }
            }

            this.newEmitterParticles.removeAll(list);
        }

        Particle particle;
        if (!this.newParticles.isEmpty()) {
            while ((particle = this.newParticles.poll()) != null) {
                this.particles.computeIfAbsent(particle.method_74274(), this::method_74281).method_74285(particle);
            }
        }
    }

    private class_11938<?> method_74281(ParticleTextureSheet particleTextureSheet) {
        if (particleTextureSheet == ParticleTextureSheet.ITEM_PICKUP) {
            return new class_11934(this);
        } else if (particleTextureSheet == ParticleTextureSheet.ELDER_GUARDIANS) {
            return new class_11931(this);
        } else {
            return particleTextureSheet == ParticleTextureSheet.NO_RENDER ? new class_11937(this) : new class_11940(this, particleTextureSheet);
        }
    }

    protected void addTo(ParticleGroup group, int count) {
        this.groupCounts.addTo(group, count);
    }

    public void method_74283(class_11943 lvt1, Frustum frustum, Camera camera, float f) {
        for (ParticleTextureSheet particleTextureSheet : PARTICLE_TEXTURE_SHEETS) {
            class_11938<?> lvt7 = this.particles.get(particleTextureSheet);
            if (lvt7 != null && !lvt7.method_74284()) {
                lvt1.method_74318(lvt7.method_74276(frustum, camera, f));
            }
        }
    }

    public void setWorld(@Nullable ClientWorld world) {
        this.world = world;
        this.clearParticles();
        this.newEmitterParticles.clear();
    }

    public String getDebugString() {
        return String.valueOf(this.particles.values().stream().mapToInt(class_11938::method_74289).sum());
    }

    /**
     * {@return whether another particle from {@code group} can be rendered by this
     * manager}
     */
    private boolean canAdd(ParticleGroup group) {
        return this.groupCounts.getInt(group) < group.maxCount();
    }

    public void clearParticles() {
        this.particles.clear();
        this.newParticles.clear();
        this.newEmitterParticles.clear();
        this.groupCounts.clear();
    }
}

