package org.firstinspires.ftc.teamcode.teleops;

import static org.firstinspires.ftc.teamcode.utils.RobotConfig.allianceKey;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.ShootingZone;
import org.firstinspires.ftc.teamcode.subsystems.TurretSubsystem;
import org.firstinspires.ftc.teamcode.utils.RobotConfig;

@TeleOp
public class LM1BlueTeleop extends OpMode {
    IntakeSubsystem intake;
    TurretSubsystem turret;
    Follower f;
    private double  mainRPM = 0;
    boolean flowerDeployed = false;
    @Override
    public void init() {
        //pedro pathing follower
        f = Constants.create(hardwareMap);
        //intake subsystem
        intake = new IntakeSubsystem(hardwareMap);
        //turret subsystem
        turret = new TurretSubsystem(hardwareMap,f, (RobotConfig.Alliance)blackboard.get(allianceKey));
    }

    @Override
    public void loop() {
        //intake controls
        if(gamepad2.right_trigger > 0.1){
            intake.setIntakePower(gamepad2.right_trigger/1.3);
            intake.setTransferPower(gamepad2.right_trigger);
        }else if(gamepad2.left_trigger > 0.15){
            intake.setIntakePower(-gamepad2.left_trigger);
        }else{
            intake.setIntakePower(0);
            intake.setTransferPower(0);
        }
        if(gamepad2.x){
            intake.openPollenGate();
        }else{
            intake.closePollenGate();
        }
        if(gamepad2.dpadUpWasReleased()){
            mainRPM += 100;
        }else if(gamepad2.dpadDownWasReleased()){
            mainRPM -= 100;
        }
        if(gamepad2.yWasReleased()){
            flowerDeployed = !flowerDeployed;
        }
        if(flowerDeployed == true){
            intake.deployFlowerRamp();
        }
        else{
            intake.retractFlowerRamp();
        }
        if(gamepad1.yWasReleased()){
            if(turret.getAimState() == ShootingZone.ZoneState.AimingAtHighHive){
                f.setPose(new Pose(56, 132.5, -90));
            }else if(turret.getAimState() == ShootingZone.ZoneState.AimingAtLowHive){
                f.setPose(new Pose(56, 9, 90));
            }
        }
        turret.autoAimTurretNoSOTMBLUE();
        DrivePowers powers = ManualDrive.fieldCentric(gamepad1.left_stick_y, gamepad1.left_stick_x, -gamepad1.right_stick_x, f.pose().heading());
        f.manual(powers);
        f.update();
        //telemetry
        telemetry.addData("main flywheel", turret.getMainFlywheelVelocity());
        telemetry.addData("target", mainRPM);
        telemetry.addData("dist", turret.getDist());
        telemetry.update();
        //setting powers to the flywheels
        turret.setBothFlywheelsEven(turret.getFlywheelSpeedUsingRegression() + mainRPM);
        turret.calculatePowers();
    }
}
