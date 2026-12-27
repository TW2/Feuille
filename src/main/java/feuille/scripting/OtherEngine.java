//package feuille.scripting;
//
//import feuille.util.Loader;
//import groovy.util.GroovyScriptEngine;
//import groovy.util.ResourceException;
//import groovy.util.ScriptException;
//import org.jruby.embed.ScriptingContainer;
//import party.iroiro.luajava.Lua;
//import party.iroiro.luajava.lua55.Lua55;
//
//import java.io.IOException;
//import java.nio.file.Files;
//import java.nio.file.Path;
//
//public class OtherEngine {
//
//    private OtherEngine(){
//
//    }
//
//    public static void execute(String path) {
//        try{
//            ScriptingLanguage language = ScriptingLanguage.of(path);
//            final Path p = Path.of(path);
//            switch(language){
//                case Groovy -> {
//                    groovy.lang.Binding binding = new groovy.lang.Binding();
//                    GroovyScriptEngine engine = new GroovyScriptEngine(path);
//                    engine.run(p.getFileName().toString(), binding);
//                }
//                case Kotlin -> {
//
//                }
//                case Lua -> {
//                    try(Lua lua = new Lua55()){
//                        lua.openLibraries();
//                        lua.run(path);
//                    }
//                }
//                case Ruby -> {
//                    String content = Files.readString(p);
//                    ScriptingContainer container = new ScriptingContainer();
//                    container.runScriptlet(content);
//                }
//            }
//        }catch(ScriptException | ResourceException | IOException exc){
//            Loader.consoleErr(exc.getMessage());
//        }
//    }
//
//}
