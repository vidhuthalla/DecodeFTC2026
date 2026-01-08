package org.firstinspires.ftc.teamcode.pedroPathing.subsystems;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class Transfer {

    private CRServo is1, is2, is3, is4;

    public Transfer(HardwareMap hardwareMap) {
        is1 = hardwareMap.get(CRServo.class, "is1");
        is2 = hardwareMap.get(CRServo.class, "is2");
        is3 = hardwareMap.get(CRServo.class, "is3");
        is4 = hardwareMap.get(CRServo.class, "is4");
    }

    public void up() {
        is1.setPower(1);
        is2.setPower(-1);
        is3.setPower(-1);
        is4.setPower(1);
    }

    public void down() {
        is1.setPower(-1);
        is2.setPower(1);
        is3.setPower(1);
        is4.setPower(-1);
    }

    public void hold() {
        is1.setPower(1);
        is2.setPower(-1);
        is3.setPower(1);
        is4.setPower(-1);
    }

    public void hold2() {
        is1.setPower(0);
        is2.setPower(-1);
        is3.setPower(-1);
        is4.setPower(-1);
    }

    public void stop() {
        is1.setPower(0);
        is2.setPower(0);
        is3.setPower(0);
        is4.setPower(0);
    }
}
