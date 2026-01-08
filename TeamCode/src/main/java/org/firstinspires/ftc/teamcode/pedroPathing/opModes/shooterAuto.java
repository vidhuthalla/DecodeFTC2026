package org.firstinspires.ftc.teamcode.pedroPathing.opModes; // make sure this aligns with your class location

import static android.os.SystemClock.sleep;

import com.pedropathing.follower.Follower;
import com.pedropathing.geometry.BezierLine;
import com.pedropathing.geometry.Pose;
import com.pedropathing.paths.PathChain;
import com.pedropathing.util.Timer;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;

// If your Constants file is in a different package, update this import:
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;
import org.firstinspires.ftc.teamcode.pedroPathing.subsystems.*;

@Autonomous(name = "ShooterAuto", group = "Examples")
public class shooterAuto extends OpMode {


    private Follower follower;

    private Intake intake;
    private Transfer transfer;
    private Kicker kicker;
    private Shooter shooter;

    private Timer pathTimer, actionTimer, opmodeTimer;
    private int pathState;

    boolean shoot = true;


    private final Pose startPose   = new Pose(56, 8, Math.toRadians(36+180)); // Start Pose of our robot.
    private final Pose scorePose   = new Pose(82, 30, Math.toRadians(45+180));    // Scoring Pose, facing goal at 135 deg.
    private final Pose pickup1Pose1 = new Pose(86, 42, Math.toRadians(180));     // Highest (First set) artifacts.
    private final Pose pickup1Pose2 = new Pose(56, 42, Math.toRadians(180));     // Middle (Second set) artifacts.
    private final Pose pickup2Pose1 = new Pose(86, 72, Math.toRadians(180));     // Highest (First set) artifacts.
    private final Pose pickup2Pose2 = new Pose(50, 72, Math.toRadians(180));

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
                .setTimeoutConstraint(10)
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
                .setTimeoutConstraint(10)
                .build();

        // Second cycle: score -> pickup2 -> score
        score2 = follower.pathBuilder()
                .addPath(new BezierLine(pickup1Pose2, scorePose))
                .setLinearHeadingInterpolation(pickup1Pose2.getHeading(), scorePose.getHeading())
                .setTimeoutConstraint(10)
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
                .setTimeoutConstraint(10)
                .build();

        grab2Pickup3 = follower.pathBuilder()
                .addPath(new BezierLine(pickup2Pose2, pickup2Pose1))
                .setLinearHeadingInterpolation(pickup2Pose2.getHeading(), pickup2Pose1.getHeading())
                .setTimeoutConstraint(0)
                .build();

        score3 = follower.pathBuilder()
                .addPath(new BezierLine(pickup2Pose1, scorePose))
                .setLinearHeadingInterpolation(pickup2Pose1.getHeading(), scorePose.getHeading())
                .setTimeoutConstraint(10)
                .build();
    }


    public void autonomousPathUpdate() {


        switch (pathState) {
            case 0:
                intake.idle();
                //use follower.setMaxPower to make sure that the robot doesnt over shooter, or tune the pids very well
                // YOU HAVE TO TUNE THE CENTRIPIAL SCALING
                follower.followPath(scorePreload, false);
                setPathState(1);
                break;

            case 1:
                int subState = 0;
                switch (subState) {
                    case 0:
                        transfer.up();
                        intake.in();
                        actionTimer.resetTimer();
                        subState = 1;
                        break;

                    case 1:
                        if (pathTimer.getElapsedTimeSeconds() > 3.0) { // instead of sleep(3000)
                            kicker.kick();
                            actionTimer.resetTimer();
                            subState = 2;
                        }
                        break;

                    case 2:
                        if (pathTimer.getElapsedTimeSeconds() > 0.5) { // instead of sleep(500)
                            kicker.reset();
                            transfer.up();
                            setPathState(-1);
                        }
                        break;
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

        shooter.setRPM(2200);

        shooter.updatePID();

        // Update Pedro follower and FSM
        follower.update();
        autonomousPathUpdate();

        // Telemetry for debugging
        telemetry.addData("path state", pathState);
        telemetry.addData("x", follower.getPose().getX());
        telemetry.addData("y", follower.getPose().getY());
        telemetry.addData("heading", follower.getPose().getHeading());
        telemetry.addData("Shooter RPM", shooter.getRPM());
        telemetry.addData("Shooter Ticks", shooter.getTicks());
        telemetry.update();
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
