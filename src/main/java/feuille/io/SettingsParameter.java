package feuille.io;

public class SettingsParameter {

    private final SettingsType type;
    private String parameter;

    public SettingsParameter(SettingsType type, String parameter) {
        this.type = type;
        this.parameter = parameter;
    }

    public SettingsParameter(SettingsType type) {
        this(type, null);
    }

    public SettingsType getType() {
        return type;
    }

    public String getParameter() {
        return parameter;
    }

    public void setParameter(String parameter) {
        this.parameter = parameter;
    }
}
