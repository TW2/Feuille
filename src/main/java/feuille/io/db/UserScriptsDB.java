package feuille.io.db;

import feuille.io.Exchange;
import feuille.io.SettingsType;
import feuille.util.Loader;

import java.io.File;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserScriptsDB {

    private final Path dbPath;
    private final String tableName;

    public UserScriptsDB(Exchange exchange){
        if(exchange.getSettings().getParameter(SettingsType.UserScriptsDB) == null){
            File app = new File(new File("").getAbsolutePath());
            dbPath = Path.of(app + "/settings/db/userscripts.db");
        }else{
            dbPath = Path.of(exchange.getSettings().getParameter(SettingsType.UserScriptsDB));
        }
        tableName = "userscripts";
    }

    public boolean create() {
        try(Connection c = Database.connect(dbPath)){
            c.createStatement().executeUpdate(String.format(
                    "create table if not exists %s (name text, data blob)",
                    tableName
            ));
        } catch (SQLException e) {
            Loader.consoleErr(e.getMessage());
            return false;
        }
        return true;
    }

    public boolean add(String name, String data) {
        try(Connection c = Database.connect(dbPath)){

            String sql = String.format(
                    "insert into %s (name, data) values (?, ?)",
                    tableName
            );

            PreparedStatement preparedStatement = c.prepareStatement(sql);

            preparedStatement.setString(1, name);
            preparedStatement.setBytes(2, data.getBytes());

            preparedStatement.executeUpdate();

        } catch (SQLException e) {
            Loader.consoleErr(e.getMessage());
            return false;
        }
        return true;
    }

    public List<String[]> getObjects(){
        try(Connection c = Database.connect(dbPath)){

            ResultSet rs = c.createStatement().executeQuery(String.format(
                    "select * from %s",
                    tableName
            ));

            List<String[]> objects = new ArrayList<>();
            String[] result = new String[2];

            while(rs.next()) {
                result[0] = rs.getString("name");
                result[1] = new String(rs.getBytes("data"));
                objects.add(result);
            }

            return objects;
        } catch (SQLException e) {
            Loader.consoleErr(e.getMessage());
            return null;
        }
    }

    public boolean clear(){
        try(Connection c = Database.connect(dbPath)){
            c.createStatement().executeUpdate(String.format(
                    "drop table if exists %s",
                    tableName
            ));
        } catch (SQLException e) {
            Loader.consoleErr(e.getMessage());
            return false;
        }
        return true;
    }
}
