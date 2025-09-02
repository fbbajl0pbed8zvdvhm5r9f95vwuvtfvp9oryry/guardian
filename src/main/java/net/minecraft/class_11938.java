package net.minecraft;

import com.google.common.collect.EvictingQueue;
import java.util.Iterator;
import java.util.Queue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Frustum;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;

@Environment(EnvType.CLIENT)
public abstract class class_11938<P extends Particle> {
    private static final int field_62621 = 16384;
    protected final ParticleManager field_62619;
    protected final Queue<P> field_62620 = EvictingQueue.create(16384);

    public class_11938(ParticleManager particleManager) {
        this.field_62619 = particleManager;
    }

    public boolean method_74284() {
        return this.field_62620.isEmpty();
    }

    public void method_74287() {
        if (!this.field_62620.isEmpty()) {
            Iterator<P> iterator = this.field_62620.iterator();

            while (iterator.hasNext()) {
                P particle = iterator.next();
                this.method_74288(particle);
                if (!particle.isAlive()) {
                    particle.getGroup().ifPresent(particleGroup -> this.field_62619.addTo(particleGroup, -1));
                    iterator.remove();
                }
            }
        }
    }

    private void method_74288(Particle particle) {
        try {
            particle.tick();
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.create(throwable, "Ticking Particle");
            CrashReportSection crashReportSection = crashReport.addElement("Particle being ticked");
            crashReportSection.add("Particle", particle::toString);
            crashReportSection.add("Particle Type", particle.method_74274()::toString);
            throw new CrashException(crashReport);
        }
    }

    public void method_74285(Particle particle) {
        this.field_62620.add((P)particle);
    }

    public int method_74289() {
        return this.field_62620.size();
    }

    public abstract class_11942 method_74276(Frustum frustum, Camera camera, float f);

    public Queue<P> method_74290() {
        return this.field_62620;
    }
}

