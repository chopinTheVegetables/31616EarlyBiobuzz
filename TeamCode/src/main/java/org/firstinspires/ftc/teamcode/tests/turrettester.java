package org.firstinspires.ftc.teamcode.tests;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.follower.Follower;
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
    public static double target = 0.5;
    @Override
    public void init() {
        f = Constants.create(hardwareMap);
        i = new IntakeSubsystem(hardwareMap);
        t = new TurretSubsystem(hardwareMap,f, RobotConfig.Alliance.RED);
    }

    @Override
    public void loop() {
        t.manualAngleSet(target);

    }
}
