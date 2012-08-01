package net.minecraft.network;

import java.io.IOException;

class PacketWriterThread extends Thread {
    PacketWriterThread(OutboundConnection var1, String var2) {
        super(var2);
        this.field_2341 = var1;
    }

    @Override
    public void run() {
        OutboundConnection.WRITE_THREAD_COUNT.getAndIncrement();

        try {
            while (OutboundConnection.isOpen(this.field_2341)) {
                boolean var1 = false;

                while (OutboundConnection.writePacket(this.field_2341)) {
                    var1 = true;
                }

                try {
                    if (var1 && OutboundConnection.getOutputStream(this.field_2341) != null) {
                        OutboundConnection.getOutputStream(this.field_2341).flush();
                    }
                } catch (IOException var8) {
                    if (!OutboundConnection.isIgnoringExceptions(this.field_2341)) {
                        OutboundConnection.handleException(this.field_2341, var8);
                    }

                    var8.printStackTrace();
                }

                try {
                    sleep(2L);
                } catch (InterruptedException var7) {
                }
            }
        } finally {
            OutboundConnection.WRITE_THREAD_COUNT.getAndDecrement();
        }
    }
}

