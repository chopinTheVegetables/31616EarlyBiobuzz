package org.firstinspires.ftc.teamcode.autos;

import static org.firstinspires.ftc.teamcode.utils.RobotConfig.allianceKey;

import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.TurretSubsystem;
import org.firstinspires.ftc.teamcode.utils.RobotConfig;

@Autonomous(name = "BlueTipPark", group = "Autonomous")
public class Blue1TipPark extends LinearOpMode {
    Follower follower;
    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(86, 132.5, -90);
    private final Pose shoot3 = poseFactory.of(131.2095, 47.2008, 180);
    private final Pose shoot3Control1 = poseFactory.of(121.5207, 86.0502, 0);

    public Path park() {
        return Paths.curve(start, shoot3Control1, shoot3).linear(start, shoot3);
    }
    public int autoState = 0;
    ElapsedTime timer;
    IntakeSubsystem intake;
    TurretSubsystem turret;

    @Override
    public void runOpMode() {
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();
        blackboard.put(allianceKey, RobotConfig.Alliance.BLUE);
        turret = new TurretSubsystem(hardwareMap, follower, RobotConfig.Alliance.BLUE);
        intake = new IntakeSubsystem(hardwareMap);
        timer = new ElapsedTime();
        waitForStart();
        intake.closePollenGate();
        turret.setBothFlywheelsEven(2550);
        timer.reset();
        while (opModeIsActive()) {
            follower.update();
            turret.calculatePowers();
            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());
            telemetry.addData("timer", timer.seconds());
            telemetry.addData("state", autoState);
            telemetry.update();

            switch (autoState){
                case 0: //waits to speed up flywheel
                    if(timer.seconds() > 2){
                        intake.openPollenGate();
                        timer.reset();
                        autoState = 1;
                        break;
                    }else{
                        break;
                    }
                case 1://shoots preloaded pollen
                    if(timer.seconds() > 2){
                        timer.reset();
                        autoState = 2;
                        break;
                    }else{
                        intake.setTransferPower(1);
                        break;
                    }
                case 2: //picks up more pollen
                    if(!follower.isBusy() || timer.seconds() > 4){
                        intake.closePollenGate();
                        intake.setIntakePower(1);
                        follower.follow(park());
                        autoState = 3;
                        timer.reset();
                    }
                case 3: //moves to shoot 2
                    if(!follower.isBusy()){
                        intake.stopAll();
                        turret.setBothFlywheelsEven(0);
                        ManualDrive.driveOrHold(follower,0,0,0);
                    }










            }
        }
    }


}
