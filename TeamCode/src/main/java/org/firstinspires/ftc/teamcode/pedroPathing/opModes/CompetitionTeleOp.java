package org.firstinspires.ftc.teamcode.pedroPathing.opModes;

import com.bylazar.configurables.annotations.Configurable;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.teamcode.pedroPathing.subsystems.Hood;
import org.firstinspires.ftc.teamcode.pedroPathing.subsystems.Intake;
import org.firstinspires.ftc.teamcode.pedroPathing.subsystems.Transfer;
import org.firstinspires.ftc.teamcode.pedroPathing.subsystems.Kicker;
import org.firstinspires.ftc.teamcode.pedroPathing.subsystems.Shooter;

@Configurable
@TeleOp(name = "CompetitionTeleOp", group = "Competition")
public class CompetitionTeleOp extends OpMode {

    // Drive motors
    private DcMotorEx lb, lf, rf, rb;

    // Subsystems
    private Intake intake;
    private Transfer transfer;
    private Kicker kicker;
    private Shooter shooter;
    private Hood hood;

    // Shooter RPM settings
    // 800 tps is about 1714 rpm
    private static double SHOOT_RPM = 2150;
    private static final double AT_RPM_TOLERANCE = 100;
    private boolean lastX = false;  // for edge detection
    private  int dState = 0;

    @Override
    public void init() {

        // Drive
        lb = hardwareMap.get(DcMotorEx.class, "lb");
        lf = hardwareMap.get(DcMotorEx.class, "lf");
        rf = hardwareMap.get(DcMotorEx.class, "rf");
        rb = hardwareMap.get(DcMotorEx.class, "rb");

        // Subsystems
        intake = new Intake(hardwareMap);
        transfer = new Transfer(hardwareMap);
        kicker = new Kicker(hardwareMap);
        shooter = new Shooter(hardwareMap);
        hood = new Hood(hardwareMap);

        telemetry.addData("Status", "Initialized");
        telemetry.update();
    }

    @Override
    public void start() {
        // nothing special for now
    }

    @Override
    public void loop() {

        boolean xNow = gamepad2.x;
        if (xNow && !lastX) {      // rising edge
            if(dState == 0) {
                dState = 1;
            } else if (dState == 1) {
                dState = 0;
            }
        }
        lastX = xNow;

        // ---------- SHOOTER (PID + RPM) ----------
        // Right trigger on gamepad2 spins up shooter to fixed RPM
        if (gamepad2.right_trigger > 0.1) {
            shooter.setRPM(SHOOT_RPM);
        } else {
            shooter.off();
        }

        // Run PID update every loop
        shooter.updatePID();

        switch (dState) {
            case 0:
                hood.base();
                SHOOT_RPM = 2200;
                break;
            case 1:
                hood.setPosition(0.2);
                SHOOT_RPM= 2600;
                break;
            case 2:
                hood.top();
                SHOOT_RPM= 3000;
                break;
        }

        double rpm = shooter.getRPM();
        int ticks = shooter.getTicks();
        boolean shooterAtSpeed = SHOOT_RPM - shooter.getRPM() < 200;
        // ---------- INTAKE + TRANSFER ----------
        boolean sendUp = gamepad2.right_bumper;
        boolean reverseAll = gamepad2.b;
        boolean forceUp = gamepad2.left_bumper;

        if (sendUp && (shooterAtSpeed || forceUp)) {
            // Feed toward shooter
            intake.in();
            transfer.up();
        } else if (sendUp && !shooterAtSpeed) {
            intake.in();
            transfer.hold2();
        } else if (reverseAll) {
            transfer.down();
        } else {
            intake.stop();
            transfer.stop();
        }
        shooter.setRPM(gamepad2.left_trigger*2000);


        // ---------- KICKER ----------
        // Only kick when shooter is at speed and a is pressed
        if (gamepad2.a && shooterAtSpeed) {
            kicker.kick();   // test.setPosition(0.5)
        } else {
            kicker.reset();  // test.setPosition(0.75)
        }

        // ---------- DRIVE (mecanum) ----------
        double y = gamepad1.left_stick_y;
        double x = gamepad1.left_stick_x;
        double rx = gamepad1.right_stick_x;

        lb.setPower(y + x - rx);
        lf.setPower(y - x - rx);
        rf.setPower(-y - x - rx);
        rb.setPower(-y + x - rx);

        // ---------- TELEMETRY ----------

        telemetry.addData("Distance State", dState);
        telemetry.addData("Shooter RPM", rpm);
        telemetry.addData("Shooter Ticks", ticks);
        telemetry.addData("Shooter At Speed", shooterAtSpeed);
        telemetry.update();
    }
}
