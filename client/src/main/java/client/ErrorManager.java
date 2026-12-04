package client;

public class ErrorManager {
    public static String formatError(String command, Exception error) {
        if (error == null || error.getMessage() == null) {
            return command + " failed: Unknown error.";
        }

        String msg = error.getMessage();
        if (msg.contains("400")) {
            return command + " failed: Invalid request";
        } else if (msg.contains("401")) {
            return command + " failed: Unauthorized";
        } else if (msg.contains("403")) {
            return command + " failed: already taken or invalid";
        } else if (msg.contains("500")) {
            return command + " failed: Internal server error";
        }

        return command + " failed: " + msg;
    }
}