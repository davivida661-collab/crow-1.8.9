package crow.client.mixin.mixins;

import crow.client.main.Crow;
import crow.client.module.Module;
import crow.client.module.modules.other.NameHider;
import crow.client.module.modules.render.AntiShuffle;
import net.minecraft.client.gui.GuiUtilRenderComponents;
import net.minecraft.util.IChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(priority = 995, value = GuiUtilRenderComponents.class)
public class MixinGuiUtilRenderComponents {

    @Redirect(method = "func_178908_a", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/IChatComponent;getUnformattedTextForChat()Ljava/lang/String;", ordinal = 0))
    private static String mixin(IChatComponent instance) {
        if (Crow.moduleManager == null) {
            return instance.getUnformattedTextForChat();
        }
        String text = instance.getUnformattedTextForChat();
        Module nameHider = Crow.moduleManager.getModuleByClazz(NameHider.class);
        if (nameHider != null && nameHider.isEnabled()) {
            text = NameHider.format(text);
        }
        Module antiShuffle = Crow.moduleManager.getModuleByClazz(AntiShuffle.class);
        if (antiShuffle != null && antiShuffle.isEnabled() && text != null) {
            text = AntiShuffle.getUnformattedTextForChat(text);
        }
        return text;
    }

}
