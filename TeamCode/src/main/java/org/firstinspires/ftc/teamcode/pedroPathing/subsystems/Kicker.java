package org.firstinspires.ftc.teamcode.pedroPathing.subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

public class Kicker {

    private Servo kicker;

    public Kicker(HardwareMap hardwareMap) {
        kicker = hardwareMap.get(Servo.class, "test");
    }

    public void setPosition(double pos) {
        kicker.setPosition(pos);
    }

    public void kick() {
        kicker.setPosition(0.5);
    }

    public void reset() {
        kicker.setPosition(0.75);
    }

    public double getPosition() {
        return kicker.getPosition();
    }
}
