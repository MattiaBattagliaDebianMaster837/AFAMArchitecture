import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.List;

import org.teavm.backend.javascript.JSModuleType;
import org.teavm.diagnostics.Problem;
import org.teavm.diagnostics.ProblemSeverity;
import org.teavm.tooling.ConsoleTeaVMToolLog;
import org.teavm.tooling.TeaVMTargetType;
import org.teavm.tooling.TeaVMTool;
import org.teavm.vm.TeaVMOptimizationLevel;

/** Compiles the web version of the game (it.pixelquest.web.WebMain and the game core) to one JavaScript file. */
public final class WebBuild {
    public static void main(String[] args) throws Exception {
        File classes = new File(args[0]), out = new File(args[1]);
        List<URL> urls = new ArrayList<>();
        urls.add(classes.toURI().toURL());
        for (int i = 2; i < args.length; i++) urls.add(new File(args[i]).toURI().toURL());
        ClassLoader cl = new URLClassLoader(urls.toArray(new URL[0]), WebBuild.class.getClassLoader());
        TeaVMTool tool = new TeaVMTool();
        tool.setClassLoader(cl);
        tool.setTargetType(TeaVMTargetType.JAVASCRIPT);
        tool.setJsModuleType(JSModuleType.NONE);
        tool.setMainClass("it.pixelquest.web.WebMain");
        tool.setEntryPointName("main");
        tool.setTargetDirectory(out);
        tool.setTargetFileName("uniparty.js");
        tool.setObfuscated(true);
        tool.setOptimizationLevel(TeaVMOptimizationLevel.ADVANCED);
        tool.setSourceMapsFileGenerated(false);
        tool.setDebugInformationGenerated(false);
        tool.setIncremental(false);
        tool.setLog(new ConsoleTeaVMToolLog(false));
        tool.generate();
        int severe = 0;
        for (Problem p : tool.getProblemProvider().getProblems()) {
            boolean err = p.getSeverity() == ProblemSeverity.ERROR;
            if (err) severe++;
            System.out.println((err ? "ERROR " : "warning ") + p.getText() + " " + java.util.Arrays.toString(p.getParams()) + " at " + p.getLocation());
        }
        if (severe > 0) {
            System.out.println(severe + " error(s)");
            System.exit(1);
        }
        System.out.println("OK -> " + new File(out, "uniparty.js") + " (" + new File(out, "uniparty.js").length() / 1024 + " KB)");
    }
}
