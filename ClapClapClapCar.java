package uk.ac.rhul.example;
import lejos.hardware.port.SensorPort;
import lejos.hardware.sensor.NXTSoundSensor;
import lejos.robotics.SampleProvider;
import lejos.hardware.lcd.LCD;
import lejos.hardware.Button;
import lejos.utility.Delay;

public class ClapClapClapCar {
	public static void main (String[] args) {

float[] level = new float[1]; // A sound sample is just one number
NXTSoundSensor ss = new NXTSoundSensor(SensorPort.S1);
SampleProvider sound = ss.getDBAMode();
float x = 0;
float y = 100;
int z = 0;

while (z==0) {
	sound.fetchSample(level,0);
	LCD.drawString("Smallest:" +y,1,1);
	LCD.drawString("Largest:" +x,0,0);
	Delay.msDelay(1000);

	if (level[0] > x) {
		x = level[0];
	}

	if (level[0] < y) {
		y = level[0];
	}
	if (Button.ENTER.isDown()){
		break;}	


	}
	}	

}
