package uk.ac.rhul.example;

import lejos.hardware.motor.EV3LargeRegulatedMotor;
import lejos.hardware.port.MotorPort;
import lejos.robotics.chassis.Wheel;
import lejos.robotics.chassis.WheeledChassis;
import lejos.robotics.navigation.MovePilot;

public class PilotSquare {
    
    final static float WHEEL_DIAMETER = 51; 
    final static float AXLE_LENGTH = 44; 
    final static float ANGULAR_SPEED = 100; 
    final static float LINEAR_SPEED = 70; 

    public static void main(String[] args) {
        EV3LargeRegulatedMotor mL = new EV3LargeRegulatedMotor(MotorPort.A);
        EV3LargeRegulatedMotor mR = new EV3LargeRegulatedMotor(MotorPort.D);

        Wheel wLeft = WheeledChassis.modelWheel(mL, WHEEL_DIAMETER).offset(-AXLE_LENGTH / 2);
        Wheel wRight = WheeledChassis.modelWheel(mR, WHEEL_DIAMETER).offset(AXLE_LENGTH / 2);

        WheeledChassis chassis = new WheeledChassis(new Wheel[]{wRight, wLeft}, WheeledChassis.TYPE_DIFFERENTIAL);
        MovePilot pilot = new MovePilot(chassis);

        pilot.setLinearSpeed(LINEAR_SPEED);
        pilot.setAngularSpeed(ANGULAR_SPEED);

        for (int i = 0; i < 4; i++) {
            pilot.travel(1000); 
            pilot.rotate(90); 
        }

        mL.close();
        mR.close();
    }
}

