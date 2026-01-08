package org.firstinspires.ftc.teamcode.pedroPathing.subsystems;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class Shooter {

    private DcMotorEx shooter;


    private double kP = 0.004;
    private double kI = 0.0;
    private double kD = 0.0005;

    private double targetRPM = 0;
    private double lastError = 0;
    private double integral = 0;

    public Shooter(HardwareMap hardwareMap) {
        shooter = hardwareMap.get(DcMotorEx.class, "shooter");

        shooter.setMode(DcMotorEx.RunMode.STOP_AND_RESET_ENCODER);
        shooter.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
    }

    public void updatePID() {
        double currentRPM = getRPM();
        double error = targetRPM - currentRPM;

        integral += error;
        double derivative = error - lastError;
        lastError = error;

        double output = (kP * error) + (kI * integral) + (kD * derivative);
        shooter.setPower(-output);
    }

    public void setRPM(double rpm) {
        targetRPM = rpm;
        lastError = 0;
        integral = 0;
    }

    public void off() {
        shooter.setPower(0);
        targetRPM = 0;
    }

    public int getTicks() {
        return shooter.getCurrentPosition();
    }

    public double getRPM() {
        double tps = shooter.getVelocity(); // ticks per second
        return (tps / 28.0) * 60.0; // ticks per rev = 28
    }

    public boolean atRPM(double tolerance) {
        return Math.abs(targetRPM - getRPM()) < tolerance;
    }
}
