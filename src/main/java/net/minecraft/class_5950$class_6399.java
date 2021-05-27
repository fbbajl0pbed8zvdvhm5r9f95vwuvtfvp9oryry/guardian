package net.minecraft;

import java.util.List;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.client.util.profiler.SamplingRecorder;

class class_5950$class_6399 extends SamplingRecorder {
    private final List<SamplingRecorder> field_33890;

    class_5950$class_6399(String string, List<SamplingRecorder> list) {
        super(string, list.get(0).method_37172(), () -> method_37186(list), () -> method_37185(list), method_37183(list));
        this.field_33890 = list;
    }

    private static SamplingRecorder.ValueConsumer method_37183(List<SamplingRecorder> list) {
        return d -> list.stream().anyMatch(samplingRecorder -> samplingRecorder.writeAction != null ? samplingRecorder.writeAction.accept(d) : false);
    }

    private static void method_37185(List<SamplingRecorder> list) {
        for (SamplingRecorder samplingRecorder : list) {
            samplingRecorder.start();
        }
    }

    private static double method_37186(List<SamplingRecorder> list) {
        double d = 0.0;

        for (SamplingRecorder samplingRecorder : list) {
            d += samplingRecorder.method_37170().getAsDouble();
        }

        return d / list.size();
    }

    @Override
    public boolean equals(@Nullable Object object) {
        if (this == object) {
            return true;
        }

        if (object == null || this.getClass() != object.getClass()) {
            return false;
        }

        if (!super.equals(object)) {
            return false;
        }

        class_5950$class_6399 samplingRecorder = (class_5950$class_6399)object;
        return this.field_33890.equals(samplingRecorder.field_33890);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), this.field_33890);
    }
}

