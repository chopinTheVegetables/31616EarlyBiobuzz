package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@TeleOp
public class drivetest extends OpMode {
    Follower f;
    @Override
    public void init() {
        f = Constants.create(hardwareMap);
        f.setPose(new Pose(72,72,0));
    }

    @Override
    public void loop() {
        f.manual(-gamepad1.left_stick_y, -gamepad1.left_stick_x, -gamepad1.right_stick_x);
        f.update();
        telemetry.addData("x", f.pose().x());
        telemetry.addData("y", f.pose().y());
        telemetry.addData("heading", Math.toDegrees(f.pose().heading()));
        telemetry.update();

    }
}
