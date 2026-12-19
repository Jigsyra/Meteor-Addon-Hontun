package cz.honzasik.hontun.bot.squad;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundSwingPacket;
import net.minecraft.world.InteractionHand;

public final class SquadCompat {
    static final Packet<?> SWING = new ServerboundSwingPacket(InteractionHand.MAIN_HAND);

    private SquadCompat() {
    }

    public static boolean key(int key) {
        return InputConstants.isKeyDown(Minecraft.getInstance().getWindow(), key);
    }

    /** Bit 0 left, bit 1 right, polled from the window; -1 when this version cannot poll. */
    static int buttons() {
        long h = Minecraft.getInstance().getWindow().handle();
        return (GLFW.glfwGetMouseButton(h, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS ? 1 : 0)
            | (GLFW.glfwGetMouseButton(h, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS ? 2 : 0);
    }
}
