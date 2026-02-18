package ibs124.spring_security_demystified.robot;

import ibs124.spring_security_demystified.core.Constant;

public abstract class RobotConstant {

    public static final String ROBOT_NAME = "robot";

    public static final String ROBOT_PASSWORD = "robotpwd";

    public static final String ROBOT_ROLE = Constant.ROLE + "ROLE_ROBOT";

    public static final String ROBOT_HEADER = "x-robot-password";

    public static final String ROBOT_DENIED_MESSAGE = "Robot Authentication Denied";

    public static final String ROBOT_DENIED_HEADER = "Content-type";

    public static final String ROBOT_DENIED_HEADER_VALUE = "text/plain;charset=utf-8";

}
