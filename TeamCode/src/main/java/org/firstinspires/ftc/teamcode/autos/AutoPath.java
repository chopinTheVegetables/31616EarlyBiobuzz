package org.firstinspires.ftc.teamcode.autos;

import static com.pedropathing.api.Paths.*;
import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.pedropathing.paths.interpolator.Interpolator;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.TurretSubsystem;
import org.firstinspires.ftc.teamcode.utils.RobotConfig;

@Autonomous(name = "AutoPath", group = "Autonomous")
public class AutoPath extends LinearOpMode {
    Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(56, 9, 90);
    private final Pose pickup1 = poseFactory.of(11.101, 8.5791, -179.4629);
    private final Pose moveToShoot2 = poseFactory.of(58.6488, 126.1199, -90);
    private final Pose moveToShoot2Control1 = poseFactory.of(17.7337, 102.208, 0);
    private final Pose moveToShoot2Segment1Heading = poseFactory.of(58.6488, 126.1199, 180);
    private final Pose moveToShoot2Segment3Start = poseFactory.of(58.6488, 126.1199, 63.2618);
    private final Pose moveToShoot2Segment3End = poseFactory.of(58.6488, 126.1199, -90);
    private final Pose flowerIntake1 = poseFactory.of(47.5502, 126.2549, 90);
    private final Pose flowerIntake1Control1 = poseFactory.of(51.3615, 102.2994, 0);
    private final Pose shoot3Start = poseFactory.of(47.5502, 126.2549, 90);
    private final Pose shoot3 = poseFactory.of(31.2241, 129.2814, -53);
    private final Pose shoot3Control1 = poseFactory.of(44.1988, 120.5508, 0);
    private final Pose park = poseFactory.of(9, 120.6051, 0);

    public Path pickup1() {
        return Paths.line(start, pickup1).tangent()
        .with(
                Constants.foresightConfig.maxPathSpeed.at(0.5)
        );
    }

    public Path moveToShoot2() {
        return Paths.curve(pickup1, moveToShoot2Control1, moveToShoot2).heading(Interpolator.piecewise().until(0.1127, Interpolator.constant(moveToShoot2Segment1Heading)).until(0.6717, Interpolator.tangent).until(1, Interpolator.linear(moveToShoot2Segment3Start, moveToShoot2Segment3End)));
    }

    public Path flowerIntake1() {
        return Paths.curve(moveToShoot2, flowerIntake1Control1, flowerIntake1).constant(flowerIntake1)
                .with(
                        Constants.foresightConfig.maxPathSpeed.at(0.5)
                );
    }

    public Path shoot3() {
        return Paths.curve(shoot3Start, shoot3Control1, shoot3).linear(shoot3Start, shoot3);
    }

    public Path park() {
        return Paths.line(shoot3, park).constant(park);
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

        turret = new TurretSubsystem(hardwareMap, follower, RobotConfig.Alliance.RED);
        intake = new IntakeSubsystem(hardwareMap);
        timer = new ElapsedTime();
        waitForStart();
        intake.closePollenGate();
        turret.setBothFlywheelsEven(2800);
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
                        autoState = 2;
                        break;
                    }else{
                        intake.setTransferPower(1);
                        break;
                    }
                case 2: //mpicks up more pollen
                    if(!follower.isBusy()){
                        intake.closePollenGate();
                        intake.setIntakePower(1);
                        follower.follow(pickup1());
                        autoState = 3;
                        timer.reset();
                    }
                case 3: //movres to shoot 2
                    if(!follower.isBusy() && timer.seconds() >5){
                        follower.follow(moveToShoot2());
                        intake.stopAll();
                        autoState = 4;
                    }
                case 4: //prepares for second shoot
                    if(!follower.isBusy()){
                        timer.reset();
                        intake.openPollenGate();
                        autoState = 5;
                        break;
                    }
                case 5:
                    if(timer.seconds() >2){
                        intake.closePollenGate();
                        autoState = 6;
                        break;
                    }else{
                        intake.setTransferPower(1);

                    }








            }
        }
    }


}
