package org.firstinspires.ftc.teamcode.pedroPathing.opModes;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.pedroPathing.subsystems.*;

@Configurable
@TeleOp(name = "shooterTest", group = "Competition")
public class shooterTest extends OpMode {

    // Subsystems
    private Intake intake;
    private Transfer transfer;
    private Kicker kicker;
    private Shooter shooter;

    private int rpmMult = 0;        // increments of 100 RPM
    private int rpmGoal = 0;        // rpmMult * 100
    private boolean lastX = false;  // for edge detection

    @Override
    public void init() {
        intake = new Intake(hardwareMap);
        transfer = new Transfer(hardwareMap);
        kicker = new Kicker(hardwareMap);
        shooter = new Shooter(hardwareMap);

        telemetry.addData("Status", "Initialized");
        telemetry.addData("rpmGoal", rpmGoal);
        telemetry.update();
    }

    @Override
    public void start() {
    }

    @Override
    public void loop() {
        // X press = bump RPM target by 100
//        boolean xNow = gamepad1.x;
//        if (xNow && !lastX) {      // rising edge
//            rpmMult++;
//        }
//        lastX = xNow;

        rpmGoal = rpmMult * 100;
        shooter.setRPM(rpmGoal);
        shooter.updatePID();

        // Y = run intake + transfer up
        if (gamepad1.y) {
            intake.in();
            transfer.up();
        } else {
            intake.stop();
            transfer.stop();
        }

        // A = fire kicker
        if (gamepad1.a) {
            kicker.kick();
        } else {
            kicker.reset();
        }

        telemetry.addData("rpmMult", rpmMult);
        telemetry.addData("rpmGoal", rpmGoal);
        telemetry.addData("current RPM", shooter.getRPM());
        telemetry.update();
    }
}
