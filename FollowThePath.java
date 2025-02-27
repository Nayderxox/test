package uk.ac.rhul.example;

import lejos.robotics.RegulatedMotor;
import lejos.robotics.localization.OdometryPoseProvider;
import lejos.robotics.navigation.*;
import lejos.robotics.mapping.LineMap;
import lejos.robotics.pathfinding.*;
import lejos.robotics.subsumption.Arbitrator;
import lejos.hardware.motor.EV3LargeRegulatedMotor;
import lejos.hardware.port.MotorPort;
import lejos.robotics.chassis.Chassis;
import lejos.robotics.chassis.Wheel;
import lejos.robotics.chassis.WheeledChassis;
import lejos.robotics.geometry.Line;
import lejos.robotics.geometry.Rectangle;
import java.util.ArrayList;
import lejos.hardware.lcd.LCD;

public class FollowThePath {

    private static final float WHEEL_DIAMETER = 51.0f;
    private static final float AXLE_LENGTH = 44.0f; 
    private static final float LINEAR_SPEED = 70.0f; 
    private static final float ANGULAR_SPEED = 100.0f;
    
    public static void main(String[] args) {

        RegulatedMotor mLeft = new EV3LargeRegulatedMotor(MotorPort.A);
        RegulatedMotor mRight = new EV3LargeRegulatedMotor(MotorPort.D);
 
        Wheel wheelL = WheeledChassis.modelWheel(mLeft, WHEEL_DIAMETER).offset(-AXLE_LENGTH / 2);
        Wheel wheelR = WheeledChassis.modelWheel(mRight, WHEEL_DIAMETER).offset(AXLE_LENGTH / 2);

        Chassis chassis = new WheeledChassis(new Wheel[]{wheelR, wheelL}, WheeledChassis.TYPE_DIFFERENTIAL);

        MovePilot pilot = new MovePilot(chassis);
 
        pilot.setLinearSpeed(LINEAR_SPEED);
        pilot.setAngularSpeed(ANGULAR_SPEED);
 
        OdometryPoseProvider poseProvider = new OdometryPoseProvider(pilot);
        Navigator navigator = new Navigator(pilot, poseProvider);
 
        Line[] obstacles = new Line[4];

        obstacles[0] = new Line(200, 150, 300, 150); 
        obstacles[1] = new Line(300, 150, 300, 250); 
        obstacles[2] = new Line(200, 250, 300, 250); 
        obstacles[3] = new Line(200, 150, 200, 250); 
 
        Rectangle boundary = new Rectangle(0, 0, 1000, 1000);
 

        LineMap lineMap = new LineMap(obstacles,boundary);
	
	PathFinder pathFinder = new ShortestPathFinder(lineMap);
 
        Pose startPose = poseProvider.getPose();

        Waypoint goal = new Waypoint(800.0,800.0,90.0); 
 

	try {
	LCD.drawString("Running",0,0);	
        Path path = pathFinder.findRoute(startPose,goal);
	navigator.followPath(path);
	navigator.waitForStop();

	}

	catch (DestinationUnreachableException e) {
	LCD.drawString("Goal unreachable",0,0);

	}
 

    }

    }


 
