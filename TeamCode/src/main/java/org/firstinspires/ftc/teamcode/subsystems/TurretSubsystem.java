package org.firstinspires.ftc.teamcode.subsystems;

import static org.firstinspires.ftc.teamcode.utils.RobotConfig.flywheelMotorName;
import static org.firstinspires.ftc.teamcode.utils.RobotConfig.pollenTurretRotName;
import static org.firstinspires.ftc.teamcode.utils.RobotConfig.servoMultiplier;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.utils.RegressionTable;
import org.firstinspires.ftc.teamcode.utils.RobotConfig;

@Configurable
public class TurretSubsystem {
    DcMotorEx pollenFlywheel;
    Servo pollenTurretRotation;
    ShootingZone zoneDetector;
    Follower follower;

    // constants for pollen flywheel
    public static double mkV = 0.003; // Default baseline for 6000 RPM motors is 0.0015
    public static double mkP = 0.0004;
    public static double mkI = 0.0;
    public static double mkD = 0.0;

    private double targetVelocity = 0.0;
    ///TUNING PIDS REQUIRES THESE PID DECLERATIONS TO BE MOVED TO calculatePowers()
    Controller pollenPID = Controller.pid(mkP, mkI, mkD)
            .plus(Controller.proportionalFeedforward(mkV));

    public TurretSubsystem(HardwareMap hardwareMap, Follower follower, RobotConfig.Alliance alliance){
        pollenFlywheel = hardwareMap.get(DcMotorEx.class, flywheelMotorName);
        pollenFlywheel.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        pollenFlywheel.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        pollenTurretRotation = hardwareMap.get(Servo.class, pollenTurretRotName);
        pollenTurretRotation.setDirection(Servo.Direction.REVERSE);


        this.follower = follower;
        zoneDetector = new ShootingZone(follower, alliance);
        //this.follower = follower;
    }

    public double calculateAimAngleRED() {
        Pose currentPose = follower.pose();
        Pose targetPose = zoneDetector.hiveAimingTargetBasedOnZones();
        double globalTargetAngle = Math.toDegrees(Math.atan2(targetPose.x() - currentPose.x(),  targetPose.y() - currentPose.y()));
        return wrapDegrees(-globalTargetAngle -(270 + Math.toDegrees(currentPose.heading())));
    }
    public double calculateAimAngleBLUE() {
        Pose currentPose = follower.pose();
        Pose targetPose = zoneDetector.hiveAimingTargetBasedOnZones();
        double globalTargetAngle = Math.toDegrees(Math.atan2(targetPose.x() - currentPose.x(),  targetPose.y() - currentPose.y()));
        return wrapDegrees(-globalTargetAngle - (270 + Math.toDegrees(currentPose.heading())));
    }

    public static double wrapDegrees(double degrees) {
        degrees = (degrees + 180.0) % 360.0;
        if (degrees < 0) {
            degrees += 360.0;
        }
        return degrees - 180.0;
    }
    public double getFieldAngle(){
        Pose currentPose = follower.pose();
        Pose targetPose = zoneDetector.hiveAimingTargetBasedOnZones();
        return Math.toDegrees(Math.atan2(targetPose.y() - currentPose.y(), targetPose.x() - currentPose.x()));
    }

    public double getRPMtarget(){
        return targetVelocity;
    }
    public double getFlywheelSpeedUsingRegression(){
        return RegressionTable.getTarget(getDist());
    }
    // Centers the calculation at the 0.5 servo midpoint position
    public void autoAimTurretNoSOTMRED() {
        double servoPosition = 0.5 + (calculateAimAngleRED() * servoMultiplier);
        pollenTurretRotation.setPosition(Math.max(0.0, Math.min(1.0, servoPosition)));
    }
    public void autoAimTurretNoSOTMBLUE() {
        double servoPosition = 0.5 + (calculateAimAngleBLUE() * servoMultiplier);
        pollenTurretRotation.setPosition(Math.max(0.0, Math.min(1.0, servoPosition)));
    }
    public double getDist(){
        Pose currentPose = follower.pose();
        if(getAimState() == ShootingZone.ZoneState.AimingAtLowHive){
            return Math.hypot(zoneDetector.lowerHive.x() - currentPose.x(), (zoneDetector.lowerHive.y()- currentPose.y()));
        }if(getAimState() == ShootingZone.ZoneState.AimingAtHighHive){
            return Math.hypot(zoneDetector.upperHive.x() - currentPose.x(), (zoneDetector.upperHive.y()- currentPose.y()));
        }else{
            return 0;
        }
    }
    public void manualAngleSet(double theta) {
        double servoPosition = 0.5 + (theta * servoMultiplier);
        pollenTurretRotation.setPosition(Math.max(0.0, Math.min(1.0, servoPosition)));
    }
    public void setBothFlywheelsEven(double mainFlywheelSpeed){ this.targetVelocity = mainFlywheelSpeed; }

    public double getMainFlywheelVelocity(){ return pollenFlywheel.getVelocity() / 28 * 60; }

    public void calculatePowers() {
        if (targetVelocity <= 0) {
            pollenFlywheel.setPower(0);
            return;
        }
        // RPM --> Ticks per second
        double targetMainTicks = (targetVelocity * 28.0) / 60.0;

        //pid calculations
        double mainPow = pollenPID.calculate(targetMainTicks - pollenFlywheel.getVelocity(), targetMainTicks);
        //clippingx
        pollenFlywheel.setPower(Math.max(0, Math.min(1, mainPow)));
    }
    public ShootingZone.ZoneState getAimState(){
        zoneDetector.hiveAimingTargetBasedOnZones();
        return zoneDetector.getTarget();
    }
    public Pose targetPose(){
        return zoneDetector.getTargetPose();
    }
}
