package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.hardware.limelightvision.LLResult;
import org.firstinspires.ftc.robotcore.external.Telemetry;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.hardware.limelightvision.Limelight3A;

import java.util.ArrayList;
import java.util.List;

public class ballVision {
    private Limelight3A limelight;
    private Telemetry telemetry;
    private double avgBlue;
    private double avgGreen;
    private double avgRed;

    public void init(HardwareMap hwMap, Telemetry telemetry)
    {
        this.telemetry = telemetry;

        limelight = hwMap.get(Limelight3A.class, "limelight");
        limelight.pipelineSwitch(0);
        limelight.start();
    }

    public void update()
    {
        LLResult result = limelight.getLatestResult();
        telemetry.addData("test", result != null);
        if (result != null) {
            
            double[] pythonOut = result.getPythonOutput();

            if (pythonOut != null && pythonOut.length >= 6) {
                avgRed = pythonOut[0];
                avgGreen = pythonOut[1];
                avgBlue = pythonOut[2];

                telemetry.addData("Avg RGB", "R: %.1f, G: %.1f, B: %.1f", avgRed, avgGreen, avgBlue);
            }
        }
    }

    public String getDetectedBallColor()
    {
        if (avgRed > 90 && avgGreen > 100) // detect the yellow ball
        {
            return "yellow";
        }
        else if (avgRed > 110 && avgGreen < 90) // detect the red ball
        {
            return "red";
        }
        else if (avgRed < 90 && avgBlue > 60) // detect the blue ball
        {
            return "blue";
        }
        else
        {
            return null;
        }
    }
}