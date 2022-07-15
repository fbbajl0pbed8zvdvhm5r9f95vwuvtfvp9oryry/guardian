package net.minecraft;

import com.google.common.collect.Maps;
import com.mojang.logging.LogUtils;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.GlobalMemory;
import oshi.hardware.GraphicsCard;
import oshi.hardware.HardwareAbstractionLayer;
import oshi.hardware.PhysicalMemory;
import oshi.hardware.VirtualMemory;

public class SystemReport {
    public static final long BYTES_PER_MEBIBYTE = 1048576L;
    private static final long ONE_GIGA = 1000000000L;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String OPERATING_SYSTEM;
    private static final String JAVA_VERSION;
    private static final String JAVA_VM_VERSION;
    private final Map<String, String> entries = Maps.newLinkedHashMap();

    public SystemReport() {
        this.setDetail("Minecraft Version", SharedConstants.getCurrentVersion().getName());
        this.setDetail("Minecraft Version ID", SharedConstants.getCurrentVersion().getId());
        this.setDetail("Operating System", OPERATING_SYSTEM);
        this.setDetail("Java Version", JAVA_VERSION);
        this.setDetail("Java VM Version", JAVA_VM_VERSION);
        this.setDetail("Memory", () -> {
            Runtime runtime = Runtime.getRuntime();
            long l = runtime.maxMemory();
            long m = runtime.totalMemory();
            long n = runtime.freeMemory();
            long o = l / 1048576L;
            long p = m / 1048576L;
            long q = n / 1048576L;
            return "" + n + " bytes (" + q + " MiB) / " + m + " bytes (" + p + " MiB) up to " + l + " bytes (" + o + " MiB)";
        });
        this.setDetail("CPUs", () -> {
            return String.valueOf(Runtime.getRuntime().availableProcessors());
        });
        this.ignoreErrors("hardware", () -> {
            this.putHardware(new SystemInfo());
        });
        this.setDetail("JVM Flags", () -> {
            List<String> list = (List)Util.getVmArguments().collect(Collectors.toList());
            return String.format(Locale.ROOT, "%d total; %s", list.size(), String.join(" ", list));
        });
    }

    public void setDetail(String string, String string2) {
        this.entries.put(string, string2);
    }

    public void setDetail(String string, Supplier<String> supplier) {
        try {
            this.setDetail(string, (String)supplier.get());
        } catch (Exception var4) {
            LOGGER.warn((String)"Failed to get system info for {}", (Object)string, (Object)var4);
            this.setDetail(string, "ERR");
        }

    }

    private void putHardware(SystemInfo systemInfo) {
        HardwareAbstractionLayer hardwareAbstractionLayer = systemInfo.getHardware();
        this.ignoreErrors("processor", () -> {
            this.putProcessor(hardwareAbstractionLayer.getProcessor());
        });
        this.ignoreErrors("graphics", () -> {
            this.putGraphics(hardwareAbstractionLayer.getGraphicsCards());
        });
        this.ignoreErrors("memory", () -> {
            this.putMemory(hardwareAbstractionLayer.getMemory());
        });
    }

    private void ignoreErrors(String string, Runnable runnable) {
        try {
            runnable.run();
        } catch (Throwable var4) {
            LOGGER.warn((String)"Failed retrieving info for group {}", (Object)string, (Object)var4);
        }

    }

    private void putPhysicalMemory(List<PhysicalMemory> list) {
        int i = 0;
        Iterator var3 = list.iterator();

        while(var3.hasNext()) {
            PhysicalMemory physicalMemory = (PhysicalMemory)var3.next();
            String string = String.format(Locale.ROOT, "Memory slot #%d ", i++);
            this.setDetail(string + "capacity (MB)", () -> {
                return String.format(Locale.ROOT, "%.2f", (float)physicalMemory.getCapacity() / 1048576.0F);
            });
            this.setDetail(string + "clockSpeed (GHz)", () -> {
                return String.format(Locale.ROOT, "%.2f", (float)physicalMemory.getClockSpeed() / 1.0E9F);
            });
            String var10001 = string + "type";
            Objects.requireNonNull(physicalMemory);
            this.setDetail(var10001, physicalMemory::getMemoryType);
        }

    }

    private void putVirtualMemory(VirtualMemory virtualMemory) {
        this.setDetail("Virtual memory max (MB)", () -> {
            return String.format(Locale.ROOT, "%.2f", (float)virtualMemory.getVirtualMax() / 1048576.0F);
        });
        this.setDetail("Virtual memory used (MB)", () -> {
            return String.format(Locale.ROOT, "%.2f", (float)virtualMemory.getVirtualInUse() / 1048576.0F);
        });
        this.setDetail("Swap memory total (MB)", () -> {
            return String.format(Locale.ROOT, "%.2f", (float)virtualMemory.getSwapTotal() / 1048576.0F);
        });
        this.setDetail("Swap memory used (MB)", () -> {
            return String.format(Locale.ROOT, "%.2f", (float)virtualMemory.getSwapUsed() / 1048576.0F);
        });
    }

    private void putMemory(GlobalMemory globalMemory) {
        this.ignoreErrors("physical memory", () -> {
            this.putPhysicalMemory(globalMemory.getPhysicalMemory());
        });
        this.ignoreErrors("virtual memory", () -> {
            this.putVirtualMemory(globalMemory.getVirtualMemory());
        });
    }

    private void putGraphics(List<GraphicsCard> list) {
        int i = 0;
        Iterator var3 = list.iterator();

        while(var3.hasNext()) {
            GraphicsCard graphicsCard = (GraphicsCard)var3.next();
            String string = String.format(Locale.ROOT, "Graphics card #%d ", i++);
            String var10001 = string + "name";
            Objects.requireNonNull(graphicsCard);
            this.setDetail(var10001, graphicsCard::getName);
            var10001 = string + "vendor";
            Objects.requireNonNull(graphicsCard);
            this.setDetail(var10001, graphicsCard::getVendor);
            this.setDetail(string + "VRAM (MB)", () -> {
                return String.format(Locale.ROOT, "%.2f", (float)graphicsCard.getVRam() / 1048576.0F);
            });
            var10001 = string + "deviceId";
            Objects.requireNonNull(graphicsCard);
            this.setDetail(var10001, graphicsCard::getDeviceId);
            var10001 = string + "versionInfo";
            Objects.requireNonNull(graphicsCard);
            this.setDetail(var10001, graphicsCard::getVersionInfo);
        }

    }

    private void putProcessor(CentralProcessor centralProcessor) {
        CentralProcessor.ProcessorIdentifier processorIdentifier = centralProcessor.getProcessorIdentifier();
        Objects.requireNonNull(processorIdentifier);
        this.setDetail("Processor Vendor", processorIdentifier::getVendor);
        Objects.requireNonNull(processorIdentifier);
        this.setDetail("Processor Name", processorIdentifier::getName);
        Objects.requireNonNull(processorIdentifier);
        this.setDetail("Identifier", processorIdentifier::getIdentifier);
        Objects.requireNonNull(processorIdentifier);
        this.setDetail("Microarchitecture", processorIdentifier::getMicroarchitecture);
        this.setDetail("Frequency (GHz)", () -> {
            return String.format(Locale.ROOT, "%.2f", (float)processorIdentifier.getVendorFreq() / 1.0E9F);
        });
        this.setDetail("Number of physical packages", () -> {
            return String.valueOf(centralProcessor.getPhysicalPackageCount());
        });
        this.setDetail("Number of physical CPUs", () -> {
            return String.valueOf(centralProcessor.getPhysicalProcessorCount());
        });
        this.setDetail("Number of logical CPUs", () -> {
            return String.valueOf(centralProcessor.getLogicalProcessorCount());
        });
    }

    public void appendToCrashReportString(StringBuilder stringBuilder) {
        stringBuilder.append("-- ").append("System Details").append(" --\n");
        stringBuilder.append("Details:");
        this.entries.forEach((string, string2) -> {
            stringBuilder.append("\n\t");
            stringBuilder.append(string);
            stringBuilder.append(": ");
            stringBuilder.append(string2);
        });
    }

    public String toLineSeparatedString() {
        return (String)this.entries.entrySet().stream().map((entry) -> {
            String var10000 = (String)entry.getKey();
            return var10000 + ": " + (String)entry.getValue();
        }).collect(Collectors.joining(System.lineSeparator()));
    }

    static {
        String var10000 = System.getProperty("os.name");
        OPERATING_SYSTEM = var10000 + " (" + System.getProperty("os.arch") + ") version " + System.getProperty("os.version");
        var10000 = System.getProperty("java.version");
        JAVA_VERSION = var10000 + ", " + System.getProperty("java.vendor");
        var10000 = System.getProperty("java.vm.name");
        JAVA_VM_VERSION = var10000 + " (" + System.getProperty("java.vm.info") + "), " + System.getProperty("java.vm.vendor");
    }
}

