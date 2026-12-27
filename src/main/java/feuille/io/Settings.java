package feuille.io;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import feuille.FeuilleFrame;
import feuille.theme.ThemeType;
import feuille.util.ISO_3166;
import feuille.util.Loader;
import feuille.theme.Theme;
import feuille.theme.ThemeCollection;

import javax.swing.*;
import java.io.*;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class Settings {

    /*
    --------------------------------------------------------------------------------------------------------------------
    Utiliser dans la configuration :

    1/ Linux
    Fichier de configuration : '.settings' (utilisé ici)
    Le thème : THEME (dans '.settings')
    Le répertoire de configuration utilisateur : USER_SET_PATH > /settings
    La langue en ISO-3166-1 iso3
    Le répertoire de scripts destiné aux karaoke MAKE_IT > /settings/scripts

    2/ Windows
    Fichier de configuration : '.settings' (utilisé ici)
    Le thème : THEME (dans '.settings')
    Le répertoire de configuration utilisateur : USER_SET_PATH > "'chemin' + \settings"
    La langue en ISO-3166-1 iso3
    Le répertoire de scripts destiné aux karaoke MAKE_IT dans "'chemin' + \settings\scripts"
    --------------------------------------------------------------------------------------------------------------------
     */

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

    //==================================================================================================================

    private final Map<SettingsType, String> parameters;
    private final String os;
    private final File applicationStartPath;
    private final File hiddenSettingsFile;

    private Settings() {
        parameters = new HashMap<>();
        os = System.getProperty("os.name").toLowerCase().startsWith("win") ? "Windows" : (System.getProperty("os.name").startsWith("mac") ? "Mac OS" : "Linux");
        applicationStartPath = new File(new File("").getAbsolutePath());
        hiddenSettingsFile = new File(applicationStartPath,  ".settings");

        if(!hiddenSettingsFile.exists()){
            try{
                boolean done = hiddenSettingsFile.createNewFile();
                if(done){
                    firstRun();
                }
            }catch(Exception e){
                Loader.consoleErr(e.getMessage());
            }
        }
    }

    public Map<SettingsType, String> getParameters() {
        return parameters;
    }

    public void putParameter(SettingsType type, String parameter){
        try{
            parameters.remove(type);
        }catch(Exception e){
            Loader.consoleErr(e.getMessage());
        }
        parameters.put(type, parameter);
    }

    public String getParameter(SettingsType type){
        try{
            return parameters.get(type);
        }catch(Exception _){
            return null;
        }
    }

    public File getHiddenSettingsFile() {
        return hiddenSettingsFile;
    }

    public File getApplicationStartPath() {
        return applicationStartPath;
    }

    public String getOs() {
        return os;
    }

    //==================================================================================================================

    private void firstRun(){
        File file = new File(applicationStartPath, "settings").getAbsoluteFile();
        Loader.consoleInfo("Try to create directory: " + file.getAbsolutePath());
        boolean ok = file.mkdirs();
        if(ok) Loader.consoleInfo("Settings directory created");

        File databaseFolder = new File(file, "db").getAbsoluteFile();
        Loader.consoleInfo("Try to create directory: " + databaseFolder.getAbsolutePath());
        boolean ok1 = databaseFolder.mkdir();
        if(ok1) Loader.consoleInfo("Database folder created");

        File scriptsFolder = new File(file, "scripts").getAbsoluteFile();
        Loader.consoleInfo("Try to create directory: " + scriptsFolder.getAbsolutePath());
        boolean ok2 = scriptsFolder.mkdir();
        if(ok2) Loader.consoleInfo("Scripts folder created");

        File previewFolder = new File(file, "preview").getAbsoluteFile();
        Loader.consoleInfo("Try to create directory: " + previewFolder.getAbsolutePath());
        boolean ok3 = previewFolder.mkdir();
        if(ok3) Loader.consoleInfo("Preview folder created");

        if(getOs().equalsIgnoreCase("Windows")) {
            File windowsFolder = new File(file, "windows");
            Loader.consoleInfo("Try to create directory: " + windowsFolder.getAbsolutePath());
            boolean ok4 = windowsFolder.mkdir();
            if(ok4) Loader.consoleInfo("Windows folder created");
            if(!ok4) System.exit(-1);
        }

        // Define User settings path
        putParameter(SettingsType.UserSettings, (new File(applicationStartPath, "settings")).getAbsolutePath());

        // Define WaveDB path (db path)
        putParameter(SettingsType.WaveDB, (new File(databaseFolder, "wave.db")).getAbsolutePath());

        // Define EffectsDB path (db path)
        putParameter(SettingsType.EffectsDB, (new File(databaseFolder, "sfx.db")).getAbsolutePath());

        // Define UserScriptsDB path (db path)
        putParameter(SettingsType.UserScriptsDB, (new File(databaseFolder, "userScripts.db")).getAbsolutePath());

        // Define Scripts path (makeIt) 'scripts' folder
        putParameter(SettingsType.MakeIt, scriptsFolder.getAbsolutePath());

        // Define CodeMethodsDB path (db path)
        putParameter(SettingsType.CodeMethods, (new File(databaseFolder, "codeMethodSfx.db")).getAbsolutePath());

        // Define language (default: USA)
        putParameter(SettingsType.Language, ISO_3166.getISO_3166(Locale.getDefault().getISO3Country()).getAlpha3().toUpperCase());

        // Define theme (default: FlatLaf Light)
        Theme<? extends FlatLaf> theme = new Theme<>(new FlatLightLaf(), ThemeType.Light);
        putParameter(SettingsType.Theme, theme.getName());

        saveSettings(this);

        if(getOs().equalsIgnoreCase("Windows")) {
            Loader.dialogInfo("Don't forget to download FFmpeg (ffmpeg.exe and ffprobe.exe)\nand put them into [app directory]/settings/windows/ folder.\nFeuille will not load some functionalities without them!");
        }
    }

    public static void saveSettings(Settings settings) {
        try(PrintWriter out = new PrintWriter(settings.getHiddenSettingsFile())) {
            for(Map.Entry<SettingsType, String> entry :
                    settings.getParameters().entrySet()){
                saveParam(
                        out,
                        entry.getKey().getComment(),
                        entry.getKey().getSlot(),
                        entry.getValue()
                );
            }
        }catch(FileNotFoundException e){
            Loader.consoleErr(e.getMessage());
        }
    }

    public static Settings loadSettings(FeuilleFrame parent) {
        Settings settings = new Settings();
        try(BufferedReader in = new BufferedReader(new FileReader(settings.getHiddenSettingsFile()))) {
            String line;
            while((line = in.readLine()) != null) {
                if(line.startsWith("#")) continue;
                SettingsType type = SettingsType.of(line.split("=")[0]);
                settings.putParameter(type, line.split("=")[1]);
            }

            // Do it later
            if(settings.getParameter(SettingsType.Theme) != null) {
                settings.applyTheme(parent, settings.getParameter(SettingsType.Theme));
            }
        }catch(IOException e){
            Loader.consoleErr(e.getMessage());
        }
        return settings;
    }

    private static void saveParam(PrintWriter out, String comment, String startLine, String param){
        if(param == null) return;
        out.println("# " + comment);
        out.println(startLine.replace(" ", "_").toUpperCase() + "=" + param);
    }

    //==================================================================================================================

    private void applyTheme(FeuilleFrame parent, String saved){
        try{
            Theme<? extends FlatLaf> theme = null;
            for(Theme<? extends FlatLaf> th : new ThemeCollection()) {
                if(th.getName().equalsIgnoreCase(saved)) {
                    theme = th;
                }
            }
            if(theme == null) return;
            try{
                UIManager.setLookAndFeel(theme.getLaf());
                SwingUtilities.updateComponentTreeUI(parent);
            }catch(Exception ex){
                Loader.consoleErr(ex.getMessage());
            }
        }catch(Exception e){
            Loader.consoleErr(e.getMessage());
            try{
                UIManager.setLookAndFeel(new FlatLightLaf());
                SwingUtilities.updateComponentTreeUI(parent);
            }catch(Exception ex){
                Loader.consoleErr(ex.getMessage());
            }
        }
    }

    //==================================================================================================================
}
