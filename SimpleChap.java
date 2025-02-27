package uk.ac.rhul.example;

import lejos.hardware.port.SensorPort;
import lejos.robotics.SampleProvider;
import lejos.hardware.sensor.SensorMode;

import lejos.hardware.sensor.NXTSoundSensor;

import lejos.hardware.sensor.EV3UltrasonicSensor;

import lejos.hardware.lcd.LCD;
import lejos.hardware.port.MotorPort;
import lejos.hardware.motor.BaseRegulatedMotor;
import lejos.hardware.motor.EV3LargeRegulatedMotor;
import lejos.utility.Delay;


public class SimpleChap implements SampleProvider {
  private final float threshold;
  private final int timeGap;
  private final SampleProvider ss; 
  private long lastHeard;   
  final static int TURN_RIGHT = 300;

  SimpleChap(SensorMode soundMode, float level, int gap) {
    timeGap = gap; ss = soundMode; threshold = level;
    if (!soundMode.getName().startsWith("Sound")) {
      throw new IllegalArgumentException ("A Clap filter can only filter sound sensors");
    }
    lastHeard = -2 * timeGap ;
  }
  public void fetchSample(float level [], int index) {
    level [index] = 0.0f; 
    long now = System.currentTimeMillis();
    if ( now - lastHeard > timeGap) {
      ss.fetchSample (level , index);
      if (level[index] >= threshold) {
        level[index] = 1.0f; 
        lastHeard = now;
      } else {
        level[index] = 0.0f; 
      }
    }
  }
  public int sampleSize() {
    return 1;
  }


public static void main(String[] args) {
    
    BaseRegulatedMotor mLeft = new EV3LargeRegulatedMotor(MotorPort.A);
    BaseRegulatedMotor mRight = new EV3LargeRegulatedMotor(MotorPort.B);

    mLeft.setSpeed(720);
    mRight.setSpeed(720);
	

    NXTSoundSensor ss = new NXTSoundSensor(SensorPort.S1);  
    SampleProvider sound = ss.getDBAMode(); 
    

    EV3UltrasonicSensor us = new EV3UltrasonicSensor(SensorPort.S3);
    SampleProvider distance = us.getDistanceMode();


    int x = 0;
    int y = 0;
    int z = 0;
    
    float clapThreshold = 0.5f; 
    int timeGap = 1000; 

    SimpleChap clapFilter = new SimpleChap((SensorMode) sound, clapThreshold, timeGap);

    float[] slevel = new float[1];
    float[] dlevel = new float[1];

    clapFilter.fetchSample(slevel, 0);
	

    while (x==0) {

    clapFilter.fetchSample(slevel,0);
      
    if (slevel[0] >= 1.0f) {
        LCD.drawString("Clap detected!",0,0);
	mLeft.synchronizeWith(new BaseRegulatedMotor[] {mRight} );
	mLeft.startSynchronization();
	mLeft.forward();
	mRight.forward();
	mLeft.endSynchronization();

 
	x = 1;
    } else {
        LCD.drawString(":(",0,0);
    }
}
	while (y==0) {
		
	clapFilter.fetchSample(slevel,0);

	if (slevel[0] >= 1.0f) {

		mLeft.startSynchronization();
		mLeft.stop();
		mRight.stop();
		mLeft.endSynchronization();
		

		mLeft.startSynchronization();
		mLeft.forward();
		mRight.backward();
		mLeft.endSynchronization();

		Delay.msDelay(TURN_RIGHT);



		y = 1;
	}
	}

	while(z==0) {
		
		if (dlevel[0] < 0.5) {
		z = 1;
		}

		mLeft.startSynchronization();
		mLeft.forward();
		mRight.forward();
		mLeft.endSynchronization();
	
	}

	mLeft.startSynchronization();
	mLeft.stop();
	mRight.stop();
	mLeft.endSynchronization();

}

}

