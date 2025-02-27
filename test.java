package uk.ac.rhul.example;
 import lejos.hardware.Battery;
import lejos.hardware.Sound;
import lejos.hardware.lcd.LCD;
import lejos.robotics.subsumption.Behavior;
import lejos.utility.Delay;

 class BatteryLevel implements Behavior {
public boolean suppressed = false;
private Battery battery;
public boolean TakeControl() {
suppressed = true;
return((battery.getVoltage())<7.0);
}
public void action() {
suppressed = false;
while(!suppressed) {
LCD.drawString("LOW BATTERY!!", 0, 0);
Delay.msDelay(200);
LCD.clear();
Sound.beep();
Thread.yield();
}
}

public void suppress() {
suppressed = true;
}

@Override
public boolean takeControl() {
// TODO Auto-generated method stub
return false;
}
}
