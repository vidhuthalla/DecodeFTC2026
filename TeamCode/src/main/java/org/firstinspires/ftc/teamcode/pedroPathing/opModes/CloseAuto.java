package org.firstinspires.ftc.teamcode.pedroPathing.opModes; // make sure this aligns with your class location

// import static android.os.SystemClock.sleep;   // no longer needed

import com.pedropathing.follower.Follower;
import com.pedropathing.geometry.BezierLine;
import com.pedropathing.geometry.Pose;
import com.pedropathing.paths.PathChain;
import com.pedropathing.util.Timer;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

// If your Constants file is in a different package, update this import:
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;
import org.firstinspires.ftc.teamcode.pedroPathing.subsystems.*;

@Autonomous(name = "Close Auto", group = "Competition")
public class CloseAuto extends OpMode {

    private Follower follower;

    private Intake intake;
    private Transfer transfer;
    private Kicker kicker;
    private Shooter shooter;

    private Timer pathTimer, actionTimer, opmodeTimer;
    private int pathState;
    private int subState;   // <--- NEW: internal sub-state for timing sequences

    boolean shoot = true;

    private final Pose startPose    = new Pose(56, 8,  Math.toRadians(36 + 180));  // Start Pose of our robot.
    private final Pose scorePose    = new Pose(82, 30, Math.toRadians(45 + 180));  // Scoring Pose
    private final Pose pickup1Pose1 = new Pose(86, 42, Math.toRadians(180));       // Highest (First set) artifacts.
    private final Pose pickup1Pose2 = new Pose(54, 42, Math.toRadians(180));       // Middle (Second set) artifacts.
    private final Pose pickup2Pose1 = new Pose(86, 72, Math.toRadians(180));       // Highest (First set) artifacts.
    private final Pose pickup2Pose2 = new Pose(48, 72, Math.toRadians(180));
    private final Pose scorePose2 = new Pose(92, 9, Math.toRadians(32 + 180));

    // Paths
    private PathChain scorePreload;
    private PathChain grab1Pickup2, grab1Pickup1;
    private PathChain score2, grab2Pickup2;
    private PathChain grab2Pickup1, score3, grab2Pickup3;

    /**
     * Build all paths before the OpMode starts.
     */
    public void buildPaths() {

        scorePreload = follower.pathBuilder()
                .addPath(new BezierLine(startPose, scorePose))
                .setLinearHeadingInterpolation(startPose.getHeading(), scorePose.getHeading())
                .setTimeoutConstraint(0)
                .build();

        // First cycle: score -> pickup1 -> score
        grab1Pickup1 = follower.pathBuilder()
                .addPath(new BezierLine(scorePose, pickup1Pose1))
                .setLinearHeadingInterpolation(scorePose.getHeading(), pickup1Pose1.getHeading())
                .setTimeoutConstraint(0)
                .build();

        grab1Pickup2 = follower.pathBuilder()
                .addPath(new BezierLine(pickup1Pose1, pickup1Pose2))
                .setLinearHeadingInterpolation(pickup1Pose1.getHeading(), pickup1Pose2.getHeading())
                .setTimeoutConstraint(0)
                .build();

        // Second cycle: pickup1Pose2 -> score
        score2 = follower.pathBuilder()
                .addPath(new BezierLine(pickup1Pose2, scorePose))
                .setLinearHeadingInterpolation(pickup1Pose2.getHeading(), scorePose.getHeading())
                .setTimeoutConstraint(0)
                .build();

        // Third cycle: score -> pickup3 -> score
        grab2Pickup1 = follower.pathBuilder()
                .addPath(new BezierLine(scorePose, pickup2Pose1))
                .setLinearHeadingInterpolation(scorePose.getHeading(), pickup2Pose1.getHeading())
                .setTimeoutConstraint(0)
                .build();

        grab2Pickup2 = follower.pathBuilder()
                .addPath(new BezierLine(pickup2Pose1, pickup2Pose2))
                .setLinearHeadingInterpolation(pickup2Pose1.getHeading(), pickup2Pose2.getHeading())
                .setTimeoutConstraint(0)
                .build();

        grab2Pickup3 = follower.pathBuilder()
                .addPath(new BezierLine(pickup2Pose2, pickup2Pose1))
                .setLinearHeadingInterpolation(pickup2Pose2.getHeading(), pickup2Pose1.getHeading())
                .setTimeoutConstraint(0)
                .build();

        score3 = follower.pathBuilder()
                .addPath(new BezierLine(pickup2Pose1, scorePose2))
                .setLinearHeadingInterpolation(pickup2Pose1.getHeading(), scorePose2.getHeading())
                .setTimeoutConstraint(0)
                .build();
    }

    public void autonomousPathUpdate() {

        switch (pathState) {
            case 0:
                intake.idle();
                shooter.setRPM(2200);
                //use follower.setMaxPower to make sure that the robot doesnt overshoot, or tune the pids very well
                follower.followPath(scorePreload, false);
                setPathState(1);
                break;

            case 1:
                // Scoring preload with timed sequence (no sleep)
                switch (subState) {
                    case 0:
                        if (pathTimer.getElapsedTimeSeconds() > 1.5) {
                            transfer.up();
                            intake.in();
                            pathTimer.resetTimer();
                            subState = 1;
                            break;
                        }
                    case 1:
                        // wait ~3 seconds before kicking
                        if (pathTimer.getElapsedTimeSeconds() > 3.0) {
                            kicker.kick();
                            pathTimer.resetTimer();
                            subState = 2;
                        }
                        break;

                    case 2:
                        // wait ~0.5 seconds to retract
                        if (pathTimer.getElapsedTimeSeconds() > 0.5) {
                            kicker.reset();
                            transfer.up();
                            shooter.setRPM(0);
                            follower.followPath(grab1Pickup1, false);
                            subState = 0;
                            setPathState(2);
                        }
                        break;
                }

                break;

            case 2:
                if (!follower.isBusy()) {
                    intake.in();
                    follower.followPath(grab1Pickup2, false);
                    setPathState(3);
                }
                break;

            case 3:
                intake.in();
                transfer.hold();
                shooter.setRPM(2150);
                if (!follower.isBusy()) {
                    follower.setMaxPower(1);
                    follower.followPath(score2, false);
                    setPathState(4);
                }
                break;

            case 4:
                if (!follower.isBusy()) {
                    switch (subState) {
                        case 0:
                            transfer.up();
                            intake.in();
                            pathTimer.resetTimer();
                            subState = 1;
                            break;

                        case 1:
                            // wait ~3 seconds before kicking
                            if (pathTimer.getElapsedTimeSeconds() > 3.2) {
                                kicker.kick();
                                pathTimer.resetTimer();
                                subState = 2;
                            }
                            break;

                        case 2:
                            // wait ~0.5 seconds to retract
                            if (pathTimer.getElapsedTimeSeconds() > 0.5) {
                                kicker.reset();
                                transfer.up();
                                shooter.setRPM(0);
                                follower.followPath(grab2Pickup1, false);
                                subState = 0;
                                setPathState(5);
                            }
                            break;
                    }
                }
                break;
            case 5:
                if (!follower.isBusy()) {
                    intake.in();
                    follower.followPath(grab2Pickup2, false);
                    setPathState(6);
                }
                break;
// hello
            case 6:
                intake.in();
                transfer.hold();
                shooter.setRPM(2200);
                if (!follower.isBusy()) {
                    follower.setMaxPower(1);
                    follower.followPath(grab2Pickup3, false);
                    setPathState(7);
                }
                break;

            case 7:
                follower.followPath(score3, false);
                setPathState(8);
                break;
// hello2 
            case 8:
                // Third scoring with timed sequence (no sleep)
                if (!follower.isBusy()) {
                    switch (subState) {
                        case 0:
                            transfer.up();
                            intake.in();
                            pathTimer.resetTimer();
                            subState = 1;
                            break;

                        case 1:
                            if (pathTimer.getElapsedTimeSeconds() > 3.5) {
                                kicker.kick();
                                pathTimer.resetTimer();
                                subState = 2;
                            }
                            break;

                        case 2:
                            if (pathTimer.getElapsedTimeSeconds() > 0.5) {
                                kicker.reset();
                                transfer.up();
//                                follower.followPath(grab2Pickup1, false);
                                setPathState(-1);  // done
                            }
                            break;
                    }
                }
                break;
        }
    }

    /**
     * Sets the current path state and resets the path timer + subState.
     */
    public void setPathState(int pState) {
        pathState = pState;
        pathTimer.resetTimer();
        subState = 0;
    }

    @Override
    public void init() {
        pathTimer = new Timer();
        actionTimer = new Timer();
        opmodeTimer = new Timer();
        opmodeTimer.resetTimer();

        shooter = new Shooter(hardwareMap);
        intake = new Intake(hardwareMap);
        transfer = new Transfer(hardwareMap);
        kicker = new Kicker(hardwareMap);

        telemetry.addData("Status", "Initialized");

        follower = Constants.createFollower(hardwareMap);
        buildPaths();
        follower.setStartingPose(startPose);

        telemetry.addLine("ExampleAuto init complete");
        telemetry.update();
    }

    @Override
    public void init_loop() {
        // Optional: put pre-start telemetry here
    }

    @Override
    public void start() {
        opmodeTimer.resetTimer();
        setPathState(0);
    }

    @Override
    public void loop() {

        shooter.updatePID();

        // Update Pedro follower and FSM
        follower.update();
        autonomousPathUpdate();

        // Telemetry for debugging
        telemetry.addData("path state", pathState);
        telemetry.addData("subState", subState);
        telemetry.addData("x", follower.getPose().getX());
        telemetry.addData("y", follower.getPose().getY());
        telemetry.addData("heading", follower.getPose().getHeading());
        telemetry.addData("Shooter RPM", shooter.getRPM());
        telemetry.addData("Shooter Ticks", shooter.getTicks());
        telemetry.update();
        telemetry.update();
    }

    @Override
    public void stop() {
        // Everything should automatically disable; add cleanup if needed
    }
}
