package uk.ac.rhul.example;
import lejos.hardware.Button;
import lejos.hardware.lcd.LCD;
import lejos.hardware.motor.EV3LargeRegulatedMotor;
import lejos.hardware.port.MotorPort;
import lejos.hardware.port.SensorPort;
import lejos.hardware.sensor.EV3ColorSensor;
import lejos.robotics.RegulatedMotor;
import lejos.robotics.SampleProvider;
import lejos.robotics.filter.MeanFilter;
 
public class FollowLine {
 
    public static void main(String[] args) {
        // Define the motors and sensors
        RegulatedMotor leftMotor = new EV3LargeRegulatedMotor(MotorPort.B);
        RegulatedMotor rightMotor = new EV3LargeRegulatedMotor(MotorPort.C);
        EV3ColorSensor colorSensor = new EV3ColorSensor(SensorPort.S1);
 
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
 
        // Main loop to follow the line
        while (0==0) {
            redMode.fetchSample(samples, 0);
            float currentLight = samples[0];
            
            if (Button.ENTER.isDown()) {
            	break;
            }
 
            if (currentLight > LIGHT_AVERAGE) {
                // Turn left (left motor on, right motor off)
                leftMotor.forward();
                rightMotor.stop();
            } else {
                // Turn right (right motor on, left motor off)
                rightMotor.forward();
                leftMotor.stop();
            }
        }
 
        // Stop the motors and close the sensor
        leftMotor.stop();
        rightMotor.stop();
        colorSensor.close();
    }
}
