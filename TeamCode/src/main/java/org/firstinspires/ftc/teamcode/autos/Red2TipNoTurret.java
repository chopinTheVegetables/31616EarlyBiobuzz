package org.firstinspires.ftc.teamcode.autos;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.interpolator.Interpolator;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.TurretSubsystem;
import org.firstinspires.ftc.teamcode.utils.RobotConfig;


public class Red2TipNoTurret extends OpMode {
    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(56, 9, 90);
    private final Pose cornerIntake = poseFactory.of(9, 9, 180);
    private final Pose cornerIntakeSegment1Start = poseFactory.of(9, 9, 90);
    private final Pose cornerIntakeSegment1End = poseFactory.of(9, 9, 180);
    private final Pose driveToShoot2 = poseFactory.of(33.2307, 128.1167, -55);
    private final Pose driveToShoot2Segment1Heading = poseFactory.of(33.2307, 128.1167, 180);
    private final Pose driveToShoot2Segment3Start = poseFactory.of(33.2307, 128.1167, 78.5018);
    private final Pose driveToShoot2Segment3End = poseFactory.of(33.2307, 128.1167, -55);
    private final Pose flowerIntake = poseFactory.of(47.2879, 129.9869, 90.7782);
    private final Pose flowerIntakeControl1 = poseFactory.of(47.7903, 93.001, 0);
    private final Pose shoot3Start = poseFactory.of(47.2879, 129.9869, 90);
    private final Pose shoot3 = poseFactory.of(32.9339, 128.489, -51);
    private final Pose shoot3Control1 = poseFactory.of(44.1926, 88.2528, 0);
    private final Pose parkStart = poseFactory.of(32.9339, 128.489, 0);
    private final Pose park = poseFactory.of(9.3339, 118.7014, 0);
    private final Pose parkControl1 = poseFactory.of(18.8645, 131.5135, 0);

    public Path cornerIntake() {
        return Paths.line(start, cornerIntake).heading(Interpolator.piecewise().until(0.8571, Interpolator.linear(cornerIntakeSegment1Start, cornerIntakeSegment1End)).until(1, Interpolator.tangent));
    }

    public Path driveToShoot2() {
        return Paths.line(cornerIntake, driveToShoot2).heading(Interpolator.piecewise().until(0.0405, Interpolator.constant(driveToShoot2Segment1Heading)).until(0.6925, Interpolator.tangent).until(1, Interpolator.linear(driveToShoot2Segment3Start, driveToShoot2Segment3End)));
    }

    public Path flowerIntake() {
        return Paths.curve(driveToShoot2, flowerIntakeControl1, flowerIntake).tangent();
    }

    public Path shoot3() {
        return Paths.curve(shoot3Start, shoot3Control1, shoot3).linear(shoot3Start, shoot3);
    }

    public Path park() {
        return Paths.curve(parkStart, parkControl1, park).linear(parkStart, park);
    }
    int autoState = 0;
    TurretSubsystem turret;
    IntakeSubsystem intake;
    ElapsedTime timer;
    Follower f;


    @Override
    public void init() {
        f = Constants.create(hardwareMap);
        turret = new TurretSubsystem(hardwareMap, f, RobotConfig.Alliance.RED); //TODO change this based on allaince
        intake.
    }

    @Override
    public void loop() {

    }
}
