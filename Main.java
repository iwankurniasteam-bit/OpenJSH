import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Main {
    // Track state from the previous command
    private static String lastInput = null;
    private static String lastStderr = "";
    private static int lastExitCode = 0;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        File currentDir = new File(System.getProperty("user.home"));

        System.out.println("Welcome to OpenJSH! Type 'exit' to quit.");

        while (true) {
            System.out.print(currentDir.getName() + " $> ");

            if (!scanner.hasNextLine()) {
                break;
            }

            String input = scanner.nextLine().trim();

            if (input.isEmpty()) {
                continue;
            }

            // Handle the 'fuck' command before updating lastInput
            if (input.equals("cmdfix")) {
                if (lastInput == null || lastExitCode == 0) {
                    System.out.println("Nothing to fix!");
                    continue;
                }

                String fixedInput = suggestFix(lastInput, lastStderr);
                if (fixedInput == null) {
                    System.out.println("No fix found for: " + lastInput);
                    continue;
                }

                System.out.println("Running: " + fixedInput);
                input = fixedInput; // Replace current input with the fixed command
            }

            // Reset state for the command we are about to run
            lastInput = input;
            lastStderr = "";
            lastExitCode = 0;

            List<String> tokens = parseArguments(input);
            String command = tokens.get(0);

            if (command.equals("exit")) {
                System.out.println("Goodbye!");
                break;

            } else if (command.equals("cd")) {
                currentDir = handleCd(tokens, currentDir);
                continue;

            } else if (command.equals("ls")) {
                listFiles(currentDir);
                continue;

            } else if (command.equals("pwd")) {
                printWorkingDirectory(currentDir);
                continue;
            }

            try {
                executeCommand(tokens, currentDir);

            } catch (IOException e) {
                lastExitCode = 127; // Standard "command not found" exit code
                lastStderr = "Command not found: " + command;
                System.err.println(lastStderr);

            } catch (InterruptedException e) {
                System.err.println("Process was interrupted.");
                Thread.currentThread().interrupt();
            }
        }

        scanner.close();
    }

    private static void executeCommand(
            List<String> tokens,
            File currentDir
    ) throws IOException, InterruptedException {

        ProcessBuilder pb = new ProcessBuilder(tokens);
        pb.directory(currentDir);

        // Inherit stdin and stdout, but pipe stderr so we can read AND print it
        pb.redirectInput(ProcessBuilder.Redirect.INHERIT);
        pb.redirectOutput(ProcessBuilder.Redirect.INHERIT);

        Process process = pb.start();

        // Capture stderr while displaying it to the user
        StringBuilder stderrBuilder = new StringBuilder();
        try (BufferedReader errReader = new BufferedReader(
                new InputStreamReader(process.getErrorStream()))) {
            String line;
            while ((line = errReader.readLine()) != null) {
                System.err.println(line);
                stderrBuilder.append(line).append("\n");
            }
        }

        lastExitCode = process.waitFor();
        lastStderr = stderrBuilder.toString();
    }

    private static String suggestFix(String cmd, String stderr) {
        List<String> tokens = parseArguments(cmd);
        String firstWord = tokens.get(0);

        // Rule 1: Common command typos (including built-ins)
        Map<String, String> typos = Map.of(
                "sl", "ls",
                "cta", "cat",
                "gti", "git",
                "pyhton", "python",
                "pdc", "pwd",
                "cdd", "cd"
        );
        if (typos.containsKey(firstWord)) {
            return cmd.replaceFirst(Pattern.quote(firstWord), typos.get(firstWord));
        }

        // Rule 2: Permission denied -> prepend sudo
        if (stderr.contains("Permission denied") || stderr.contains("EACCES")) {
            return "sudo " + cmd;
        }

        // Rule 3: Git "Did you mean" suggestions
        if (firstWord.equals("git") && stderr.contains("Did you mean")) {
            Pattern p = Pattern.compile("Did you mean this\\?\\s+([a-zA-Z0-9_-]+)");
            Matcher m = p.matcher(stderr);
            if (m.find() && tokens.size() > 1) {
                String badSubcommand = tokens.get(1);
                return cmd.replaceFirst(Pattern.quote(badSubcommand), m.group(1));
            }
        }

        return null;
    }

    private static File handleCd(List<String> tokens, File currentDir) {
        if (tokens.size() < 2) {
            return new File(System.getProperty("user.home"));
        }

        String targetPath = tokens.get(1);
        File newDir = targetPath.startsWith("/")
                ? new File(targetPath)
                : new File(currentDir, targetPath);

        if (newDir.exists() && newDir.isDirectory()) {
            try {
                return newDir.getCanonicalFile();
            } catch (IOException e) {
                return newDir;
            }
        } else {
            lastExitCode = 1;
            lastStderr = "cd: no such file or directory: " + targetPath;
            System.err.println(lastStderr);
            return currentDir;
        }
    }

    private static void printWorkingDirectory(File directory) {
        try {
            System.out.println(directory.getCanonicalPath());
        } catch (IOException e) {
            lastExitCode = 1;
            lastStderr = "pwd: unable to determine current directory";
            System.err.println(lastStderr);
        }
    }

    private static List<String> parseArguments(String input) {
        List<String> tokens = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean insideQuotes = false;

        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (c == '"') {
                insideQuotes = !insideQuotes;
            } else if (c == ' ' && !insideQuotes) {
                if (sb.length() > 0) {
                    tokens.add(sb.toString());
                    sb.setLength(0);
                }
            } else {
                sb.append(c);
            }
        }

        if (sb.length() > 0) {
            tokens.add(sb.toString());
        }
        return tokens;
    }

    private static void listFiles(File directory) {
        File[] files = directory.listFiles();
        if (files == null) {
            lastExitCode = 1;
            lastStderr = "ls: unable to read directory";
            System.err.println(lastStderr);
            return;
        }
        for (File file : files) {
            System.out.println(file.getName());
        }
    }
}
