package org.firstinspires.ftc.teamcode.Systems;

import com.pedropathing.utils.Timer;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;








import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
public class Intake {

    public DcMotorEx intake, rearIntake;
    public Servo ramp, latch,flower;
    double intakeA, rearIntakeA;
    public Timer timer;

    public double direction = 1,ramppos;
    public boolean Flower=false,rampMove=false, on=false,latchopen, moveRamp=true,intaking=true,moving = true, ramping = true,ok=false,transfering=false;
    public double rampposition, latchclosedpos,lastdirection,closedpos=0.83,rampFront=0.28,rampBack = 0.66,flowerUp = 0, flowerDown = 0.54;

    public Intake(HardwareMap hwMap){
        intake= hwMap.get(DcMotorEx.class, "intake");
        rearIntake= hwMap.get(DcMotorEx.class, "rintake");
        intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        rearIntake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        ramp= hwMap.get(Servo.class, "ramp");
        latch=hwMap.get(Servo.class, "latch");
        flower = hwMap.get(Servo.class, "flower");
        flower.setPosition(flowerUp);
        latch.setPosition(closedpos);
        ramp.setPosition(rampFront);
        timer=new Timer();
        direction=1;
    }
    public void loop(){
        Flowering();
        intake();
    }
    public void setPowerF(double power){
        intake.setVelocity(power);
    }
    public void setPowerR(double power){
        rearIntake.setVelocity(power);
    }
    public void setPower(double power){
        intake.setPower(power);
        rearIntake.setPower(power);
    }
    public double getFA(){
        return intake.getCurrent(CurrentUnit.AMPS);
    }
    public double getRA() {return rearIntake.getCurrent(CurrentUnit.AMPS);}
    public void latchclose() {
        if (direction == 1) {
            latch.setPosition(closedpos + 0.06
            );
        } else {
            latch.setPosition(closedpos - 0.06);
        }
    }

    public void setMoveRamp(){
        if(!moving) return;
        if(getFA() > 3){
            moveRamp = false;
            lastdirection = 1;
            ramp.setPosition(rampFront);
        }
        else if(getRA() > 3){
            moveRamp = false;
            lastdirection = -1;
            ramp.setPosition(rampBack);
        }
    }
    public void Flowering(){
        if(Flower){
            flower.setPosition(flowerDown);
        }
        else{
            flower.setPosition(flowerUp);
        }
    }

    public void setRamp(){
        if(!moveRamp) return;
        if(!intaking) return;
        if(direction == 1){
            ramp.setPosition(rampFront);
            lastdirection = 1;
        }
        else {
            ramp.setPosition(rampBack);
            lastdirection = -1;
        }
    }
    public void rotateRamp(){
        if(getRP() == rampFront) ramp.setPosition(rampBack);
        else if(getRP() == rampBack) ramp.setPosition(rampFront);
    }
    public void intake(){
        if(intaking){
            moving = true;
            latchclose();
            if (direction == 1) {
                ramp.setPosition(rampFront);
                setPowerF(2600);
                setPowerR(-1200);
            } else {
                ramp.setPosition(rampBack);
                setPowerF(-1200);
                setPowerR(2600);
            }
        }

    }
    public void latchopen(){
        if(direction == 1)latch.setPosition(closedpos-0.25);
        else latch.setPosition(closedpos+0.25);
    }
    /*  public void Transfer(){
          intaking = false;
          transfering = true;
          ok = true;
          if(direction==1){
              latch.setPosition(closedpos+0.2);
          }
          else{
              latch.setPosition(closedpos-0.2);
          }
          Shooting();
          timer.reset();
      } */
    public void Transfering(){
        if(!transfering)return;
        if(timer.seconds()>0.5 && timer.seconds()<0.6){
            IntStop();
            if(ok){
                rotateRamp();
                ok=false;
            }
        }
        if(timer.seconds()>0.6){
            intake.setVelocity(2600);
            rearIntake.setVelocity(2600);
        }
    }
    public void IntStop(){
        intake.setVelocity(0);
        rearIntake.setVelocity(0);
    }
    public void Transfer(){
        //transfering = true;
        ok = true;
        latchopen();
        Shooting();
        timer.reset();
    }
    public void Shooting(){
        moving = false;
        moveRamp = false;
        intaking = false;
        if(direction == 1){
            ramp.setPosition(rampFront);
        }
        else{
            ramp.setPosition(rampBack);
        }
        intake.setVelocity(2600);
        rearIntake.setVelocity(2600);
    }
    public double getRP(){
        return ramp.getPosition();
    }
    public double getLP(){
        return latch.getPosition();
    }

}