//package feuille.scripting;
//
//import feuille.util.Loader;
//import org.graalvm.polyglot.Context;
//import org.graalvm.polyglot.Value;
//import org.graalvm.polyglot.proxy.ProxyExecutable;
//
//import java.io.IOException;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.util.stream.Stream;
//
//public class PolyglotEngine implements AutoCloseable {
//
//    private final ScriptingLanguage language;
//
//    private final PolyglotRegistry registry = new PolyglotRegistry();
//    private final Context context;
//
//    public PolyglotEngine(ScriptingLanguage language) {
//        this.language = language;
//        if(language == ScriptingLanguage.Javascript){
//            context = Context.newBuilder("js").build();
//        }else if(language == ScriptingLanguage.Python){
//            context = Context.newBuilder("python").build();
//        }else{
//            context = null;
//        }
//
//        if(context != null){
//            injectRegister();
//        }
//    }
//
//    /**
//     * Injecte register() dans le contexte JavaScript.
//     */
//    private void injectRegister() {
//
//        ProxyExecutable registerFunction = args -> {
//            if(args.length != 2) {
//                Loader.dialogInfo(
//                        """
//                                Expected:
//
//                                register(name, function)
//                                """
//                );
//            }
//
//            String name = args[0].asString();
//            Value function = args[1];
//            registry.register(name, function);
//
//            return null;
//        };
//
//        if(language == ScriptingLanguage.Javascript){
//            context.getBindings("js")
//                    .putMember("register", registerFunction);
//        }else{
//            context.getBindings("python")
//                    .putMember("register", registerFunction);
//        }
//    }
//
//    /**
//     * Charge et exécute un fichier JavaScript.
//     */
//    public void load(Path path) throws IOException {
//        if (!Files.exists(path)) {
//            Loader.consoleErr("Script not found: " + path);
//            return;
//        }
//
//        Loader.consoleInfo("[Scripts] Loading " + path.getFileName());
//
//
//        if(language == ScriptingLanguage.Javascript){
//            context.eval("js", Files.readString(path));
//        }else{
//            context.eval("python", Files.readString(path));
//        }
//    }
//
//    /**
//     * Charge tous les fichiers .js d'un dossier.
//     */
//    public void loadAll(Path directory) {
//        if (!Files.isDirectory(directory)) {
//            Loader.consoleErr("Invalid scripts directory: " + directory);
//            return;
//        }
//
//        if(language == ScriptingLanguage.Javascript){
//            try (Stream<Path> paths = Files.list(directory)) {
//                paths.filter(path -> path.toString().endsWith(".js")).sorted().forEach(path -> {
//                    try {
//                        load(path);
//                    }catch(IOException exception) {
//                        Loader.consoleErr(exception.getMessage());
//                    }
//                });
//            }catch(IOException exception){
//                Loader.consoleErr(exception.getMessage());
//            }
//        }else{
//            try (Stream<Path> paths = Files.list(directory)) {
//                paths.filter(path -> path.toString().endsWith(".py")).sorted().forEach(path -> {
//                    try {
//                        load(path);
//                    }catch(IOException exception) {
//                        Loader.consoleErr(exception.getMessage());
//                    }
//                });
//            }catch(IOException exception){
//                Loader.consoleErr(exception.getMessage());
//            }
//        }
//    }
//
//    /**
//     * Exécute une fonction enregistrée.
//     */
//    public Value call(String name, Object... arguments) {
//        Value function = registry.get(name);
//
//        try{
//            assert function != null;
//            return function.execute(arguments);
//        }catch(org.graalvm.polyglot.PolyglotException exception){
//            Loader.dialogErr(
//                    "[Scripts] Error in function: "
//                            + name
//                            + "\n"
//                            + exception.getMessage()
//            );
//            throw exception;
//        }
//    }
//
//    public boolean hasFunction(String name) {
//        return registry.contains(name);
//    }
//
//    public PolyglotRegistry getRegistry() {
//        return registry;
//    }
//
//    public Context getContext() { return context; }
//
//    @Override
//    public void close() {
//        registry.clear();
//        context.close();
//    }
//
//}
