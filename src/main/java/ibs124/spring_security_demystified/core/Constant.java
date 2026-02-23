package ibs124.spring_security_demystified.core;

public abstract class Constant {

    public static final String UTF8 = "utf-8";

    public static final String HEADER_CONTENT_TYPE = "Content-type";

    public static final String HEADER_CONTENT_TYPE_TEXT = "text/plain;charset=utf-8";

    public static final String MESSAGE_AUTH_SUCCESS = " Authentication Succes ";

    // URLs

    public static final String URL_MATCHER_ALL = "/**";

    public static final String URL_PUBLIC = "/";

    public static final String URL_PRIVATE = "/private";

    public static final String BODY_PUBLIC = " Hello world ";

    public static final String BODY_PRIVATE = " Welcome to the private page ";

    // Users

    public static final String PASSWORD = "{noop}aaa";

    public static final String ROLE = "ROLE";

    public static final String ROLE_ADMIN = ROLE + "_ADMIN";

    public static final String ROLE_USER = ROLE + "_USER";

    public static final String USERNAME_ADMIN = "admin";

    public static final String USERNAME_USER = "user";

    // Robot
    public static final String ROBOT_USERNAME = "robot";

    public static final String[] ROBOT_PASSWORDS = { "beep", "boop" };

    public static final String ROBOT_ROLE = ROLE + "ROBOT";

    public static final String ROBOT_HEADER = "x-robot-password";

    public static final String ROBOT_DENIED = "\nRobot Authentication Denied\n";

    // Oauth2
    public static final int OAUTH2_RATE = 2;

    public static final String OAUTH2_RATE_ERROR_MESSAGE = "Oauth2 login locked for "
    + OAUTH2_RATE + " minutes after successful login";

}
