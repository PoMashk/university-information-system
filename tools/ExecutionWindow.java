import javax.swing.*;
import java.awt.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** Displays real compiler/program output in a window for the execution screenshot. */
public class ExecutionWindow {
    private static JTextArea area;
    private static Path root;
    private static void append(String value) { SwingUtilities.invokeLater(() -> area.append(value)); }
    private static int execute(java.util.List<String> command, Path input) throws Exception {
        String executable=Paths.get(command.get(0)).getFileName().toString();
        append("\n> " + executable + " " + (executable.equals("javac.exe") ? "-encoding UTF-8 -d build/classes [all main and test Java sources]" : String.join(" ", command.subList(1,command.size()))) + "\n");
        ProcessBuilder builder = new ProcessBuilder(command).directory(root.toFile()).redirectErrorStream(true);
        if (input != null) builder.redirectInput(input.toFile());
        Process process = builder.start();
        try (java.io.Reader reader = new java.io.InputStreamReader(process.getInputStream(),StandardCharsets.UTF_8)) {
            char[] chars = new char[2048]; int count;
            while ((count=reader.read(chars))!=-1) append(new String(chars,0,count));
        }
        int code=process.waitFor(); append("[exit code: " + code + "]\n");return code;
    }
    public static void main(String[] args) throws Exception {
        root=Paths.get(args[0]);
        SwingUtilities.invokeAndWait(() -> {
            JFrame frame=new JFrame("МиСПИСиТ — компиляция и выполнение Java");frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            area=new JTextArea();area.setEditable(false);area.setFont(new Font("Consolas",Font.PLAIN,16));
            area.setBackground(new Color(24,28,34));area.setForeground(new Color(229,237,245));area.setMargin(new Insets(16,18,16,18));
            frame.add(new JScrollPane(area));frame.setSize(1180,920);frame.setLocationRelativeTo(null);frame.setVisible(true);
        });
        String javaBin=Paths.get(System.getProperty("java.home"),"bin","java.exe").toString();
        String javac=Paths.get(System.getProperty("java.home"),"bin","javac.exe").toString();
        java.util.List<String> compile=new ArrayList<>(java.util.List.of(javac,"-encoding","UTF-8","-d","build/classes"));
        try(var sources=Files.walk(root.resolve("src"))) {sources.filter(p->p.toString().endsWith(".java")).forEach(p->compile.add(root.relativize(p).toString()));}
        append("Университетская информационная система | Java 21\nРезультаты реальной компиляции и запуска\n");
        if(execute(compile,null)!=0)return;
        execute(java.util.List.of(javaBin,"-Dfile.encoding=UTF-8","-cp","build/classes","university.DomainChecks"),null);
        execute(java.util.List.of(javaBin,"-Dfile.encoding=UTF-8","-cp","build/classes","university.ConsoleApp","--demo"),null);
        append("\nПроверка завершена. Все демонстрационные данные вымышлены.\n");
        SwingUtilities.invokeLater(()->area.setCaretPosition(0));
    }
}
