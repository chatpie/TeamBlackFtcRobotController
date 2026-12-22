package org.firstinspires.ftc.teamcode;

import org.firstinspires.ftc.teamcode.mechanisms.*;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import org.firstinspires.ftc.teamcode.mechanisms.mecanumDrive;


/**
 * Controls:
 * 
 * =======================
 * =   RB    ==    LB    =    Bumpers
 * =======================
 * ==  RT   =====  LT  ==     Triggers
 * ====  ==========  ====
 * 
 * ======================
 * ========    ==========
 * ========  Y ==========
 * ==    ========    ====
 * ==  X ========  B ====
 * ========    ==========
 * ========  A ==========
 * ======================
 * 
 * 
 * Right Bumper = Intake In
 * Left Bumper = Intake Out
 * 
 * Right Trigger = Start Launcher
 * Left Trigger = Put Launcher In Position
 * 
 * B = Reset Field Oriented Heading
 * Y = Increase Launch Power
 * X = Decrease Launch Power
 */


@TeleOp(name = "BlackTeleOp")
public class BlackTeleOp extends OpMode {
    private DcMotorEx launcher;
    private DcMotor intake;
    private CRServo leftIntakeServo;
    private CRServo rightIntakeServo;
    public int LAUNCHER_TARGET_VELOCITY = 437; //2678 RPM
    public int LAUNCHER_MIN_VELOCITY = 437 - 50; //2571 RPM
    double forward, strafe, rotate;
    private mecanumDrive drive;
    private ballVision vision;

    // Code to run ONCE when the driver hits INIT
    @Override
    public void init()
    {
        drive = new mecanumDrive();
        drive.init(hardwareMap);

        leftIntakeServo = hardwareMap.get(CRServo.class, "leftIntake");
        rightIntakeServo = hardwareMap.get(CRServo.class, "rightIntake");
        leftIntakeServo.setDirection(DcMotorSimple.Direction.REVERSE);

        launcher = hardwareMap.get(DcMotorEx.class, "launcher");
        launcher.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        launcher.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(40, 0, 0, 12.5));
        
        vision = new ballVision();
        vision.init(hardwareMap, telemetry);

        telemetry.addData("========", "INITIALIZED========");
    }

    // Code to run REPEATEDLY after the driver hits INIT, but before they hit START
    @Override
    public void init_loop()
    {

    }

    //Code to run ONCE when the driver hits START
    @Override
    public void start()
    {
        drive.resetYaw();
        drive.setZeroPowerBehaviors();

        telemetry.addData("========", "RUNNING========");

    }

    //Code to run REPEATEDLY after the driver hits START but before they hit STOP
    @Override
    public void loop()
    {
        // update ball vision
        vision.update();
        telemetry.addData("detected ball: ", vision.getDetectedBallColor());

        // Do the drive
        forward = -gamepad1.left_stick_y;
        strafe = gamepad1.left_stick_x;
        rotate = gamepad1.right_stick_x;
        drive.driveField(forward,strafe,rotate);

        updateTargetVelocity();
        launch();

        // Controls the intake power based on the state of the bumpers being pressed
        if (gamepad1.right_bumper)
        {
            leftIntakeServo.setPower(1);
            rightIntakeServo.setPower(1);
        }
        else if (gamepad1.left_bumper)
        {
            leftIntakeServo.setPower(-1);
            rightIntakeServo.setPower(-1);
        }
        else
        {
            leftIntakeServo.setPower(0);
            rightIntakeServo.setPower(0);
        }

        // If the player has pressed the B button then reset the field oriented drive heading
        if (gamepad1.b)
        {
            drive.resetIMUYaw();
        }
    }

    // Code to run ONCE after the driver hits STOP
    @Override
    public void stop()
    {

    }

    // Control the speed of the launcher with the state of if the right trigger is pressed
    void launch()
    {
        if (gamepad1.right_trigger > 0)
        {
            launcher.setVelocity(LAUNCHER_TARGET_VELOCITY);
        }
        else
        {
            launcher.setVelocity(0);
        }

    }

    // Change the speed of the launcher with the X and Y buttons
    public void updateTargetVelocity()
    {
        if (gamepad1.x)
        {
            LAUNCHER_MIN_VELOCITY -= 10;
            LAUNCHER_TARGET_VELOCITY -= 10;

            if (LAUNCHER_MIN_VELOCITY < 0)
            {
                LAUNCHER_MIN_VELOCITY = 0;
                LAUNCHER_TARGET_VELOCITY = 50;
            }
        }

        if (gamepad1.y)
        {
            LAUNCHER_MIN_VELOCITY += 10;
            LAUNCHER_TARGET_VELOCITY += 10;

            if (LAUNCHER_TARGET_VELOCITY > 1250)
            {
                LAUNCHER_MIN_VELOCITY = 1250;
                LAUNCHER_TARGET_VELOCITY = 1200;
            }
        }
    }
}
