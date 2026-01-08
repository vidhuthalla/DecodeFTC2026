package org.firstinspires.ftc.teamcode.pedroPathing.subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

public class Hood {

    private Servo hood;

    public Hood(HardwareMap hardwareMap) {
        hood = hardwareMap.get(Servo.class, "hood");
    }

    public void setPosition(double pos) {
        hood.setPosition(pos);
    }

    public void top() {
        hood.setPosition(0.8);
    }

    public void base() {
        hood.setPosition(0);
    }

    public double getPosition() {
        return hood.getPosition();
    }
}
