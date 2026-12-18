package org.firstinspires.ftc.teamcode.TeleOp;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

import org.firstinspires.ftc.teamcode.Hardware.Robot;
import org.firstinspires.ftc.teamcode.TestsAndUtilities.OpModeStorage;
import org.firstinspires.ftc.teamcode.pedro.Constants;
@Disabled
@Config
@TeleOp(name = "Shooter", group = "TeleOp")
public class ShooterCalib extends OpMode {
    public static double kS = 0, kV = 0, kP = 0;
    public static double t = 1400;
    DcMotorEx Shooter1, Shooter2;



    public void setPower(double p) {
        Shooter1.setPower(p);
        Shooter2.setPower(p);
    }

    public double getTarget() {
        return t;
    }

    public double getVelocity() {
        return Shooter1.getVelocity();
    }

    @Override
    public void init() {
        Shooter1 = hardwareMap.get(DcMotorEx.class, "SS");
        Shooter2 = hardwareMap.get(DcMotorEx.class, "SD");
        Shooter2.setDirection(DcMotorSimple.Direction.REVERSE);
        Shooter1.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        Shooter2.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        Shooter1.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        Shooter2.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
    }
    @Override
    public void loop() {
        setPower((kV * t) + (kP * (t - Shooter1.getVelocity())) + kS);
        telemetry.addData("Velo", Shooter1.getVelocity());
        telemetry.update();
    }

}
