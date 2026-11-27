package feuille.scripting;

public enum ScriptingLanguage {
    None("None", ""),
    Groovy("Groovy", "groovy"),
    Javascript("JavaScript", "js"),
    Kotlin("Kotlin", "kt"),
    Lua("Lua", "lua"),
    Python("Python", "py"),
    Ruby("Ruby", "rb");

    final String name;
    final String extension;

    ScriptingLanguage(String name, String extension){
        this.name = name;
        this.extension = extension;
    }

    public String getName() {
        return name;
    }

    public String getExtension() {
        return extension;
    }

    @Override
    public String toString() {
        return getName();
    }

    /**
     * Search for a scripting language
     * @param search a name, an extension or the whole filename with extension
     * @return a corresponding scripting language or 'None'
     */
    public static ScriptingLanguage of(String search){
        ScriptingLanguage language = ScriptingLanguage.None;
        for(ScriptingLanguage lng : values()){
            if(lng.getName().equalsIgnoreCase(search)){
                language = lng;
                break;
            }else if(search.endsWith("." + lng.getExtension())){
                language = lng;
                break;
            }else if(lng.getExtension().equalsIgnoreCase(search)){
                language = lng;
                break;
            }
        }
        return language;
    }
}
