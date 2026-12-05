package org.firstinspires.ftc.teamcode.tests;

import com.bylazar.configurables.annotations.Configurable;
import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.TurretSubsystem;
import org.firstinspires.ftc.teamcode.utils.RobotConfig;
@Configurable
@TeleOp
public class flywheeltest extends OpMode {
    Follower f;
    TurretSubsystem turret;
    public static int targetspeed = 0;
    @Override
    public void init() {
        f = Constants.create(hardwareMap);
        turret = new TurretSubsystem(hardwareMap, f, RobotConfig.Alliance.RED);

    }

    @Override
    public void loop() {
        turret.setBothFlywheelsEven(targetspeed);
        turret.calculatePowers();
        telemetry.addData("speed", turret.getMainFlywheelVelocity());
        telemetry.update();
    }
}
