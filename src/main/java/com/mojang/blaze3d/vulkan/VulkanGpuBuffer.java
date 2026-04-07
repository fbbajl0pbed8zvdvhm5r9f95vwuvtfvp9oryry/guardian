package com.mojang.blaze3d.vulkan;

import com.mojang.blaze3d.buffers.GpuBuffer;
import java.nio.ByteBuffer;
import java.nio.LongBuffer;
import java.util.Objects;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.jspecify.annotations.Nullable;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.util.vma.Vma;
import org.lwjgl.util.vma.VmaAllocationCreateInfo;
import org.lwjgl.vulkan.VkBufferCreateInfo;

@Environment(EnvType.CLIENT)
public class VulkanGpuBuffer extends GpuBuffer implements Destroyable {
    private final VulkanDevice device;
    private boolean closed = false;
    private final long vkBuffer;
    private final long vmaAllocation;

    public VulkanGpuBuffer(
        final VulkanDevice device,
        final @Nullable Supplier<String> label,
        @GpuBuffer.Usage final int usage,
        final long size,
        final boolean forceHostVisibleAllocation
    ) {
        super(usage, size);
        this.device = device;

        try (MemoryStack stack = MemoryStack.stackPush()) {
            VkBufferCreateInfo bufferCreateInfo = VkBufferCreateInfo.calloc(stack).sType$Default();
            bufferCreateInfo.size(size);
            bufferCreateInfo.usage(VulkanConst.bufferUsageToVk(usage));
            bufferCreateInfo.sharingMode(0);
            bufferCreateInfo.pQueueFamilyIndices(null);
            VmaAllocationCreateInfo allocCreateInfo = VmaAllocationCreateInfo.calloc(stack);
            allocCreateInfo.usage(8);
            if (forceHostVisibleAllocation) {
                allocCreateInfo.requiredFlags(allocCreateInfo.requiredFlags() | 2);
            }

            if (VulkanUtils.hasAnyBit(usage, 3)) {
                allocCreateInfo.requiredFlags(allocCreateInfo.requiredFlags() | 2 | 4);
                if (VulkanUtils.hasAnyBit(usage, 1)) {
                    allocCreateInfo.preferredFlags(allocCreateInfo.preferredFlags() | 8);
                    allocCreateInfo.flags(allocCreateInfo.flags() | 2048);
                } else {
                    allocCreateInfo.flags(allocCreateInfo.flags() | 1024);
                }
            }

            if (VulkanUtils.hasAnyBit(usage, 5)) {
                allocCreateInfo.usage(9);
            }

            LongBuffer bufferPtr = stack.callocLong(1);
            PointerBuffer allocPtr = stack.callocPointer(1);
            int result = Vma.vmaCreateBuffer(device.vma(), bufferCreateInfo, allocCreateInfo, bufferPtr, allocPtr, null);
            VulkanUtils.crashIfFailure(result, "Failed to allocate VkBuffer");
            this.vkBuffer = bufferPtr.get(0);
            this.vmaAllocation = allocPtr.get(0);
            if (label != null) {
                device.instance().debug().setObjectName(device.vkDevice(), 9, this.vkBuffer, label);
            }
        }
    }

    @Override
    public void destroy() {
        Vma.vmaDestroyBuffer(this.device.vma(), this.vkBuffer, this.vmaAllocation);
    }

    @Override
    public boolean isClosed() {
        return this.closed;
    }

    @Override
    public void close() {
        if (!this.closed) {
            this.closed = true;
            this.device.createCommandEncoder().queueForDestroy(this);
        }
    }

    public long vkBuffer() {
        return this.vkBuffer;
    }

    public GpuBuffer.MappedView map(final long offset, final long length) {
        VulkanGpuBuffer.VkMappedView var8;
        try (MemoryStack stack = MemoryStack.stackPush()) {
            PointerBuffer pointer = stack.callocPointer(1);
            VulkanUtils.crashIfFailure(Vma.vmaMapMemory(this.device.vma(), this.vmaAllocation, pointer), "Failed to map buffer");
            ByteBuffer byteBuffer = MemoryUtil.memByteBuffer(pointer.get(0) + offset, (int)length);
            var8 = new VulkanGpuBuffer.VkMappedView(byteBuffer);
        }

        return var8;
    }

    @Environment(EnvType.CLIENT)
    private class VkMappedView implements GpuBuffer.MappedView {
        private final ByteBuffer data;
        private boolean closed;

        private VkMappedView(final ByteBuffer data) {
            Objects.requireNonNull(VulkanGpuBuffer.this);
            super();
            this.closed = false;
            this.data = data;
        }

        @Override
        public ByteBuffer data() {
            return this.data;
        }

        @Override
        public void close() {
            if (!this.closed) {
                this.closed = true;
                Vma.vmaUnmapMemory(VulkanGpuBuffer.this.device.vma(), VulkanGpuBuffer.this.vmaAllocation);
            }
        }
    }
}

