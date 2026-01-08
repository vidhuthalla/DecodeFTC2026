package org.firstinspires.ftc.teamcode.pedroPathing;

import com.pedropathing.control.PIDFCoefficients;
import com.pedropathing.control.FilteredPIDFCoefficients;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.FollowerConstants;
import com.pedropathing.ftc.FollowerBuilder;
import com.pedropathing.ftc.drivetrains.MecanumConstants;
import com.pedropathing.ftc.localization.Encoder;
import com.pedropathing.ftc.localization.constants.DriveEncoderConstants;
import com.pedropathing.ftc.localization.constants.ThreeWheelConstants;
import com.pedropathing.paths.PathConstraints;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class Constants {
    public static FollowerConstants followerConstants = new FollowerConstants()
            .mass(28.67)
            .forwardZeroPowerAcceleration(-89.04305362236208)
            .lateralZeroPowerAcceleration(-54.10820531436462)
            .translationalPIDFCoefficients(new PIDFCoefficients(0.05, 0, 0.01, 0))
            .headingPIDFCoefficients(new PIDFCoefficients(1, 0, 0.01, 0))
            .drivePIDFCoefficients(new FilteredPIDFCoefficients(0.01, 0.0, 0.0002, 0.6, 0.1))
            .centripetalScaling(0.005);
//a


    public static MecanumConstants driveConstants = new MecanumConstants()
            .maxPower(1)
            .rightFrontMotorName("rf")
            .rightRearMotorName("rb")
            .leftRearMotorName("lb")
            .leftFrontMotorName("lf")
            .leftFrontMotorDirection(DcMotorSimple.Direction.REVERSE)
            .leftRearMotorDirection(DcMotorSimple.Direction.REVERSE)
            .rightFrontMotorDirection(DcMotorSimple.Direction.FORWARD)
            .rightRearMotorDirection(DcMotorSimple.Direction.FORWARD)
            .xVelocity(19.167)
            .yVelocity(10.753);
    //left is 0 middle is 1 right is 3 in the odometery wheels
    // Use drive encoders as your localizer (no IMU / no Pinpoint)
    public static ThreeWheelConstants localizerConstants = new ThreeWheelConstants()
            .forwardTicksToInches(.001989436789)
            .strafeTicksToInches(.001989436789)
            .turnTicksToInches(.001889436789)
            .leftPodY(4)
            .rightPodY(-4)
            .strafePodX(-5.8)
            .leftEncoder_HardwareMapName("lf")
            .rightEncoder_HardwareMapName("rb")
            .strafeEncoder_HardwareMapName("lb")
            .leftEncoderDirection(Encoder.FORWARD)
            .rightEncoderDirection(Encoder.FORWARD)
            .strafeEncoderDirection(Encoder.FORWARD);

    // Simple starter constraints
    public static PathConstraints pathConstraints =
            new PathConstraints(
                    100,                    // max velocity (in/s)
                    100,                    // max acceleration (in/s^2)
                    Math.toRadians(360),   // max angular velocity (rad/s)
                    Math.toRadians(270),   // max angular acceleration (rad/s^2)
                    50,
                    0.5,
                    10,
                    1
            );

    public static Follower createFollower(HardwareMap hardwareMap) {
        return new FollowerBuilder(followerConstants, hardwareMap)
                .pathConstraints(pathConstraints)
                .mecanumDrivetrain(driveConstants)
                .threeWheelLocalizer(localizerConstants)
                .build();
    }
}
