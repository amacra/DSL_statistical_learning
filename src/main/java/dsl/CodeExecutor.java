package dsl;

import org.renjin.script.RenjinScriptEngineFactory;

import javax.script.ScriptEngine;
import javax.script.ScriptException;

public class CodeExecutor {
    public static void execute(String RCode) {
        RenjinScriptEngineFactory factory = new RenjinScriptEngineFactory();
        ScriptEngine engine = factory.getScriptEngine();

        try {
            engine.eval(RCode);
        } catch (ScriptException e) {
            throw new RuntimeException(e);
        }
    }
}
