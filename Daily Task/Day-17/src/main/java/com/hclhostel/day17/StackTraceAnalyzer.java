package com.hclhostel.day17;

import java.util.ArrayList;
import java.util.List;

public final class StackTraceAnalyzer {
    private StackTraceAnalyzer() {
    }

    public static String summarize(Throwable throwable) {
        List<String> exceptionChain = new ArrayList<>();
        Throwable current = throwable;

        while (current != null) {
            exceptionChain.add(current.getClass().getName()
                    + ": "
                    + String.valueOf(current.getMessage()));
            current = current.getCause();
        }

        StringBuilder result = new StringBuilder();
        result.append("Exception chain:\n");
        for (int i = 0; i < exceptionChain.size(); i++) {
            result.append(i == 0 ? "  " : "  Caused by: ");
            result.append(exceptionChain.get(i)).append('\n');
        }

        result.append("First application frame: ");
        StackTraceElement frame = firstApplicationFrame(throwable);
        if (frame == null) {
            result.append("none");
        } else {
            result.append(frame.getClassName())
                    .append('.')
                    .append(frame.getMethodName())
                    .append(" (")
                    .append(frame.getFileName())
                    .append(':')
                    .append(frame.getLineNumber())
                    .append(')');
        }
        return result.toString();
    }

    public static StackTraceElement firstApplicationFrame(Throwable throwable) {
        for (Throwable current = throwable; current != null; current = current.getCause()) {
            for (StackTraceElement element : current.getStackTrace()) {
                if (element.getClassName().startsWith("com.hclhostel.day17")) {
                    return element;
                }
            }
        }
        return null;
    }
}
