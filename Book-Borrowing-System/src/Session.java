public class Session {
    private static String loggedInUser = null;
    private static String role         = null;

    public static void login(String username, String userRole) {
        loggedInUser = username;
        role         = userRole;
    }

    public static void logout() {
        loggedInUser = null;
        role         = null;
    }

    public static String getUser()     { return loggedInUser; }
    public static String getRole()     { return role; }
    public static boolean isLoggedIn() { return loggedInUser != null; }
}