package university;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

import university.model.University;
import university.ui.ConsoleUI;

/**
 * Точка входа.
 * Без аргументов - интерактивный режим; с аргументом - команды читаются из файла (UTF-8).
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws IOException {
        boolean fromFile = args.length > 0;
        Charset console = Charset.forName(
                System.getProperty("stdout.encoding", Charset.defaultCharset().name()));
        try (BufferedReader in = fromFile
                ? Files.newBufferedReader(Paths.get(args[0]), StandardCharsets.UTF_8)
                : new BufferedReader(new InputStreamReader(System.in, console))) {
            University university = new University("ВГУ");
            new ConsoleUI(university, in, System.out, fromFile).run();
        }
    }
}
