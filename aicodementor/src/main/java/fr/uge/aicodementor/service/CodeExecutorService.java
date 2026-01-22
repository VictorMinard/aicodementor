package fr.uge.aicodementor.service;

import fr.uge.aicodementor.DTO.ExecutionResultDTO;
import jakarta.enterprise.context.ApplicationScoped;
import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;

import javax.tools.*;
import java.io.*;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.*;
        import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

/**
 * Service to dynamically compile and execute Java code with associated JUnit tests.
 */
@ApplicationScoped
public class CodeExecutorService {
    private static final ThreadLocal<ByteArrayOutputStream> THREAD_CAPTURE = new ThreadLocal<>();
    private static final PrintStream ORIGINAL_OUT = System.out;

    static {
        System.setOut(new PrintStream(new OutputStream() {
            @Override
            public void write(int b) throws IOException {
                ByteArrayOutputStream buffer = THREAD_CAPTURE.get();
                if (buffer != null) {
                    buffer.write(b);
                } else {
                    ORIGINAL_OUT.write(b);
                }
            }

            @Override
            public void write(byte[] b, int off, int len) throws IOException {
                ByteArrayOutputStream buffer = THREAD_CAPTURE.get();
                if (buffer != null) {
                    buffer.write(b, off, len);
                } else {
                    ORIGINAL_OUT.write(b, off, len);
                }
            }
        }, true,StandardCharsets.UTF_8));
    }

    /**
     * Common imports automatically added to merged code before compilation.
     */
    private static final String COMMON_IMPORTS = """
            import java.util.*;
            import java.util.stream.*;
            import java.io.*;
            import java.math.*;
            import java.time.*;
            import java.util.function.*;
            import org.junit.jupiter.api.Test;
            import org.junit.jupiter.api.BeforeEach;
            import org.junit.jupiter.api.AfterEach;
            import static org.junit.jupiter.api.Assertions.*;
            """;

    /**
     * Represents the context of a code compilation and execution request.
     *
     * @param solName    Name of the solution class
     * @param testName   Name of the test class
     * @param mergedCode Combined source code to compile
     */
    record CodeContext(String solName, String testName, String mergedCode) {}

    /**
     * Compiles the provided solution and test code, and executes the tests.
     *
     * @param solutionCode The Java source code of the solution
     * @param testCode     The Java source code of the test class
     * @return ExecutionResultDTO containing compilation and test results
     */
    public ExecutionResultDTO compileAndRunTests(String solutionCode, String testCode) {
        String solName = extractClassName(solutionCode);
        String testName = extractClassName(testCode);

        if (solName == null || testName == null) {
            return new ExecutionResultDTO(false, "Erreur de structure",
                    List.of("Impossible de trouver le nom des classes ('class X')."));
        }

        String mergedCode = prepareMergedCode(solutionCode, testCode, solName, testName);
        CodeContext context = new CodeContext(solName, testName, mergedCode);

        return processCompilationAndRun(context);
    }

    /**
     * Builds an extended Java classpath by including all JAR files found in the
     * application's lib/main directory.
     * @return the current JVM classpath extended with discovered JAR files,
     *         or the original java.class.path if no valid library
     *         directory is found
     */
    private String buildClasspath() {
        String appDir = System.getProperty("user.dir");
        File libDir = Paths.get(appDir, "lib", "main").toFile();
        if (!libDir.exists()) {
            libDir = Paths.get(appDir, "target", "quarkus-app", "lib", "main").toFile();
        }

        if (!libDir.exists() || !libDir.isDirectory()) {
            return System.getProperty("java.class.path");
        }

        File[] files = libDir.listFiles((dir, name) -> name.endsWith(".jar"));
        if (files == null) return System.getProperty("java.class.path");

        String jars = Arrays.stream(files)
                .map(File::getAbsolutePath)
                .collect(Collectors.joining(File.pathSeparator));

        return System.getProperty("java.class.path") + File.pathSeparator + jars;
    }

    /**
     * Processes compilation and execution for a given code context.
     *
     * @param ctx The code context containing merged code and class names
     * @return ExecutionResultDTO containing compilation or test execution results
     */
    private ExecutionResultDTO processCompilationAndRun(CodeContext ctx) {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            return new ExecutionResultDTO(false, "Erreur Serveur",
                    List.of("Compilateur introuvable (JDK requis)."));
        }

        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        InMemoryFileManager fileManager = new InMemoryFileManager(
                compiler.getStandardFileManager(diagnostics, null, null));

        boolean compiled = compileSource(compiler, fileManager, diagnostics, ctx);

        if (!compiled) {
            return new ExecutionResultDTO(false, "Erreur de compilation", formatDiagnostics(diagnostics));
        }
        return runTestsSafe(fileManager, ctx.testName());
    }

    /**
     * Merges solution and test code into a single compilable source.
     * Removes existing imports and adds common imports.
     *
     * @param solCode  Solution source code
     * @param testCode Test source code
     * @param solName  Solution class name
     * @param testName Test class name
     * @return Merged Java source code
     */
    private String prepareMergedCode(String solCode, String testCode, String solName, String testName) {
        String cleanSol = removeImports(solCode).replaceFirst("public\\s+class", "class");
        String cleanTests = removeImports(testCode)
                .replaceFirst("class\\s+" + testName, "public class " + testName + " extends " + solName);
        return COMMON_IMPORTS + "\n" + cleanSol + "\n\n" + cleanTests;
    }

    /**
     * Executes JUnit tests for a given test class.
     *
     * @param testClass The test class to execute
     * @return ExecutionResultDTO containing test results
     */
    private ExecutionResultDTO executeJUnitTests(Class<?> testClass) {
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(selectClass(testClass)).build();
        Launcher launcher = LauncherFactory.create();
        SummaryGeneratingListener listener = new SummaryGeneratingListener();
        launcher.registerTestExecutionListeners(listener);

        String output = captureOutput(() -> launcher.execute(request));
        return buildResultFromSummary(listener.getSummary(), output);
    }

    /**
     * Captures standard output during code execution.
     *
     * @param action Runnable action whose output should be captured
     * @return Captured output as a string
     */
    private String captureOutput(Runnable action) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        THREAD_CAPTURE.set(buffer);
        try {
            action.run();
        } finally {
            THREAD_CAPTURE.remove();
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }

    /**
     * Builds an execution result from a JUnit test summary.
     *
     * @param summary Test execution summary
     * @param output  Captured standard output
     * @return ExecutionResultDTO with test success/failure details
     */
    private ExecutionResultDTO buildResultFromSummary(TestExecutionSummary summary, String output) {
        if (summary.getTestsFailedCount() == 0 && summary.getTestsFoundCount() > 0) {
            return new ExecutionResultDTO(true,
                    "Succès ! " + summary.getTestsFoundCount() + " tests passés.\n" + output,
                    Collections.emptyList());
        }

        List<String> failures = new ArrayList<>();
        summary.getFailures().forEach(f -> failures.add(
                f.getTestIdentifier().getDisplayName() + " : " + f.getException().getMessage()));

        if (summary.getTestsFoundCount() == 0) {
            failures.add("Aucun test trouvé (@Test manquant ?).");
        }
        return new ExecutionResultDTO(false, "Échec des tests.\n" + output, failures);
    }

    /**
     * Safely runs JUnit tests using a custom in-memory class loader.
     *
     * @param fileManager    In-memory file manager containing compiled classes
     * @param testClassName  Name of the test class
     * @return ExecutionResultDTO containing test execution results
     */
    private ExecutionResultDTO runTestsSafe(InMemoryFileManager fileManager, String testClassName) {
        try {
            ClassLoader classLoader = fileManager.getClassLoader(null);
            Class<?> testClass = classLoader.loadClass(testClassName);
            return executeJUnitTests(testClass);
        } catch (ClassNotFoundException e) {
            return new ExecutionResultDTO(false, "Erreur interne",
                    List.of("Classe introuvable : " + e.getMessage()));
        } catch (Exception e) {
            return new ExecutionResultDTO(false, "Erreur d'exécution", List.of(e.getMessage()));
        }
    }

    /**
     * Formats compilation diagnostics into readable messages.
     *
     * @param diagnostics DiagnosticCollector from the compiler
     * @return List of formatted error messages
     */
    private List<String> formatDiagnostics(DiagnosticCollector<JavaFileObject> diagnostics) {
        return diagnostics.getDiagnostics().stream()
                .map(d -> "Erreur Ligne " + d.getLineNumber() + ": " + d.getMessage(Locale.FRENCH))
                .collect(Collectors.toList());
    }

    /**
     * Compiles the provided Java source code in-memory.
     *
     * @param compiler    JavaCompiler instance
     * @param fileManager In-memory file manager
     * @param diagnostics DiagnosticCollector to capture errors
     * @param ctx         CodeContext containing merged source code
     * @return true if compilation succeeded, false otherwise
     */
    private boolean compileSource(JavaCompiler compiler, JavaFileManager fileManager,
                                  DiagnosticCollector<JavaFileObject> diagnostics, CodeContext ctx) {
        List<JavaFileObject> sourceFiles = List.of(new JavaSourceFromString(ctx.testName(), ctx.mergedCode()));
        String classpath = buildClasspath();
        List<String> options = new ArrayList<>();
        options.add("-classpath");
        options.add(classpath);
        options.add("-proc:none");

        JavaCompiler.CompilationTask task = compiler.getTask(
                null, fileManager, diagnostics, options, null, sourceFiles);
        return task.call();
    }

    /**
     * Removes import statements from Java code.
     *
     * @param code Source code
     * @return Code without import statements
     */
    private String removeImports(String code) {
        return code.replaceAll("(?m)^\\s*import\\s+.*;\\s*$", "");
    }

    /**
     * Extracts the class name from Java source code.
     *
     * @param code Java source code
     * @return Class name, or null if not found
     */
    private String extractClassName(String code) {
        if (code == null) return null;
        Matcher matcher = Pattern.compile("class\\s+(\\w+)").matcher(code);
        return matcher.find() ? matcher.group(1) : null;
    }

    /**
     * In-memory representation of a Java source file.
     */
    static class JavaSourceFromString extends SimpleJavaFileObject {
        final String code;

        JavaSourceFromString(String name, String code) {
            super(URI.create("string:///" + name.replace('.', '/') + Kind.SOURCE.extension), Kind.SOURCE);
            this.code = code;
        }

        @Override
        public CharSequence getCharContent(boolean ignoreEncodingErrors) {
            return code;
        }
    }

    /**
     * Custom JavaFileManager to store compiled classes in memory.
     */
    static class InMemoryFileManager extends ForwardingJavaFileManager<StandardJavaFileManager> {
        private final Map<String, JavaClassAsBytes> compiledClasses = new HashMap<>();

        private InMemoryFileManager(StandardJavaFileManager fileManager) { super(fileManager); }

        @Override
        public JavaFileObject getJavaFileForOutput(Location location, String className, JavaFileObject.Kind kind, FileObject sibling) {
            JavaClassAsBytes classAsBytes = new JavaClassAsBytes(className, kind);
            compiledClasses.put(className, classAsBytes);
            return classAsBytes;
        }

        @Override
        public ClassLoader getClassLoader(Location location) {
            return new ClassLoader(Thread.currentThread().getContextClassLoader()) {
                @Override
                public Class<?> findClass(String name) throws ClassNotFoundException {
                    JavaClassAsBytes bytes = compiledClasses.get(name);
                    if (bytes != null) {
                        byte[] b = bytes.getBytes();
                        return defineClass(name, b, 0, b.length);
                    }
                    return super.findClass(name);
                }
            };
        }


    }

    /**
     * Holds compiled class bytecode in memory.
     */
    static class JavaClassAsBytes extends SimpleJavaFileObject {
        private final ByteArrayOutputStream bos = new ByteArrayOutputStream();

        JavaClassAsBytes(String name, Kind kind) {
            super(URI.create("string:///" + name.replace('.', '/') + kind.extension), kind);
        }

        @Override
        public java.io.OutputStream openOutputStream() {
            return bos;
        }

        public byte[] getBytes() {
            return bos.toByteArray();
        }
    }

}
