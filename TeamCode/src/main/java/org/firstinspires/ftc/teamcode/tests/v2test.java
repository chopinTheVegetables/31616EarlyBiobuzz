package org.firstinspires.ftc.teamcode.tests;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;

@TeleOp
public class v2test extends OpMode {
    DcMotor shooter;
    DcMotor intake1;
    DcMotor intake2;
    int reverser = -1;
    double shooterPow = 0;
    @Override
    public void init() {
        shooter = hardwareMap.get(DcMotor.class, "s");
        intake1 = hardwareMap.get(DcMotor.class, "i1");
        intake2 = hardwareMap.get(DcMotor.class, "i2");
    }

    @Override
    public void loop() {
        if(gamepad1.right_trigger > 0){
            intake1.setPower(gamepad1.right_trigger*reverser);
        }else{
            intake1.setPower(0);
        }
        if(gamepad1.left_trigger > 0){
            intake2.setPower(gamepad1.left_trigger *reverser);
        }else{
            intake2.setPower(0);
        }
        if(gamepad1.aWasReleased()){
            reverser/= -1;
        }
        if(gamepad1.dpadUpWasReleased()){
            shooterPow += 0.025;
        }if(gamepad1.dpadDownWasReleased()){
            shooterPow -= 0.025;
        }
        shooter.setPower(shooterPow);
        telemetry.addData("shooterpow", shooterPow);
        telemetry.update();



    }
}
