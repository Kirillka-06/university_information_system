import java.io.File;
import java.io.PrintStream;
import java.lang.reflect.*;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Обратный инжиниринг: читает скомпилированные классы (reflection) и печатает
 * диаграмму классов в формате Graphviz DOT.
 *
 *   javac -parameters -encoding UTF-8 -d out -sourcepath src src/university/Main.java
 *   java tools/ReverseEngineer.java out > classes.dot
 *   dot -Tpng classes.dot -o classes.png
 */
public class ReverseEngineer {

    public static void main(String[] args) throws Exception {
        Path root = Paths.get(args[0]);
        List<String> names;
        try (var files = Files.walk(root)) {
            names = files.map(root::relativize).map(Path::toString)
                    .filter(p -> p.endsWith(".class"))
                    .map(p -> p.substring(0, p.length() - 6).replace(File.separatorChar, '.'))
                    .sorted().collect(Collectors.toList());
        }
        URLClassLoader loader = new URLClassLoader(new URL[] {root.toUri().toURL()});
        Map<String, Class<?>> classes = new LinkedHashMap<>();
        for (String name : names) {
            Class<?> type = Class.forName(name, false, loader);
            classes.put(type.getSimpleName(), type);
        }

        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        out.println("digraph classes {");
        out.println("  graph [rankdir=TB, nodesep=0.7, ranksep=1.0, splines=spline, dpi=110];");
        out.println("  node [shape=plain, fontname=\"DejaVu Sans\", fontsize=10];");
        out.println("  edge [fontname=\"DejaVu Sans\", fontsize=9];");
        for (Class<?> type : classes.values()) {
            out.println("  " + type.getSimpleName() + " [label=<" + box(type) + ">];");
        }
        for (Class<?> type : classes.values()) {
            Class<?> parent = type.getSuperclass();
            if (parent != null && classes.containsValue(parent)) {
                out.println("  " + parent.getSimpleName() + " -> " + type.getSimpleName()
                        + " [dir=back, arrowtail=onormal, arrowsize=1.3];");
            }
        }
        associations(classes, out);
        out.println("  Main -> University [style=dashed, arrowhead=vee, label=\"«create»\"];");
        out.println("  Main -> ConsoleUI [style=dashed, arrowhead=vee, label=\"«create»\"];");
        layout(classes.keySet(), out);
        out.println("}");
    }

    /** Расположение классов по уровням (влияет только на внешний вид). */
    private static void layout(Set<String> present, PrintStream out) {
        String[] rows = {
            "Main ConsoleUI University",
            "Course Employee Faculty Project",
            "AdministrativeEmployee ResearchAssociate Institute Participation",
            "Lecturer Checks DomainException"
        };
        String previous = null;
        for (String row : rows) {
            List<String> nodes = Arrays.stream(row.split(" ")).filter(present::contains)
                    .collect(Collectors.toList());
            out.println("  { rank=same; " + String.join("; ", nodes) + "; }");
            if (previous != null && !nodes.isEmpty()) {
                out.println("  " + previous + " -> " + nodes.get(0) + " [style=invis];");
            }
            previous = nodes.isEmpty() ? previous : nodes.get(0);
        }
    }

    /** Поля, типы которых являются классами системы, изображаются ассоциациями. */
    private static void associations(Map<String, Class<?>> classes, PrintStream out) {
        Map<String, String[]> ends = new LinkedHashMap<>();
        for (Class<?> type : classes.values()) {
            for (Field field : type.getDeclaredFields()) {
                Class<?> target = field.getType();
                String multiplicity = "";
                if (field.getGenericType() instanceof ParameterizedType) {
                    Type[] arguments = ((ParameterizedType) field.getGenericType()).getActualTypeArguments();
                    target = (Class<?>) arguments[arguments.length - 1];
                    multiplicity = "*";
                } else if (Modifier.isFinal(field.getModifiers())) {
                    multiplicity = "1";
                }
                if (classes.containsValue(target)) {
                    ends.put(type.getSimpleName() + ">" + target.getSimpleName(),
                            new String[] {field.getName(), multiplicity});
                }
            }
        }
        Set<String> done = new HashSet<>();
        for (Map.Entry<String, String[]> entry : ends.entrySet()) {
            String[] pair = entry.getKey().split(">");
            if (done.contains(entry.getKey())) {
                continue;
            }
            String[] forward = entry.getValue();
            String[] back = ends.get(pair[1] + ">" + pair[0]);
            done.add(pair[1] + ">" + pair[0]);
            String attributes = "headlabel=\"" + forward[0] + "\\n" + forward[1] + "\", labeldistance=2.2";
            if (back == null) {
                attributes += ", arrowhead=vee";
            } else {
                attributes += ", dir=none, taillabel=\"" + back[0] + "\\n" + back[1] + "\"";
            }
            out.println("  " + pair[0] + " -> " + pair[1] + " [" + attributes + "];");
        }
    }

    private static String box(Class<?> type) {
        StringBuilder html = new StringBuilder("<TABLE BORDER=\"0\" CELLBORDER=\"1\" CELLSPACING=\"0\" CELLPADDING=\"5\">");
        boolean isAbstract = Modifier.isAbstract(type.getModifiers());
        String title = "<B>" + type.getSimpleName() + "</B>";
        if (isAbstract) {
            title = "{abstract}<BR/><I>" + title + "</I>";
        }
        String packageName = type.getPackageName();
        html.append("<TR><TD BGCOLOR=\"#dbe8f6\">").append(title)
            .append("<BR/><FONT POINT-SIZE=\"8\">").append(packageName).append("</FONT></TD></TR>");

        StringBuilder fields = new StringBuilder();
        for (Field field : type.getDeclaredFields()) {
            String line = visibility(field.getModifiers()) + " " + field.getName() + ": "
                    + shortName(field.getGenericType());
            fields.append(member(line, field.getModifiers()));
        }
        StringBuilder methods = new StringBuilder();
        for (Constructor<?> constructor : type.getDeclaredConstructors()) {
            String line = visibility(constructor.getModifiers()) + " " + type.getSimpleName()
                    + "(" + parameters(constructor.getParameters()) + ")";
            methods.append(member(line, constructor.getModifiers()));
        }
        Method[] declared = type.getDeclaredMethods();
        Arrays.sort(declared, Comparator.comparing(Method::getName)
                .thenComparingInt(Method::getParameterCount));
        for (Method method : declared) {
            if (method.isSynthetic()) {
                continue;
            }
            String line = visibility(method.getModifiers()) + " " + method.getName() + "("
                    + parameters(method.getParameters()) + "): " + shortName(method.getGenericReturnType());
            methods.append(member(line, method.getModifiers()));
        }
        for (StringBuilder part : List.of(fields, methods)) {
            html.append("<TR><TD ALIGN=\"LEFT\" BALIGN=\"LEFT\">")
                .append(part.length() == 0 ? " " : part).append("</TD></TR>");
        }
        return html.append("</TABLE>").toString();
    }

    private static String member(String line, int modifiers) {
        String text = line.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        if (Modifier.isStatic(modifiers)) {
            text = "<U>" + text + "</U>";
        } else if (Modifier.isAbstract(modifiers)) {
            text = "<I>" + text + "</I>";
        }
        return text + "<BR/>";
    }

    private static String parameters(Parameter[] parameters) {
        return Arrays.stream(parameters)
                .map(p -> p.getName() + ": " + shortName(p.getParameterizedType()))
                .collect(Collectors.joining(", "));
    }

    private static String shortName(Type type) {
        return type.getTypeName().replaceAll("[a-z]+\\.", "");
    }

    private static String visibility(int modifiers) {
        if (Modifier.isPublic(modifiers)) {
            return "+";
        }
        if (Modifier.isProtected(modifiers)) {
            return "#";
        }
        return Modifier.isPrivate(modifiers) ? "-" : "~";
    }
}
