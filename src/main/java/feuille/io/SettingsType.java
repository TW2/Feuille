package feuille.io;

public enum SettingsType {
    WaveDB("WaveDB", "WAVE_DB", "Wave database path"),
    EffectsDB("EffectsDB", "EFFECTS_DB", "Effects database path"),
    UserScriptsDB("UserScriptsDB", "USER_SCRIPTS_DB", "User scripts database path"),
    UserSettings("UserSettings", "USER_SET_PATH", "User path for settings file"),
    Language("Language", "LANGUAGE", "Language"),
    Theme("Theme", "THEME", "Theme name"),
    MakeIt("MakeIt", "MAKE_IT", "MakeIt (automation) path"),
    CodeMethods("CodeMethods", "CODE_METHODS", "CodeMethods path");

    final String name;
    final String slot;
    final String comment;

    SettingsType(String name, String slot, String comment){
        this.name = name;
        this.slot = slot;
        this.comment = comment;
    }

    public String getName() {
        return name;
    }

    public String getSlot() {
        return slot;
    }

    public String getComment() {
        return comment;
    }

    public static SettingsType of(String search){
        SettingsType type = null;
        for(SettingsType t : values()){
            if(t.getName().equalsIgnoreCase(search)
                    | t.getSlot().equalsIgnoreCase(search)
                    | t.getComment().equalsIgnoreCase(search)){
                type = t;
                break;
            }
        }
        return type;
    }
}
