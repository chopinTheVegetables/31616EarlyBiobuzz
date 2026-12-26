package org.firstinspires.ftc.teamcode.tests;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.TurretSubsystem;
import org.firstinspires.ftc.teamcode.utils.RobotConfig;
@Configurable
@TeleOp
public class turrettester extends OpMode {
    TurretSubsystem t;
    IntakeSubsystem i;
    Follower f;
    public static double target = 0;
    @Override
    public void init() {
        f = Constants.create(hardwareMap);
        i = new IntakeSubsystem(hardwareMap);
        t = new TurretSubsystem(hardwareMap,f, RobotConfig.Alliance.RED);
        f.setPose(new Pose(56, 9, Math.toRadians(90)));
    }

    @Override
    public void loop() {
        telemetry.addData("x", f.pose().x());
        telemetry.addData("y", f.pose().y());
        telemetry.addData("h", f.pose().heading());
        telemetry.addData("angle", t.getFieldAngle());
        t.autoAimTurrets();
        f.update();

    }
}
