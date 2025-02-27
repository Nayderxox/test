package uk.ac.rhul.example;

import lejos.hardware.Battery;
import lejos.hardware.Button;
import lejos.hardware.lcd.LCD;

import lejos.hardware.port.MotorPort;
import lejos.hardware.port.SensorPort;

import lejos.hardware.motor.BaseRegulatedMotor;
import lejos.hardware.motor.EV3LargeRegulatedMotor;

import lejos.hardware.sensor.EV3ColorSensor;
import lejos.hardware.sensor.EV3UltrasonicSensor;
import lejos.robotics.SampleProvider;

import lejos.robotics.subsumption.Arbitrator;
import lejos.robotics.subsumption.Behavior;

import lejos.utility.Delay;

import lejos.hardware.Sound;
import lejos.remote.nxt.NXTCommConnector;
import lejos.remote.nxt.NXTConnection;
import lejos.hardware.Bluetooth;
import lejos.remote.nxt.BTConnector;
import lejos.robotics.subsumption.Behavior;
import java.io.DataInputStream;
import java.io.IOException;

import lejos.robotics.chassis.Wheel;
import lejos.robotics.chassis.WheeledChassis;
import lejos.robotics.navigation.MovePilot;


public class Driver {
    // Shared state for speed tracking
    public enum SpeedState { FAST, SLOW }
    public static SpeedState currentSpeedState = SpeedState.FAST;
 	final static float WHEEL_DIAMETER = 51;
    	final static float AXLE_LENGTH = 44;
    	final static float ANGULAR_SPEED = 100;
    	final static float LINEAR_SPEED = 70;

    public static void main(String[] args) {
        // Initialize motors and sensors
        EV3UltrasonicSensor us = new EV3UltrasonicSensor(SensorPort.S3);
        EV3ColorSensor colorSensor = new EV3ColorSensor(SensorPort.S1);
	
	EV3LargeRegulatedMotor mL = new EV3LargeRegulatedMotor(MotorPort.A);
        EV3LargeRegulatedMotor mR = new EV3LargeRegulatedMotor(MotorPort.D);

        Wheel wLeft = WheeledChassis.modelWheel(mL, WHEEL_DIAMETER).offset(-AXLE_LENGTH / 2);
        Wheel wRight = WheeledChassis.modelWheel(mR, WHEEL_DIAMETER).offset(AXLE_LENGTH / 2);

        WheeledChassis chassis = new WheeledChassis(new Wheel[]{wRight, wLeft}, WheeledChassis.TYPE_DIFFERENTIAL);
        MovePilot pilot = new MovePilot(chassis);

        pilot.setLinearSpeed(LINEAR_SPEED);
        pilot.setAngularSpeed(ANGULAR_SPEED);	

        // Create behaviors in priority order (lowest to highest)
        Behavior[] behaviourList = {
            new Trundle(pilot),
            new Backup(us, pilot),
            new Dark(colorSensor, pilot),
            new Light(colorSensor, pilot),
            //new BluetoothBehavior(),
            new BatteryLow(),
            new EmergencyStop(pilot),
            new Calibrate(colorSensor)
        };
 
       Arbitrator arbitrator = new Arbitrator(behaviourList);
       arbitrator.go();
    }
 
    // Helper method for distance conversion
    public static int cmToDegrees(float cm) {
        return (int) ((cm * 360) / (Math.PI * WHEEL_DIAMETER));
    }
}


class Calibrate implements Behavior {
	private EV3ColorSensor colorSensor;
	private boolean bootup = true;
	private boolean suppressed = false;

	public Calibrate(EV3ColorSensor colorSensor) {
	this.colorSensor = colorSensor;
	}

	public boolean takeControl() {
	return bootup;
	}

	public void suppress() {
	suppressed = false;
	}

	public void action() {
	bootup = false;

	// Get the red mode sample provider
        SampleProvider redMode = colorSensor.getRedMode();
        // Calibrate the sensor to find the light levels for black and white
        float[] samples = new float[redMode.sampleSize()];
        float minLight = 1.0f;  // Initialize to maximum possible value
        float maxLight = 0.0f;  // Initialize to minimum possible value

        LCD.drawString("Calibrating...", 1, 1);
        LCD.drawString("Place sensor on black", 1, 2);
        Button.ENTER.waitForPressAndRelease();
        redMode.fetchSample(samples, 0);
        minLight = samples[0];

        LCD.drawString("Place sensor on white", 1, 3);
        Button.ENTER.waitForPressAndRelease();
        redMode.fetchSample(samples, 0);
        maxLight = samples[0];

        // Calculate the average light level
        float LIGHT_AVERAGE = (minLight + maxLight) / 2.0f;

        LCD.clear();
        LCD.drawString("LIGHT_AVERAGE: " + LIGHT_AVERAGE, 1, 1);
        LCD.drawString("Press ENTER to start", 1, 2);
        Button.ENTER.waitForPressAndRelease();
	LCD.clear();

	}
}



class EmergencyStop implements Behavior {
	private boolean suppressed = false;
	private MovePilot pilot;
	public EmergencyStop(MovePilot pilot) {
		this.pilot = pilot;
	}

	public boolean takeControl() {
		return Button.ENTER.isDown();
	}
	public void action() {
	Thread.yield(); 
	}

	public void suppress() {
	suppressed = true;	
	}
}

class Backup implements Behavior {
    private EV3UltrasonicSensor us;
    private MovePilot pilot;
    private float[] sample = new float[1];
    private boolean suppressed = false; 
    public Backup(EV3UltrasonicSensor us, MovePilot pilot) {
        this.us = us;
	this.pilot = pilot;
    }
 
    public boolean takeControl() {
        us.getDistanceMode().fetchSample(sample, 0);
        return sample[0] < 0.2;
    }
 
    public void action() {
        // Back up 20cm using distance calculation
        int degrees = Driver.cmToDegrees(20);
       	pilot.travel(-20); 
       
        // Random turn
        if (Math.random() < 0.5) {
            pilot.rotate(90);
        } else {
            pilot.rotate(-90);
        }
    }
 
    public void suppress() {
    suppressed = true;
    }
}
 
 
class BatteryLow implements Behavior {
    private boolean suppressed = false;
 
    public boolean takeControl() {
        return Battery.getVoltage() < 7.0;
    }
 
    public void action() {
        suppressed = false;
        while (!suppressed) {
            LCD.clear();
            LCD.drawString("BATTERY LOW!", 0, 0);
            LCD.drawString(String.format("%.1fV", Battery.getVoltage()), 0, 1);
            Sound.beep();
            Delay.msDelay(1000);
        }
        LCD.clear();
    }
 
    public void suppress() {
        suppressed = true;
    }
}
class Trundle implements Behavior {
	private MovePilot pilot;
	private boolean suppressed = false;


	public Trundle(MovePilot pilot) {
		this.pilot = pilot;
	}


        public void action () {
        
	pilot.forward();
	}

        public boolean takeControl() {
                return true;
        
	}
	public void suppress() {

		suppressed = true;
	}


	}

class Dark implements Behavior {
	private MovePilot pilot;
	private EV3ColorSensor colorSensor;
	private boolean suppressed = false;

	public Dark(EV3ColorSensor colorSensor,MovePilot pilot) {
		this.colorSensor = colorSensor;
		this.pilot = pilot;
	}

        public void action () {
		double speed;
		speed = pilot.getLinearSpeed();
		speed = speed - 5;
		pilot.setLinearSpeed(speed);
	}

	public boolean takeControl () {
		double speed = pilot.getLinearSpeed();
		SampleProvider redMode = colorSensor.getRedMode();
                float[] samples = new float[redMode.sampleSize()];
                redMode.fetchSample(samples,0);

                float light = 0.0f;
                light = samples[0];
                
		return ((light < 0.5f) && (speed>95));
	}


	public void suppress() {
		suppressed = true;
	}
}

class Light implements Behavior {

	private MovePilot pilot;
	private EV3ColorSensor colorSensor;
	private boolean suppressed = false;

	public Light(EV3ColorSensor colorSensor,MovePilot pilot) {
		this.colorSensor = colorSensor;
		this.pilot = pilot;
	}

        public void action () {

		double speed;
		speed = pilot.getLinearSpeed();
		speed = speed + 5;
		pilot.setLinearSpeed(speed);


        }
	
	public boolean takeControl() {
		double speed = pilot.getLinearSpeed();
		SampleProvider redMode = colorSensor.getRedMode();
                float[] samples = new float[redMode.sampleSize()];
                redMode.fetchSample(samples,0);

                float light = 0.0f;
                light = samples[0];

	return ((light < 0.5f)&&(speed>45));
		}

	public void suppress() {
		suppressed = true;
	}

}

class BluetoothBehavior implements Behavior {
    private boolean suppressed = false;
    private boolean messageReceived = false;
    private String lastMessage = "";
    BTConnector connector = new BTConnector();
    NXTConnection connection = connector.waitForConnection(0, NXTConnection.RAW);
    private DataInputStream dis = connection.openDataInputStream();
    @Override
    public boolean takeControl() {

	if (connection != null) {
            new Thread(new Runnable() {
                public void run() {
                    while (true) {
                        try {
                            lastMessage = dis.readUTF(); // Read message
                            messageReceived = true;
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                }
            }).start();
        }    
        return messageReceived; // Activate when a message is received
    }

    @Override
    public void action() {
        suppressed = false;
        LCD.clear();
        LCD.drawString("BT Msg: " + lastMessage, 2, 3);
        try {
            Thread.sleep(2000); // Display message for 2 seconds
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        messageReceived = false; // wReset flag
    }

    @Override
    public void suppress() {
        suppressed = true;
    }

}
