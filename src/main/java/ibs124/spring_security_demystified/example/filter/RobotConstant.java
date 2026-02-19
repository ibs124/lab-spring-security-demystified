package ibs124.spring_security_demystified.example.filter;

abstract class RobotConstant {

    public static final String USERNAME = "robot";

    public static final String PASSWORD = "beep";

    public static final String ROLE = RobotConstant.ROLE + "ROLE_ROBOT";

    public static final String HEADER = "x-robot-password";

    public static final String DENIED_MESSAGE = "Robot Authentication Denied";

    public static final String DENIED_HEADER = "Content-type";

    public static final String DENIED_HEADER_VALUE = "text/plain;charset=utf-8";

}
