import lejos.hardware.motor.BaseRegulatedMotor;
import lejos.hardware.motor.EV3LargeRegulatedMotor;
import lejos.hardware.port.MotorPort;
import lejos.robotics.chassis.Chassis;
import lejos.robotics.chassis.Wheel;
import lejos.robotics.chassis.WheeledChassis;
import lejos.robotics.navigation.MovePilot;
import lejos.robotics.navigation.Pose;
import lejos.robotics.localization.PoseProvider;
import lejos.robotics.localization.OdometryPoseProvider;
import lejos.robotics.navigation.Navigator;
import lejos.robotics.pathfinding.Path;
import lejos.robotics.navigation.Waypoint;

public class NavigatorSquare {
    public static void main(String[] args) {
        
	BaseRegulatedMotor mL = new EV3LargeRegulatedMotor(MotorPort.A);
        Wheel wL = WheeledChassis.modelWheel(mL, 60).offset(-29);
        
	BaseRegulatedMotor mR = new EV3LargeRegulatedMotor(MotorPort.D);
        Wheel wR = WheeledChassis.modelWheel(mR, 60).offset(29);
        
	Wheel[] wheels = new Wheel[] {wR, wL};
        
	Chassis chassis = new WheeledChassis(wheels, WheeledChassis.TYPE_DIFFERENTIAL);
        
	MovePilot pilot = new MovePilot(chassis);

        PoseProvider poseProvider = new OdometryPoseProvider(pilot);

        Navigator navigator = new Navigator(pilot, poseProvider);

        pilot.setLinearSpeed(100);
        pilot.setAngularSpeed(45);

        Path squarePath = new Path();
        
	squarePath.add(new Waypoint(100, 0));    
        squarePath.add(new Waypoint(100, 100));  
        squarePath.add(new Waypoint(0, 100));    
        squarePath.add(new Waypoint(0, 0));      

        navigator.followPath(squarePath);

        while (navigator.isMoving()) {
        }

        Pose finalPose = poseProvider.getPose();
        System.out.println("Final Pose: " + finalPose);
    }
}

