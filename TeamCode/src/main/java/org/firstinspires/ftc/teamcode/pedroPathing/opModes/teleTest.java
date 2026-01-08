package org.firstinspires.ftc.teamcode.pedroPathing.opModes;


import com.bylazar.configurables.PanelsConfigurables;
import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.configurables.annotations.IgnoreConfigurable;
import com.bylazar.field.FieldManager;
import com.bylazar.field.PanelsField;
import com.bylazar.field.Style;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.follower.Follower;
import com.pedropathing.geometry.*;
import com.pedropathing.math.*;
import com.pedropathing.paths.*;
import com.pedropathing.telemetry.SelectableOpMode;
import com.pedropathing.util.*;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.pedroPathing.Constants;

import java.util.ArrayList;
import java.util.List;

/**
 * This is the Tuning class. It contains a selection menu for various tuning OpModes.
 *
 * @author Baron Henderson - 20077 The Indubitables
 * @version 1.0, 6/26/2025
 */
@Configurable
@TeleOp(name = "teleTest", group = "OpModes")

public class teleTest extends OpMode {
    private Servo test;

    private PathChain reCenter;
    private Follower follower;
    private boolean automatedDrive;

    /** This method is call once when init is played, it initializes the follower **/
    @Override
    public void init() {


        test = hardwareMap.get(Servo.class, "test");
        telemetry.addData("Status", "Initialized");
        telemetry.update();

    }
    /** This initializes the PoseUpdater, the mecanum drive motors, axnd the Panels telemetry. */
    @Override
    public void init_loop() {
    }

    @Override
    public void start() {

    }
    /**
     * This updates the robot's pose estimate, the simple mecanum drive, and updates the
     * Panels telemetry with the robot's position as well as draws the robot's position.
     */
    @Override
    public void loop() {
        if (gamepad1.right_bumper) {
            test.setPosition(0.5);
        }
        if(gamepad1.left_bumper) {
            test.setPosition(0.75);
        }

    }
}
