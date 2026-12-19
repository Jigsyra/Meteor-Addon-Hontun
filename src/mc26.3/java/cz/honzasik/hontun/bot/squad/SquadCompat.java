package cz.honzasik.hontun.bot.squad;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundPunchPacket;

public final class SquadCompat {
    static final Packet<?> SWING = ServerboundPunchPacket.INSTANCE;

    private SquadCompat() {
    }

    public static boolean key(int key) {
        return InputConstants.isKeyDown(key);
    }

    /** Bit 0 left, bit 1 right, polled from the window; -1 when this version cannot poll. */
    static int buttons() {
        return -1;
    }
}
