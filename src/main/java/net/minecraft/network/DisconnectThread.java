package net.minecraft.network;

class DisconnectThread extends Thread {
    DisconnectThread(OutboundConnection var1) {
        this.field_2343 = var1;
    }

    @Override
    public void run() {
        try {
            Thread.sleep(2000L);
            if (OutboundConnection.isOpen(this.field_2343)) {
                OutboundConnection.getWriteThread(this.field_2343).interrupt();
                this.field_2343.disconnect("disconnect.closed");
            }
        } catch (Exception var2) {
            var2.printStackTrace();
        }
    }
}

