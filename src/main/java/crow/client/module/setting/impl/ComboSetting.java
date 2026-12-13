package crow.client.module.setting.impl;

import com.google.gson.JsonObject;

import crow.client.clickgui.kv.KvComponent;
import crow.client.clickgui.kv.components.KvComboComponent;
import crow.client.clickgui.crow.Component;
import crow.client.clickgui.crow.components.ComboComponent;
import crow.client.clickgui.crow.components.ModuleComponent;
import crow.client.clickgui.crow.components.SettingComponent;
import crow.client.module.setting.Setting;

public class ComboSetting<T extends Enum<?>> extends Setting {
    private T[] options;
    private T currentOption;
    private final T defaultOption;

    public ComboSetting(String settingName, T defaultOption) {
        super(settingName);

        this.currentOption = defaultOption;
        this.defaultOption = defaultOption;

        this.options = loadOptions(defaultOption);
    }

    @Override
    public void resetToDefaults() {
        this.currentOption = defaultOption;
    }

    @Override
    public JsonObject getConfigAsJson() {
        JsonObject data = new JsonObject();
        data.addProperty("type", getSettingType());
        data.addProperty("value", getMode().toString());
        return data;
    }

    @Override
    public String getSettingType() {
        return "mode";
    }

    @Override
    public void applyConfigFromJson(JsonObject data) {
        if (data == null || !data.has("type") || !data.get("type").isJsonPrimitive()
                || !data.get("type").getAsString().equals(getSettingType()))
            return;

        if (!data.has("value") || !data.get("value").isJsonPrimitive()) return;
        String bruh = data.get("value").getAsString();
        ensureValidState();
        if (options == null) return;
        for (T opt : options)
            if (opt.toString().equals(bruh))
                setMode(opt);
    }

    @Override
    public Component createComponent(ModuleComponent moduleComponent) {
        return null;
    }

    public T getMode() {
        ensureValidState();
        return this.currentOption;
    }

    public T[] getOptions() {
        ensureValidState();
        return options;
    }

    public void setMode(T value) {
        ensureOptionsInitialized(value == null ? defaultOption : value);
        this.currentOption = value;
    }

    public void nextMode() {
        ensureValidState();
        if (options == null || options.length == 0 || currentOption == null) {
            return;
        }
        currentOption = options[(currentOption.ordinal() + 1) % (options.length)];
    }

    public void prevMode() {
        ensureValidState();
        if (options == null || options.length == 0 || currentOption == null) {
            return;
        }
        currentOption = options[currentOption.ordinal() == 0 ? options.length - 1 : currentOption.ordinal() - 1];
    }

    public T getPrevMode() {
        ensureValidState();
        if (options == null || options.length == 0 || currentOption == null) {
            return defaultOption;
        }
        return options[currentOption.ordinal() == 0 ? options.length - 1 : currentOption.ordinal() - 1];
    }

    private void ensureValidState() {
        ensureOptionsInitialized(defaultOption);
        if ((currentOption == null) && options != null && options.length > 0) {
            currentOption = defaultOption != null ? defaultOption : options[0];
        }
    }

    @SuppressWarnings("unchecked")
    private void ensureOptionsInitialized(T fallback) {
        if (options != null && options.length > 0) {
            return;
        }
        T seed = fallback != null ? fallback : currentOption;
        if (seed == null) {
            return;
        }
        T[] loaded = loadOptions(seed);
        if (loaded != null && loaded.length > 0) {
            this.options = loaded;
        }
    }

    /**
     * Options for an enum, including non-public nested enums (e.g.
     * Keystrokes.KeystrokeColor, AutoGG.GGMessage) whose values() method
     * is not reflectively accessible from here. getEnumConstants() works
     * regardless of the enum's visibility; the values() fallback uses
     * setAccessible for the same reason. Never prints a stacktrace.
     */
    @SuppressWarnings("unchecked")
    private static <E extends Enum<?>> E[] loadOptions(E seed) {
        if (seed == null) {
            return null;
        }
        try {
            E[] constants = (E[]) seed.getDeclaringClass().getEnumConstants();
            if (constants != null && constants.length > 0) {
                return constants;
            }
        } catch (Exception ignored) {
        }
        try {
            java.lang.reflect.Method values = seed.getDeclaringClass().getDeclaredMethod("values");
            values.setAccessible(true);
            return (E[]) values.invoke(null);
        } catch (Exception ignored) {
            return null;
        }
    }

	@Override
	public Class<? extends KvComponent> getComponentType() {
		return KvComboComponent.class;
	}

    @Override
    public Class<? extends SettingComponent> getCrowComponentType() {
        return ComboComponent.class;
    }
}
