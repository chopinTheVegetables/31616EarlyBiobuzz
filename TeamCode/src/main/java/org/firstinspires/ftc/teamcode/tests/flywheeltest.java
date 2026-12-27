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
public class flywheeltest extends OpMode {
    Follower f;
    TurretSubsystem turret;
    IntakeSubsystem i;
    public static int targetspeed = 0;
    public static int targetspeed2 = 0;

    @Override
    public void init() {
        f = Constants.create(hardwareMap);
        turret = new TurretSubsystem(hardwareMap, f, RobotConfig.Alliance.RED);
        i = new IntakeSubsystem(hardwareMap);

    }

    @Override
    public void loop() {
        turret.setPollenFlywheel(targetspeed);
        turret.setNectarFlywheel(targetspeed2);
        if(gamepad1.x){
            i.openPollenGate();
        }else{
            i.closePollenGate();
        }
        if(gamepad1.right_trigger > 0.1){
            i.setIntakePower(gamepad1.right_trigger/1.25);
            i.setTransferPower(gamepad1.right_trigger);
        }else if(gamepad1.left_trigger > 0.15){
            i.setIntakePower(-gamepad1.left_trigger);
        }else{
            i.setIntakePower(0);
            i.setTransferPower(0);
        }
        turret.calculatePowers();
        telemetry.addData("speed", turret.getPollenFlywheelVelocity());
        telemetry.addData("speed2", turret.getNectarFlywheelVelocity());

        telemetry.update();
    }
}
