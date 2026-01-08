package org.firstinspires.ftc.teamcode.pedroPathing.opModes; // make sure this aligns with your class location

import static android.os.SystemClock.sleep;

import com.pedropathing.follower.Follower;
import com.pedropathing.geometry.BezierLine;
import com.pedropathing.geometry.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.paths.PathChain;
import com.pedropathing.util.Timer;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorEx;

// If your Constants file is in a different package, update this import:
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;


@Autonomous(name = "Straight Auto", group = "Examples")
public class Striaght extends OpMode {

    // Follower & timers
    private Follower follower;
    private DcMotorEx shooter, intake;
    private CRServo is1, is2, is3, is4;
    private Timer pathTimer, actionTimer, opmodeTimer;
    private int pathState;

    // Poses
    private final Pose startPose   = new Pose(60, 10, Math.toRadians(90)); // Start Pose of our robot.
    private final Pose scorePose   = new Pose(10, 10, Math.toRadians(160));    // Scoring Pose, facing goal at 135 deg.
    private final Pose pickup1Pose = new Pose(40, 80, Math.toRadians(0));     // Highest (First set) artifacts.
    private final Pose pickup2Pose = new Pose(43, 130, Math.toRadians(0));     // Middle (Second set) artifacts.
    private final Pose pickup3Pose = new Pose(49, 135, Math.toRadians(0));     // Lowest (Third set) artifacts.

    // Paths
    private PathChain scorePreload;
    private PathChain grabPickup1, scorePickup1;
    private PathChain grabPickup2, scorePickup2;
    private PathChain grabPickup3, scorePickup3;

    /**
     * Build all paths before the OpMode starts.
     */
    public void buildPaths() {

        scorePreload = follower.pathBuilder()
                .addPath(new BezierLine(startPose, scorePose))
                .setLinearHeadingInterpolation(startPose.getHeading(), scorePose.getHeading())
                .build();

        // First cycle: score -> pickup1 -> score
        grabPickup1 = follower.pathBuilder()
                .addPath(new BezierLine(scorePose, pickup1Pose))
                .setLinearHeadingInterpolation(scorePose.getHeading(), pickup1Pose.getHeading())
                .build();

        scorePickup1 = follower.pathBuilder()
                .addPath(new BezierLine(pickup1Pose, scorePose))
                .setLinearHeadingInterpolation(pickup1Pose.getHeading(), scorePose.getHeading())
                .build();

        // Second cycle: score -> pickup2 -> score
        grabPickup2 = follower.pathBuilder()
                .addPath(new BezierLine(scorePose, pickup2Pose))
                .setLinearHeadingInterpolation(scorePose.getHeading(), pickup2Pose.getHeading())
                .build();

        scorePickup2 = follower.pathBuilder()
                .addPath(new BezierLine(pickup2Pose, scorePose))
                .setLinearHeadingInterpolation(pickup2Pose.getHeading(), scorePose.getHeading())
                .build();

        // Third cycle: score -> pickup3 -> score
        grabPickup3 = follower.pathBuilder()
                .addPath(new BezierLine(scorePose, pickup3Pose))
                .setLinearHeadingInterpolation(scorePose.getHeading(), pickup3Pose.getHeading())
                .build();

        scorePickup3 = follower.pathBuilder()
                .addPath(new BezierLine(pickup3Pose, scorePose))
                .setLinearHeadingInterpolation(pickup3Pose.getHeading(), scorePose.getHeading())
                .build();
    }

    /**
     * Finite State Machine for autonomous path progression.
     */
    public void autonomousPathUpdate() {
        switch (pathState) {
            case 0:
                // Go score preload
                follower.followPath(scorePreload, true);
                setPathState(1);
                break;

            case 1:
                // Wait until done scoring preload
                if (!follower.isBusy()) {
                    setPathState(1);
                }
                break;



        }
    }

    /**
     * Sets the current path state and resets the path timer.
     */
    public void setPathState(int pState) {
        pathState = pState;
        pathTimer.resetTimer();
    }

    /**
     * Called once when the OpMode is initialized.
     */
    @Override
    public void init() {
        pathTimer = new Timer();
        actionTimer = new Timer();
        opmodeTimer = new Timer();
        opmodeTimer.resetTimer();
        shooter = hardwareMap.get(DcMotorEx.class, "shooter");
        intake = hardwareMap.get(DcMotorEx.class, "intake");
        is1 = hardwareMap.get(CRServo.class, "is1");
        is2 = hardwareMap.get(CRServo.class, "is2");
        is3 = hardwareMap.get(CRServo.class, "is3");
        is4 = hardwareMap.get(CRServo.class, "is4");

        follower = Constants.createFollower(hardwareMap);
        buildPaths();
        follower.setStartingPose(startPose);

        telemetry.addLine("ExampleAuto init complete");
        telemetry.update();
    }

    /**
     * Called repeatedly after init() while waiting for "Play".
     */
    @Override
    public void init_loop() {
        // Optional: put pre-start telemetry here
    }

    /**
     * Called once when the driver presses "Play".
     */
    @Override
    public void start() {
        opmodeTimer.resetTimer();
        setPathState(0);
    }

    /**
     * Main loop, runs repeatedly after "Play".
     */
    @Override
    public void loop() {
        // Update Pedro follower and FSM
        follower.update();
        autonomousPathUpdate();

        // Telemetry for debugging
        telemetry.addData("path state", pathState);
        telemetry.addData("x", follower.getPose().getX());
        telemetry.addData("y", follower.getPose().getY());
        telemetry.addData("heading", follower.getPose().getHeading());
        telemetry.update();
    }

    /**
     * Called once when the OpMode is stopped.
     */
    @Override
    public void stop() {
        // Everything should automatically disable; add cleanup if needed
    }
}
