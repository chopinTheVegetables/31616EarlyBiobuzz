package org.firstinspires.ftc.teamcode.autos;

import static org.firstinspires.ftc.teamcode.utils.RobotConfig.allianceKey;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.interpolator.Interpolator;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.pedropathing.follower.Follower;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.TurretSubsystem;
import org.firstinspires.ftc.teamcode.utils.RobotConfig;

@Autonomous
public class Blue2TipNoTurret extends OpMode {
    private final PoseFactory poseFactory = PoseFactory.degrees().mirrorY(70.75).mirrorX(70.75);
    private final Pose start = poseFactory.of(56, 9, 180);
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
    private final Pose shoot3 = poseFactory.of(42, 132, -51);
    private final Pose shoot3Control1 = poseFactory.of(44.1926, 88.2528, 0);
    private final Pose parkStart = poseFactory.of(42, 132, 0);
    private final Pose park = poseFactory.of(9.3339, 118.7014, 0);
    private final Pose parkControl1 = poseFactory.of(18.8645, 131.5135, 0);

    public Path cornerIntake() {
        return Paths.line(start, cornerIntake).constant(cornerIntake)
                .with(
                        Constants.foresightConfig.maxPathSpeed.at(0.6)
                );
    }

    public Path driveToShoot2() {
        return Paths.line(cornerIntake, driveToShoot2).heading(Interpolator.piecewise().until(0.0405, Interpolator.constant(driveToShoot2Segment1Heading)).until(0.6925, Interpolator.tangent).until(1, Interpolator.linear(driveToShoot2Segment3Start, driveToShoot2Segment3End)));
    }

    public Path flowerIntake() {
        return Paths.curve(driveToShoot2, flowerIntakeControl1, flowerIntake).tangent()
                .with(
                        Constants.foresightConfig.maxPathSpeed.at(0.4)
                );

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
        f.setPose(start);
        turret = new TurretSubsystem(hardwareMap, f, RobotConfig.Alliance.BLUE); //TODO change this based on allaince
        blackboard.put(allianceKey, RobotConfig.Alliance.BLUE);
        intake = new IntakeSubsystem(hardwareMap);
        timer = new ElapsedTime();
        turret.autoAimTurretNoSOTMRED();
        //set up for success
        intake.closePollenGate();
        intake.retractFlowerRamp();
        turret.setBothFlywheelsEven(2550);
    }
    @Override
    public void start(){
        timer.reset();
    }

    @Override
    public void loop() {
        switch (autoState){
            case 0: //wait for flywheel to speed up
                if(timer.seconds() > 1){
                    //opens everything to prepare to shoot right away when hitting state 1
                    intake.openPollenGate();
                    timer.reset();
                    autoState = 1;
                    break;
                }
                else{
                    break;
                }
            case 1: //fires the preloaded pollen
                if(timer.seconds() > 2){
                    //prepares for intaking from the corner
                    intake.closePollenGate();
                    intake.setTransferPower(1);
                    intake.setIntakePower(1);

                    //set new follower target
                    f.follow(cornerIntake());

                    //sets new state
                    timer.reset();
                    autoState = 2;
                    break;
                }else{
                    //shoots when the timer is less than 2 secs
                    intake.setTransferPower(1);
                    break;
                }
            case 2: //intakes pollen and sets follower to move to the other side of the hive
                if(f.atParametricEnd() || timer.seconds() > 3){
                    //reduce intake speed to draw less current
                    turret.setBothFlywheelsEven(2500);
                    intake.setTransferPower(0.3);
                    intake.setIntakePower(1);
                    //start moving to other side of hive
                    f.follow(driveToShoot2());

                    //reset and move on
                    timer.reset();
                    autoState = 3;
                    break;
                }else{
                    break;
                }
            case 3: //prepares to shoot next 4 pollen
                if(f.atParametricEnd() && timer.seconds() > 5){
                    intake.stopAll();
                    intake.openPollenGate();

                    //lowers flower intake to intake pollen for later
                    intake.deployFlowerRamp();
                    //reset and move on
                    timer.reset();
                    autoState = 4;
                    break;
                }else{
                    break;
                }
            case 4: //shoots second round of pollen & start moving towards
                if(timer.seconds() < 2){
                    turret.setBothFlywheelsEven(2600);
                    //shoot while under 2 seconds timer.
                    intake.setTransferPower(1);
                    intake.setIntakePower(1);
                    break;
                }else{
                    intake.closePollenGate();
                    //go to intake from flower
                    f.follow(flowerIntake());
                    //reset stuff
                    timer.reset();
                    autoState = 5;
                    break;
                }
            case 5:// flower intake with the robot (intake deployed in state 3)
                if(f.atParametricEnd() && timer.seconds() > 6){
                    //just follows path, lets intake continue running
                    f.follow(shoot3());

                    timer.reset();
                    autoState = 6;
                    break;
                }else{
                    break;
                }
            case 6: //prepares to shoot last round of pollen
                if(f.atParametricEnd() && timer.seconds() > 3){
                    intake.openPollenGate();

                    //resets for last firing
                    timer.reset();
                    autoState = 7;
                    break;

                }else{
                    break;
                }
            case 7: //fires last round
                if(timer.seconds() < 2){
                    //while timer isnt running out fire balls
                    intake.setIntakePower(1);
                    intake.setTransferPower(1);
                    break;
                }else{
                    //when timer is done follow the path to park
                    intake.retractFlowerRamp();
                    f.follow(park());
                    autoState = 8;
                    break;
                }
            case 8:
                if(f.atParametricEnd()){
                    terminateOpModeNow();
                }
        }


        //stuff to run every time
        f.update();
        turret.calculatePowers();
        turret.autoAimTurretNoSOTMBLUE();

    }
}
