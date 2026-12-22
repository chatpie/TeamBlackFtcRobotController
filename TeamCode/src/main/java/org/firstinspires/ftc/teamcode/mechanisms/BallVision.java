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
                double avgRed = pythonOut[0];
                double avgGreen = pythonOut[1];
                double avgBlue = pythonOut[2];

                double avgHue = pythonOut[3];
                double avgSat = pythonOut[4];
                double avgVal = pythonOut[5];

                telemetry.addData("Avg RGB", "R: %.1f, G: %.1f, B: %.1f", avgRed, avgGreen, avgBlue);
                telemetry.addData("Avg HSV", "H: %.1f, S: %.1f, V: %.1f", avgHue, avgSat, avgVal);
            }
        }
    }

    public string getDetectedColor()
    {
        return "none";
    }
}