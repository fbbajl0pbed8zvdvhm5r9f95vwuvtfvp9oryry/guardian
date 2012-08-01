package net.minecraft.network;

class PacketReaderThread extends Thread {
    PacketReaderThread(OutboundConnection var1, String var2) {
        super(var2);
        this.field_2340 = var1;
    }

    @Override
    public void run() {
        OutboundConnection.READ_THREAD_COUNT.getAndIncrement();

        try {
            while (OutboundConnection.isOpen(this.field_2340) && !OutboundConnection.isDisconnecting(this.field_2340)) {
                while (OutboundConnection.readPacket(this.field_2340)) {
                }

                try {
                    sleep(2L);
                } catch (InterruptedException var5) {
                }
            }
        } finally {
            OutboundConnection.READ_THREAD_COUNT.getAndDecrement();
        }
    }
}

