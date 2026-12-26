package org.firstinspires.ftc.teamcode.utils;

import com.pedropathing.math.Pose;

public class RobotConfig {
    //intakestuff
    public static double pollenGateCloseVal = 0.45;
    public static double pollenGateOpenVal = 0;
    public static double nectarGateCloseVal = 0;
    public static double nectarGateOpenVal = 1;
    public static double flowerRampDeployVal = 0;
    public static double flowerRampRetractVal = 1;


    public static final String transferName = "transfer";
    public static final String intakeName = "intake";
    public static final String flowerRampNameR = "flowerR";
    public static final String flowerRampNameL = "flowerL";

    public static final double intakeMotorEncoderRes = 145.1;
    public static final String pollenGateServoName = "pollenGate";
    public static final String nectarGateServoName = "nectarGate";

    //turret

    public static final String pollenFlywheelMotorName = "pollenShooter";
    public static final String nectarFlywheelMotorName = "nectarShooter";

    public static final String pollenTurretRotName = "pollenTurretRot";
    public static final String nectarTurretRotName = "nectarTurretRot";


    public static int turretRotationDegrees = 170;
    public static double servoMultiplier = 1.0/turretRotationDegrees; //1 div by servo range (deg)


    //LL
    public static final String LLname = "limelight";
    public static final double LLtiltAngle = 30;
    public static final double LLHeight = 10;
    public static final double LLForwardOffset = -1;
    public static final double LLRightOffset = 0;
    //for shooting automation: shooting zones
    ///RED
    public static Rectangle upperRedRect = new Rectangle(new Pose(0,78), new Pose(0,144),
            new Pose(100,144), new Pose(100,78));
    public static Rectangle lowerRedRect = new Rectangle(new Pose(0,0), new Pose(0,66),
            new Pose(100,66), new Pose(100,0));
    ///BLUE
    public static Rectangle upperBlueRect = new Rectangle(new Pose(44,78), new Pose(44,144),
            new Pose(144,144), new Pose(144,78));
    public static Rectangle lowerBlueRect = new Rectangle(new Pose(144,0), new Pose(144,66),
            new Pose(44,66), new Pose(44,0));


    ///---Hive points to aim at
    public static Pose lowerRedHiveAim = new Pose(57.5, 56);
    public static Pose upperRedHiveAim = new Pose(57.5, 88);
    public static Pose lowerBlueHiveAim = new Pose(86.4, 56);
    public static Pose upperBlueHiveAim = new Pose(86.4, 88);
    ///--- end
    public enum Alliance{
        RED, BLUE
    }
    public static final String allianceKey = "allianceRedOrBlue";




}
