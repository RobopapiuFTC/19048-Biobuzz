package org.firstinspires.ftc.teamcode.Hardware;


import static com.pedropathing.utils.Utils.clamp;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.gamepad1;
import static java.lang.Math.abs;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.pedropathing.math.Vector2D;
import com.pedropathing.utils.Timer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.teamcode.Systems.Intake;
import org.firstinspires.ftc.teamcode.Systems.Shooter;
import org.firstinspires.ftc.teamcode.Systems.Turret;
import org.firstinspires.ftc.teamcode.pedro.Constants;


public class Robot {


    public HardwareMap h;
    public Gamepad g1;

    public GoBildaPinpointDriver pinpoint;
    public Follower f;
    public Intake i;
    public Turret t;
    public Shooter s;
    public double distance;
    public boolean slowmode = false, reverse=false;
    public double direction;


    public Pose HivePark = new Pose(84,64,Math.toRadians(90));
    public Pose HiveLine = new Pose(84, 80, Math.toRadians(270));
    public static boolean auto = false;
    public static boolean sotm = false;
    public static double tof = 0.25;
    public static Pose currentPose,goalPose,startingPose,endPose,predictedPose,movingPose;
    public double dist, target, scalarX, distanceY,scalingY,scalarY;


    public Robot(HardwareMap h, Follower f, Gamepad g1, Pose startingPose,boolean auto) {
        this.h = h;
        this.g1 = g1;
        this.f = f;
        this.auto = auto;
        i = new Intake(this.h);
        t = new Turret(this.h, auto);
        s=new Shooter(this.h);
        this.startingPose = startingPose;
        pinpoint = h.get(GoBildaPinpointDriver.class, "pinpoint");
        t.offset=-Math.toRadians(3);
    }
    public void tInit(){
        if(endPose == null) f.setPose(startingPose);
        else f.setPose(endPose);
        f.update();
    }
    public void drive() {
        if (slowmode) {
           /* DrivePowers powers = ManualDrive.fieldCentric(
                    g1.left_stick_y*0.3,
                    g1.left_stick_x*0.3,
                    -g1.right_stick_x*0.3,
                    f.pose().heading()
            );*/
            f.manual(-g1.left_stick_y * 0.3, -g1.left_stick_x * 0.3, -g1.right_stick_x * 0.3);
        } else{
            /*DrivePowers powers = ManualDrive.fieldCentric(
                    g1.left_stick_y,
                    g1.left_stick_x,
                    -g1.right_stick_x,
                    f.pose().heading()
            );*/
            //f.manual(powers);
            f.manual(-g1.left_stick_y, -g1.left_stick_x, -g1.right_stick_x);
        }
    }

    public double getShooterVelocity(){
        return s.getVelocity();
    }
    public void controls() {
        //i.direction = 1;
        slowmode = g1.right_trigger > 0.3;
        reverse=g1.left_trigger>0.8;
        if(i.Flower){
            i.direction=-1;
            i.lastdirection=-1;
        }
        if(g1.yWasPressed()){
            i.intaking = true;
            i.moveRamp = true;
            i.transfering = false;
        }
        if(g1.leftBumperWasPressed() && !g1.b){
            i.direction=-i.direction;
            i.lastdirection = i.direction;
        }
        if(g1.dpadUpWasPressed()){
            s.flywheelOffset+=10;
        }
        if(g1.bWasPressed() && !g1.left_bumper && !g1.right_bumper){
            f.setPose(new Pose(135.21,9.01,Math.toRadians(270)));
        }
        if(g1.b && g1.leftBumperWasPressed()){
            f.setPose(new Pose(84.7,9,Math.toRadians(270)));
        }
        if(g1.b && g1.rightBumperWasPressed()){
            f.setPose(new Pose(88.4,132.9,Math.toRadians(90)));
        }
        if(g1.dpadDownWasPressed()){
            s.flywheelOffset-=10;
        }
        if(g1.dpadLeftWasPressed()){
            t.offset -= Math.toRadians(1);
        }
        if(g1.dpadRightWasPressed()){
            t.offset += Math.toRadians(1);
        }

        if(g1.xWasPressed()){
            i.intaking = false;
            i.IntStop();
        }
        if(g1.aWasPressed()){
            i.Transfer();
        }

        if(g1.rightBumperWasPressed() && !g1.b){
            i.Flower=!i.Flower;
        }

    }
    public void poses(){
        currentPose=f.pose();
        predictedPose(currentPose,f.velocity().toVector2D());
        //direction();
        shootTarget();
        movingGoal();
    }
    public void reverseIntake(){
        if(!reverse)return;
                else{
            if(i.direction==1){
                i.setPowerR(-2600);
            }else if(i.direction==-1){
                i.setPowerF(-2600);
            }
        }
    }
    public void predictedPose(Pose current, Vector2D velocity) {
        predictedPose = new Pose(
                current.x() + velocity.x() * tof,
                current.y() + velocity.y() * tof,
                current.heading()
        );
    }
    public void movingGoal(){
        if(currentPose.x() > HiveLine.x())scalarX = -1;
        else scalarX = 1;
        if(goalPose == HiveLine){
            scalingY = clamp(goalPose.y()+(134-80)/abs(goalPose.y()-currentPose.y())-1, goalPose.y(), 88);
            distanceY = clamp(goalPose.y()+currentPose.distance(goalPose)*0.1333333, goalPose.y(), 88);
            scalarY = abs(scalingY-distanceY)*abs(currentPose.x()-goalPose.x())*0.102;
            movingPose = new Pose(clamp(goalPose.x()+scalarX*currentPose.distance(goalPose)*0.1, 78,90), clamp(goalPose.y()+scalarY,goalPose.y(),88),0);
        }
        else if(goalPose == HivePark){
            scalingY = clamp(goalPose.y()-(134-80)/abs(goalPose.y()-currentPose.y())+1, 56, goalPose.y());
            distanceY = clamp(goalPose.y()-currentPose.distance(goalPose)*0.1333333, 56, goalPose.y());
            scalarY = abs(scalingY-distanceY)*abs(currentPose.x()-goalPose.x())*0.102;
            movingPose = new Pose(clamp(goalPose.x()+scalarX*currentPose.distance(goalPose)*0.1,78,90), clamp(goalPose.y()-scalarY,56,goalPose.y()),0);
        }
    }
    public void direction(){
        if(-g1.left_stick_y > 0.1)i.direction = 1;
        else if(-g1.left_stick_y < -0.1) i.direction = -1;
    }
    public void shootTarget(){
        if(currentPose.y()>72)goalPose=HiveLine;
        else goalPose=HivePark;
    }
    public void shoot(Pose RobotPose) {
        s.activated=true;
        dist = goalPose.distance(RobotPose);
        distance=dist;
        s.forDistance(dist);
        t.face(goalPose,RobotPose);
        t.automatic();
    }
    public void loop(){
        f.update();
        poses();
        controls();
        reverseIntake();
    }
    public void rPeriodic(){
        loop();
        drive();
        if(sotm)shoot(predictedPose);
        else shoot(currentPose);
        i.loop();
        s.loop();
        t.loop();

    }
}
