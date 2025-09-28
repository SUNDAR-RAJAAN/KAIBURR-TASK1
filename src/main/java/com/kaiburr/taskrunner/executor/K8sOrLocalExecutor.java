package com.kaiburr.taskrunner.executor;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.StringJoiner;

/**
 * Simplified executor: runs locally using ProcessBuilder.
 */
public class K8sOrLocalExecutor {

    public static String runCommand(String command) throws Exception {
        ProcessBuilder pb = new ProcessBuilder("bash", "-lc", command);
        pb.redirectErrorStream(true);
        Process p = pb.start();

        BufferedReader reader = new BufferedReader(new InputStreamReader(p.getInputStream()));
        StringJoiner out = new StringJoiner(System.lineSeparator());
        String line;
        while ((line = reader.readLine()) != null) {
            out.add(line);
        }
        int exit = p.waitFor();
        return "exitCode=" + exit + "\n" + out.toString();
    }
}
