package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.particle.BillboardParticle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Frustum;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;

@Environment(EnvType.CLIENT)
public class class_11940 extends class_11938<BillboardParticle> {
    private final ParticleTextureSheet field_62631;
    final class_11944 field_62630 = new class_11944();

    public class_11940(ParticleManager particleManager, ParticleTextureSheet particleTextureSheet) {
        super(particleManager);
        this.field_62631 = particleTextureSheet;
    }

    @Override
    public class_11942 method_74276(Frustum frustum, Camera camera, float f) {
        for (BillboardParticle billboardParticle : this.field_62620) {
            if (frustum.method_74404(billboardParticle.x, billboardParticle.y, billboardParticle.z)) {
                try {
                    billboardParticle.render(this.field_62630, camera, f);
                } catch (Throwable throwable) {
                    CrashReport crashReport = CrashReport.create(throwable, "Rendering Particle");
                    CrashReportSection crashReportSection = crashReport.addElement("Particle being rendered");
                    crashReportSection.add("Particle", billboardParticle::toString);
                    crashReportSection.add("Particle Type", this.field_62631::toString);
                    throw new CrashException(crashReport);
                }
            }
        }

        return this.field_62630;
    }
}

