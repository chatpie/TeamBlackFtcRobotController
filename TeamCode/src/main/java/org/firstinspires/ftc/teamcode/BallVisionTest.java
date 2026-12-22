package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.mechanisms.ballVision;



@Autonomous(name = "BallVisionTest")
public class BallVisionTest extends OpMode {
    ballVision vision;

    @Override
    public void init()
    {
        vision = new ballVision();
        vision.init(hardwareMap, telemetry);
    }

    @Override
    public void loop()
    {
        vision.update();
    }

}
