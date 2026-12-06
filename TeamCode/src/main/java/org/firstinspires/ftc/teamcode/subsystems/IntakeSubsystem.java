package org.firstinspires.ftc.teamcode.subsystems;

import static org.firstinspires.ftc.teamcode.utils.RobotConfig.flowerRampDeployVal;
import static org.firstinspires.ftc.teamcode.utils.RobotConfig.flowerRampName;
import static org.firstinspires.ftc.teamcode.utils.RobotConfig.flowerRampRetractVal;
import static org.firstinspires.ftc.teamcode.utils.RobotConfig.intakeMotorEncoderRes;
import static org.firstinspires.ftc.teamcode.utils.RobotConfig.intakeName;
import static org.firstinspires.ftc.teamcode.utils.RobotConfig.nectarGateCloseVal;
import static org.firstinspires.ftc.teamcode.utils.RobotConfig.nectarGateOpenVal;
import static org.firstinspires.ftc.teamcode.utils.RobotConfig.nectarGateServoName;
import static org.firstinspires.ftc.teamcode.utils.RobotConfig.pollenGateCloseVal;
import static org.firstinspires.ftc.teamcode.utils.RobotConfig.pollenGateOpenVal;
import static org.firstinspires.ftc.teamcode.utils.RobotConfig.pollenGateServoName;
import static org.firstinspires.ftc.teamcode.utils.RobotConfig.transferName;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;


public class IntakeSubsystem {
    ///PLUG ENCODER INTO RIGHT PORT
    DcMotorEx intake;
    DcMotorEx transfer;
    Servo pollenGateServo;
    Servo nectarGateServo;
    Servo flowerRamp;

    public IntakeSubsystem(HardwareMap hardwareMap){
        intake = hardwareMap.get(DcMotorEx.class, intakeName);
        transfer = hardwareMap.get(DcMotorEx.class, transferName);
        intake.setDirection(DcMotorSimple.Direction.REVERSE);
        transfer.setDirection(DcMotorSimple.Direction.REVERSE);
        pollenGateServo = hardwareMap.get(Servo.class, pollenGateServoName);
        flowerRamp = hardwareMap.get(Servo.class, flowerRampName);
        //nectarGateServo = hardwareMap.get(Servo.class, nectarGateServoName);
        pollenGateServo.setPosition(pollenGateCloseVal);
    }

    /**
     * sets the intake to a specified power
     * @param power is the power (-1 to 1)
     */
    public void setIntakePower(double power){
        intake.setPower(power);
    }
    /**
     * sets the transfer to a specified power
     * @param power is the power (-1 to 1)
     */
    public void setTransferPower(double power){
        transfer.setPower(power);
    }

    /**
     * stops all intake components
     */
    public void stopAll(){
        intake.setPower(0);
        transfer.setPower(0);
    }

    /**
     * closes the nectar servo gate
     */
    public void closeNectarGate(){
        nectarGateServo.setPosition(nectarGateCloseVal);
    }

    /**
     * opens the nectar servo gate
     */
    public void openNectarGate(){
        nectarGateServo.setPosition(nectarGateOpenVal);
    }
    /**
     * closes the pollen servo gate
     */
    public void closePollenGate(){
        pollenGateServo.setPosition(pollenGateCloseVal);
    }

    /**
     * opens the pollen servo gate
     */
    public void openPollenGate(){
        pollenGateServo.setPosition(pollenGateOpenVal);
    }

    /**
     * moves the flower ramp down to the ground
     */
    public void deployFlowerRamp(){
        flowerRamp.setPosition(flowerRampDeployVal);
    }
    /**
     * moves the flower ramp up away from the ground
     */
    public void retractFlowerRamp(){
        flowerRamp.setPosition(flowerRampRetractVal);
    }



}
