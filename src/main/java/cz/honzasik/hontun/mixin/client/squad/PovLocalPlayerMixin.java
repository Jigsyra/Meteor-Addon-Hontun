package cz.honzasik.hontun.mixin.client.squad;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import cz.honzasik.hontun.bot.squad.Squad;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Vanilla skips the local player while the camera is another entity; in bot POV the main account must stay visible. */
@Mixin(LevelRenderer.class)
public abstract class PovLocalPlayerMixin {
    @ModifyExpressionValue(
            method = "extractVisibleEntities",
            at = @At(value = "INSTANCEOF", args = "class=net/minecraft/client/player/LocalPlayer"),
            require = 0
    )
    private boolean hontun$showMainInPov(boolean isLocalPlayer) {
        return isLocalPlayer && Squad.povBot() < 0;
    }
}
