//package feuille.scripting;
//
//import org.graalvm.polyglot.Context;
//import org.graalvm.polyglot.Value;
//
//public class Calculation {
//
//    private Calculation(){
//
//    }
//
//    public static String calculate(String expression){
//        Value result = null;
//        try (Context context = Context.create()) {
//            result = context.eval("js", expression);
//        }
//        return result.asString();
//    }
//}
