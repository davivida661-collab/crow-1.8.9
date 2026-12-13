package crow.client.module.modules.client;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import crow.client.main.Crow;
import crow.client.module.Module;
import crow.client.module.setting.impl.DescriptionSetting;
import crow.client.module.setting.impl.TickSetting;

/**
 * Panic / SafeMode: ao ativar, desliga de uma vez os modulos blatant e
 * arriscados que estiverem ligados, deixando so o basico legit/HUD.
 * Nao religa nada ao desativar (de proposito: voltar e manual/config).
 */
public class SafeMode extends Module {

    private final TickSetting disableBlatant;
    private final TickSetting disableEsp;
    private final TickSetting disableAutomation;
    private final TickSetting keepHud;

    private static final Set<String> BLATANT = new HashSet<>(Arrays.asList(
            "KillAura", "Fly", "Scaffold", "Timer", "Blink", "BlinkInfinite",
            "Velocity", "Reach", "HitBoxes", "Backtrack", "LagRange", "LagKB",
            "BowAimbot", "Freecam", "NoFall", "NoSlow", "ChestStealer",
            "LegitSpeed", "SlyPort", "VClip", "Boost", "FallSpeed", "KeepSprint",
            "KnockbackDelay", "InvMove", "AutoHeadHitter"));

    private static final Set<String> ESP = new HashSet<>(Arrays.asList(
            "PlayerESP", "ChestESP", "PenisESP", "Tracers", "Chams", "Radar", "Nametags", "Projectiles", "Bed Defense"));

    private static final Set<String> AUTOMATION = new HashSet<>(Arrays.asList(
            "Auto Clicker", "Right Clicker", "AimAssist", "AutoRod", "BlockHit",
            "FastPlace", "Bridger", "InvManager", "AutoArmor", "Auto Tool",
            "AutoBlock", "AutoWeapon", "ClickAssist", "WTap", "AutoSoup", "AutoGHead"));

    private static final Set<String> HUD_MODULES = new HashSet<>(Arrays.asList(
            "HUD", "ArrayList", "Target HUD", "Statistics", "Scoreboard",
            "Indicators", "Notifications", "CustomHotbar"));

    public SafeMode() {
        super("SafeMode", ModuleCategory.client);
        withKeycode(207); // LWJGL Keyboard.KEY_END: panic bind padrao
        withDescription("Panic: desliga modulos blatant/arriscados e mantem o basico legit/HUD.");
        this.registerSetting(new DescriptionSetting("Ao ligar, desliga o arriscado."));
        this.registerSetting(new DescriptionSetting("Desligar nao religa nada."));
        this.registerSetting(disableBlatant = new TickSetting("Disable blatant", true));
        this.registerSetting(disableEsp = new TickSetting("Disable ESP", true));
        this.registerSetting(disableAutomation = new TickSetting("Disable automation", false));
        this.registerSetting(keepHud = new TickSetting("Keep HUD", true));
    }

    @Override
    public void onEnable() {
        if (Crow.moduleManager == null) {
            return;
        }
        java.util.List<Module> modules = Crow.moduleManager.getModules();
        if (modules == null) {
            disable();
            return;
        }
        for (Module module : modules) {
            if (module == null || module == this || !module.isEnabled()) {
                continue;
            }
            String name = module.getName();
            boolean risky = (disableBlatant.isToggled() && BLATANT.contains(name))
                    || (disableEsp.isToggled() && ESP.contains(name))
                    || (disableAutomation.isToggled() && AUTOMATION.contains(name))
                    || (!keepHud.isToggled() && HUD_MODULES.contains(name));
            if (risky) {
                module.disable();
            }
        }
        // One-shot: nao fica "ligado fantasma" depois de agir. Para
        // usar de novo, aperte a bind (End) outra vez.
        disable();
    }
}
