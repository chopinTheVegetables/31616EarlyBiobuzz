package org.firstinspires.ftc.teamcode.subsystems;

import static org.firstinspires.ftc.teamcode.utils.RobotConfig.lowerBlueHiveAim;
import static org.firstinspires.ftc.teamcode.utils.RobotConfig.lowerBlueRect;
import static org.firstinspires.ftc.teamcode.utils.RobotConfig.lowerRedHiveAim;
import static org.firstinspires.ftc.teamcode.utils.RobotConfig.lowerRedRect;
import static org.firstinspires.ftc.teamcode.utils.RobotConfig.upperBlueHiveAim;
import static org.firstinspires.ftc.teamcode.utils.RobotConfig.upperBlueRect;
import static org.firstinspires.ftc.teamcode.utils.RobotConfig.upperRedHiveAim;
import static org.firstinspires.ftc.teamcode.utils.RobotConfig.upperRedRect;



import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.utils.Rectangle;
import org.firstinspires.ftc.teamcode.utils.RobotConfig;


public class ShootingZone {
    //there is on purpose a 12 inch deadzone, this is to allow for switching better
    public enum ZoneState{
        AimingAtHighHive, AimingAtLowHive,
        AimingAtCenter
    }
    public ZoneState state;
    Follower follower;
    RobotConfig.Alliance alliance;
    Rectangle lowerRect;
    Rectangle upperRect;
    Pose upperHive;
    Pose lowerHive;

    public ShootingZone(Follower follower, RobotConfig.Alliance alliance){
        this.alliance = alliance;
        this.follower = follower;
        if(this.alliance == RobotConfig.Alliance.RED){
            upperRect = upperRedRect;
            lowerRect = lowerRedRect;
            upperHive = upperRedHiveAim;
            lowerHive = lowerRedHiveAim;
        }
        else if(this.alliance == RobotConfig.Alliance.BLUE){
            upperRect = upperBlueRect;
            lowerRect = lowerBlueRect;
            upperHive = upperBlueHiveAim;
            lowerHive = lowerBlueHiveAim;
        }else{//edge case
            upperRect = null;
            lowerRect = null;
        }
    }

    /**
     * compares current robot position to two rectangles to determine which hive to aim at
     * @return the pose to aim at
     */
    public Pose hiveAimingTargetBasedOnZones(){
        Pose currentPose = follower.pose();
        //aim at high hive
        if(currentPose.x() > upperRect.getLowestX() && currentPose.x() < upperRect.getHighestX() &&
            currentPose.y()> upperRect.getLowestY() && currentPose.y() < upperRect.getHighestY()) {
            state = ZoneState.AimingAtHighHive;
            return upperHive;
            //aim at low hive is below
        }else if(currentPose.x() > lowerRect.getLowestX() && currentPose.x() < lowerRect.getHighestX() &&
                 currentPose.y() > lowerRect.getLowestY() && currentPose.y() < lowerRect.getHighestY()) {
            state = ZoneState.AimingAtLowHive;
            return lowerHive;

        }//if not in the zone do nothing
        else{
            state = ZoneState.AimingAtCenter;
            return new Pose(72,72);
        }
    }
    public ZoneState getTarget(){
        return state;
    }
    public Pose getTargetPose(){
        if(getTarget() ==ZoneState.AimingAtHighHive){
            return  upperHive;
        }
        if(getTarget() ==ZoneState.AimingAtLowHive){
            return  lowerHive;
        }else{
            return new Pose(72,72);
        }
    }


}
