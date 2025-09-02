package net.minecraft.network;

import com.mojang.logging.LogUtils;
import javax.annotation.Nullable;
import net.minecraft.class_11980;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import org.slf4j.Logger;

public class NetworkThreadUtils {
    private static final Logger LOGGER = LogUtils.getLogger();

    public static <T extends PacketListener> void forceMainThread(Packet<T> packet, T listener, ServerWorld world) throws OffThreadException {
        forceMainThread(packet, listener, world.getServer().method_74432());
    }

    public static <T extends PacketListener> void forceMainThread(Packet<T> packet, T listener, class_11980 autoCloseable) throws OffThreadException {
        if (!autoCloseable.method_74447()) {
            autoCloseable.method_74448(listener, packet);
            throw OffThreadException.INSTANCE;
        }
    }

    public static <T extends PacketListener> CrashException createCrashException(Exception exception, Packet<T> packet, T listener) {
        if (exception instanceof CrashException crashException) {
            fillCrashReport(crashException.getReport(), listener, packet);
            return crashException;
        } else {
            CrashReport crashReport = CrashReport.create(exception, "Main thread packet handler");
            fillCrashReport(crashReport, listener, packet);
            return new CrashException(crashReport);
        }
    }

    public static <T extends PacketListener> void fillCrashReport(CrashReport report, T listener, @Nullable Packet<T> packet) {
        if (packet != null) {
            CrashReportSection crashReportSection = report.addElement("Incoming Packet");
            crashReportSection.add("Type", () -> packet.getPacketType().toString());
            crashReportSection.add("Is Terminal", () -> Boolean.toString(packet.transitionsNetworkState()));
            crashReportSection.add("Is Skippable", () -> Boolean.toString(packet.isWritingErrorSkippable()));
        }

        listener.fillCrashReport(report);
    }
}

