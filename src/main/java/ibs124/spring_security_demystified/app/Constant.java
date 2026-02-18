package ibs124.spring_security_demystified.app;

public abstract class Constant {

    // URLs

    public static final String URL_MATCHER_ALL = "/**";

    public static final String URL_PUBLIC = "/";

    public static final String URL_PRIVATE = "/private";

    public static final String BODY_PUBLIC = " Hello world ";

    public static final String BODY_PRIVATE = " Welcome to the private page ";

    // Users

    public static final String PASSWORD = "{noop}aaa";

    public static final String ROLE_ADMIN = "ADMIN";

    public static final String ROLE_USER = "ADMIN";

    public static final String USERNAME_ADMIN = "admin";

    public static final String USERNAME_USER = "user";

}
