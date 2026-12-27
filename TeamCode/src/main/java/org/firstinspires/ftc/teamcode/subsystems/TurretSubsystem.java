package org.firstinspires.ftc.teamcode.subsystems;

import static org.firstinspires.ftc.teamcode.utils.RobotConfig.nectarFlywheelMotorName;
import static org.firstinspires.ftc.teamcode.utils.RobotConfig.nectarTurretRotName;
import static org.firstinspires.ftc.teamcode.utils.RobotConfig.pollenFlywheelMotorName;
import static org.firstinspires.ftc.teamcode.utils.RobotConfig.pollenTurretRotName;
import static org.firstinspires.ftc.teamcode.utils.RobotConfig.servoMultiplier;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.math.Velocity;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.utils.RegressionTable;
import org.firstinspires.ftc.teamcode.utils.RobotConfig;

@Configurable
public class TurretSubsystem {
    DcMotorEx pollenFlywheel;
    DcMotorEx nectarFlywheel;

    Servo pollenTurretRotation;
    Servo nectarTurretRotation;

    ShootingZone zoneDetector;
    Follower follower;

    // constants for pollen flywheel
    public static double pkV = 0.006; // Default baseline for 6000 RPM motors is 0.0015
    public static double pkP = 0.00045;
    public static double pkI = 0.0;
    public static double pkD = 0.0;
    // constants for nectar flywheel
    public static double nkV = 0.006; // Default baseline for 6000 RPM motors is 0.0015
    public static double nkP = 0.00039;
    public static double nkI = 0.0;
    public static double nkD = 0.0;

    private double PollenTargetVelocity = 0.0;
    private double NectarTargetVelocity = 0.0;

    ///TUNING PIDS REQUIRES THESE PID DECLERATIONS TO BE MOVED TO calculatePowers()


    public TurretSubsystem(HardwareMap hardwareMap, Follower follower, RobotConfig.Alliance alliance){
        pollenFlywheel = hardwareMap.get(DcMotorEx.class, pollenFlywheelMotorName);
        pollenFlywheel.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        pollenFlywheel.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        pollenTurretRotation = hardwareMap.get(Servo.class, pollenTurretRotName);
        pollenTurretRotation.setDirection(Servo.Direction.FORWARD);
        pollenTurretRotation.resetDeviceConfigurationForOpMode();


        nectarTurretRotation = hardwareMap.get(Servo.class, nectarTurretRotName);
        nectarTurretRotation.setDirection(Servo.Direction.FORWARD);
        nectarTurretRotation.resetDeviceConfigurationForOpMode();
        nectarTurretRotation.setPosition(0.5);


        nectarFlywheel = hardwareMap.get(DcMotorEx.class, nectarFlywheelMotorName);
        nectarFlywheel.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        nectarFlywheel.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        this.follower = follower;
        zoneDetector = new ShootingZone(follower, alliance);
        //this.follower = follower;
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

    public double getFlywheelSpeedUsingRegression(){
        return RegressionTable.getTarget(getDist());
    }
    // Centers the calculation at the 0.5 servo midpoint position
    public void autoAimTurrets() {
        nectarTurretRotation.setPosition(Math.max(0.0, Math.min(1.0, 0.5 + (calculateTurretAngle(4.2) * servoMultiplier))));
        pollenTurretRotation.setPosition(Math.max(0.0, Math.min(1.0, 0.5 + (calculateTurretAngle(-3.0) * servoMultiplier))));
    }
    /**
     * Shifts the real target opposite to the robot's current velocity.
     * When stopped this returns the exact original target.
     */
    private Pose getVirtualTarget(double leadTime) {
        Pose realTarget = zoneDetector.hiveAimingTargetBasedOnZones();
        Velocity vel = follower.velocity();
        double fakeX = realTarget.x() - (vel.vx * leadTime);
        double fakeY = realTarget.y() - (vel.vy * leadTime);
        return new Pose(fakeX, fakeY);
    }

    public double calculateTurretAngle(double offsetInches) {
        Pose cur = follower.pose(), target = zoneDetector.hiveAimingTargetBasedOnZones();
        double tx = cur.x() + offsetInches * Math.cos(cur.heading());
        double ty = cur.y() + offsetInches * Math.sin(cur.heading());
        return wrapDegrees(Math.toDegrees(Math.atan2(target.x() - tx, target.y() - ty)) + (270 + Math.toDegrees(cur.heading())));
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
        nectarTurretRotation.setPosition(Math.max(0.0, Math.min(1.0, servoPosition)));

    }
    public void setPollenFlywheel(double mainFlywheelSpeed){ this.PollenTargetVelocity = mainFlywheelSpeed; }
    public void setNectarFlywheel(double mainFlywheelSpeed){ this.NectarTargetVelocity = mainFlywheelSpeed; }

    public double getPollenFlywheelVelocity(){ return pollenFlywheel.getVelocity() / 28 * 60; }
    public double getNectarFlywheelVelocity(){ return nectarFlywheel.getVelocity() / 28 * 60; }

    public void calculatePowers() {
        Controller  pollenPID = Controller.pid(pkP, pkI, pkD)
                .plus(Controller.proportionalFeedforward(pkV));
        Controller nectarPID = Controller.pid(nkP, nkI, nkD)
                .plus(Controller.proportionalFeedforward(nkV));
        if (PollenTargetVelocity <= 0) {
            pollenFlywheel.setPower(0);
        } else {
            double pollenTicks = (PollenTargetVelocity * 28.0) / 60.0;
            double pollenPow = pollenPID.calculate(pollenTicks - pollenFlywheel.getVelocity(), pollenTicks);
            pollenFlywheel.setPower(Math.max(-0.5, Math.min(1, pollenPow)));
        }

        if (NectarTargetVelocity <= 0) {
            nectarFlywheel.setPower(0);
        } else {
            double nectarTicks = (NectarTargetVelocity * 28.0) / 60.0;
            double nectarPow = nectarPID.calculate(nectarTicks - nectarFlywheel.getVelocity(), nectarTicks);
            nectarFlywheel.setPower(Math.max(-0.5, Math.min(1, nectarPow)));
        }
    }

    public ShootingZone.ZoneState getAimState(){
        zoneDetector.hiveAimingTargetBasedOnZones();
        return zoneDetector.getTarget();
    }
    public Pose targetPose(){
        return zoneDetector.getTargetPose();
    }
}
