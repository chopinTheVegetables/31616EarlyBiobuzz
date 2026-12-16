package org.firstinspires.ftc.teamcode.teleops;

import static org.firstinspires.ftc.teamcode.utils.RobotConfig.allianceKey;

import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.TurretSubsystem;
import org.firstinspires.ftc.teamcode.utils.RobotConfig;

@TeleOp
public class XanderTeleOp extends OpMode {
    IntakeSubsystem intake;
    TurretSubsystem turret;
    Follower f;
    private double  mainRPM = 0;
    boolean flowerDeployed = false;
    double servoPos = 0;
    @Override
    public void init() {
        //pedro pathing follower
        f = Constants.create(hardwareMap);
        //intake subsystem
        intake = new IntakeSubsystem(hardwareMap);
        //turret subsystem
        turret = new TurretSubsystem(hardwareMap,f, (RobotConfig.Alliance)blackboard.get(allianceKey));
        intake.retractFlowerRamp();
    }
    @Override
    public void loop() {
        //intake controls
        if(gamepad1.right_trigger > 0.1){
            intake.setIntakePower(gamepad1.right_trigger/1.3);
            intake.setTransferPower(gamepad1.right_trigger);
        }else if(gamepad1.left_trigger > 0.15){
            intake.setIntakePower(-gamepad1.left_trigger);
        }else{
            intake.setIntakePower(0);
            intake.setTransferPower(0);
        }
        if(gamepad1.x){
            intake.openPollenGate();
        }else{
            intake.closePollenGate();
        }
        if(gamepad1.yWasReleased()){
            flowerDeployed = !flowerDeployed;
        }
        if(flowerDeployed == true){
            intake.deployFlowerRamp();
        }else{
            intake.retractFlowerRamp();
        }
        if(gamepad1.dpadUpWasReleased()){
            mainRPM += 100;
        }else if(gamepad1.dpadDownWasReleased()){
            mainRPM -= 100;
        }
        turret.autoAimTurretNoSOTMRED();
            ManualDrive.driveOrHold(f, -gamepad1.left_stick_y, -gamepad1.left_stick_x, -gamepad1.right_stick_x);
        f.update();
        //telemetry
        telemetry.addData("angle", turret.calculateAimAngleRED());
        telemetry.addData("state", turret.getAimState());
        telemetry.addData("aim pose", turret.targetPose());
        telemetry.addData("main flywheel", turret.getMainFlywheelVelocity());
        telemetry.addData("target", mainRPM);
        telemetry.addData("dist", turret.getDist());
        telemetry.addData("x", f.pose().x());
        telemetry.addData("y", f.pose().y());
        telemetry.addData("h", Math.toDegrees(f.pose().heading()));




        telemetry.update();
        //setting powers to the flywheels
        turret.setBothFlywheelsEven(turret.getFlywheelSpeedUsingRegression() + mainRPM);
        turret.calculatePowers();
    }
}
