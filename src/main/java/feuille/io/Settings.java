package feuille.io;

import com.formdev.flatlaf.FlatLaf;
import feuille.FeuilleFrame;
import feuille.util.Loader;
import feuille.theme.Theme;
import feuille.theme.ThemeCollection;

import javax.swing.*;
import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class Settings {

    private final Map<SettingsType, SettingsParameter> parameters;

    private Settings() {
        parameters = new HashMap<>();
    }

    public Map<SettingsType, SettingsParameter> getParameters() {
        return parameters;
    }

    public void putParameter(SettingsType type, String parameter){
        SettingsParameter p = new SettingsParameter(type, parameter);
        try{
            parameters.remove(type);
        }catch(Exception e){
            Loader.consoleErr(e.getMessage());
        }
        parameters.put(type, p);
    }

    public String getParameter(SettingsType type){
        try{
            return parameters.get(type).getParameter();
        }catch(Exception _){
            return null;
        }
    }

    public static void saveSettings(Settings settings) {
        File app = new File(new File("").getAbsolutePath());
        File rawSettings = new File(app, ".settings");
        try(PrintWriter out = new PrintWriter(rawSettings)) {
            for(Map.Entry<SettingsType, SettingsParameter> entry :
                    settings.getParameters().entrySet()){
                saveParam(
                        out,
                        entry.getKey().getComment(),
                        entry.getKey().getSlot(),
                        entry.getValue().getParameter()
                );
            }
        }catch(FileNotFoundException e){
            Loader.consoleErr(e.getMessage());
        }
    }

    public static Settings loadSettings(FeuilleFrame parent) {
        Settings settings = new Settings();
        File app = new File(new File("").getAbsolutePath());
        File rawSettings = new File(app, ".settings");
        try(BufferedReader in = new BufferedReader(new FileReader(rawSettings))){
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

    private void applyTheme(FeuilleFrame parent, String saved){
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
    }
}
