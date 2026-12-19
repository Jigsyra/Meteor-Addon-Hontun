package cz.honzasik.hontun.gui.theme.style.vanilla;

import cz.honzasik.hontun.gui.api.text.RichText;
import cz.honzasik.hontun.gui.theme.style.FooterKind;
import cz.honzasik.hontun.gui.theme.widgets.WHontunLabel;
import meteordevelopment.meteorclient.gui.renderer.GuiRenderer;
import meteordevelopment.meteorclient.systems.modules.Modules;

public class WVanillaStatus extends WHontunLabel {
    private final FooterKind kind;

    public WVanillaStatus(FooterKind kind) {
        super(RichText.of(text(kind, true)));
        this.kind = kind;
    }

    private static String text(FooterKind kind, boolean find) {
        String search = find ? "Ctrl+F search   Type to find   " : "";
        return switch (kind) {
            case MODULES -> Modules.get().getActive().size() + " of " + Modules.get().getAll().size() + " modules on   "
                    + search + "Left click toggle   Right click settings";
            default -> "Esc modules   Left click run   " + (find ? "Ctrl+F search" : "");
        };
    }

    @Override
    protected void onRender(GuiRenderer renderer, double mouseX, double mouseY, double delta) {
        set(text(kind, theme().hontunSearchScreen.get()));
        super.onRender(renderer, mouseX, mouseY, delta);
    }
}
