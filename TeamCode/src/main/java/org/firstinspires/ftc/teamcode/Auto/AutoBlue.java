package org.firstinspires.ftc.teamcode.Auto;

import static com.pedropathing.api.Paths.*;
import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.race;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.utils.Timer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.Hardware.Robot;
import org.firstinspires.ftc.teamcode.TestsAndUtilities.OpModeStorage;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous(name = "AutoPath", group = "Autonomous")
public class AutoBlue extends LinearOpMode {

    private Follower follower;
    public Pose lastPose;

    private final PoseFactory poseFactory = PoseFactory.degrees();


    private final Pose start = poseFactory.of(88.4976, 132.7434, 90);
    private final Pose point1 = poseFactory.of(131.8844, 118.6597, 90);
    private final Pose point2 = poseFactory.of(133.1942, 132.1, 90);
    private final Pose point3 = poseFactory.of(131.7956, 118.2347, 90);
    private final Pose point4 = poseFactory.of(135.4678, 131.8584, 90);
    private final Pose point5 = poseFactory.of(127.5079, 117.9983, 90);
    private final Pose point6 = poseFactory.of(94.5593, 21.586, 71.1323);
    private final Pose point7 = poseFactory.of(94.6656, 27.7161, 89.006);
    private final Pose point8 = poseFactory.of(94.5356, 13.7655, 89.471);
    private final Pose point9 = poseFactory.of(119.3567, 94.5467, -107.0534);
    private final Pose point10 = poseFactory.of(125.9088, 94.5177, -179.6826);
    private final Pose point11Start = poseFactory.of(126.7588, 94.5877, 170);
    private final Pose point11 = poseFactory.of(102.2521, 132.9806, 90);
    private final Pose point12 = poseFactory.of(133.9405, 41.1729, 90);

    private Timer timer;
    Robot r;
    //Robot r=new Robot(hardwareMap,follower,gamepad1, true, start);

    // Autonomous routine


    public Command autoRoutine() {
        return sequential(
                // instant(()->r.t.face(r.HiveLine, follower.pose())),

                waitMs(750),
                race(
                        waitMs(1200),
                        infinite(() -> {
                            r.t.face(r.HiveLine, follower.pose());
                            r.t.offset = Math.toRadians(0);
                            r.i.direction = 1;
                            r.i.lastdirection = 1;
                            r.i.latchopen();
                            r.i.Transfer();
                            //r.shoot(follower.pose());
                        })
                ),
                instant(()->r.i.latchclose()),
                follow(follower, path1()),
                instant(() -> r.i.intaking = true),
                instant(()->r.s.flywheelOffset=-20),
                follow(follower, path2()),
                follow(follower,path3()),
                follow(follower,path4()),
                follow(follower,path5()),
                follow(follower,path6()),
                instant(()->follower.holdEnd.set(false)),
                waitMs(400),
                race(
                        waitMs(1200),
                        infinite(() -> {
                            r.t.face(r.HiveLine, follower.pose());
                            r.t.offset = Math.toRadians(0);
                            r.i.direction = 1;
                            r.i.lastdirection = 1;
                            r.i.latchopen();
                            r.i.Transfer();
                            //r.shoot(follower.pose());
                        })
                ),
                instant(()->follower.holdEnd.set(true)),
                follow(follower,path7()),
                instant(() -> r.i.Flower = true),
                instant(() -> r.i.intaking = true),
                follow(follower, path8()),
                instant(()->
                {r.i.direction=-1;
                    r.i.lastdirection=-1;}
                ),
                waitMs(700),
                race(
                        waitMs(2000),
                        infinite(() -> {
                            //r.poses();
                            r.i.direction = -1;
                            r.t.offset = Math.toRadians(3);
                            r.i.lastdirection = -1;
                            r.i.latchopen();
                            r.i.transfering = true;
                            //r.shoot(follower.pose());
                        })
                ),
                parallel(
                        follow(follower, path9()),
                        instant(()->r.i.latchclose()),
                        sequential(
                                waitMs(500),
                                instant(() -> r.i.Flower = false)
                        )
                ),
                instant(() -> r.i.Flower = true),
                instant(() -> r.i.intaking = true),
                instant(() -> Constants.foresightConfig.maxPathSpeed.set(0.5)),
                follow(follower, path10()).raceWith(waitMs(1500)),
                instant(() -> Constants.foresightConfig.maxPathSpeed.set(1.0)),
                waitMs(700),
                parallel(
                        follow(follower, path11()),
                        sequential(
                                waitMs(500),
                                instant(() -> r.i.Flower = false),
                                instant(() -> r.i.intaking = false)
                        )
                ),
                race(
                        waitMs(2500),
                        infinite(() -> {
                            //r.poses();
                            r.i.direction = -1;
                            r.t.offset = Math.toRadians(0);
                            r.i.lastdirection = -1;
                            r.i.latchopen();
                            r.i.transfering = true;
                            //r.shoot(follower.pose());
                        })
                ),
                instant(() -> r.i.IntStop()),
                instant(()->r.i.latchclose()),
                instant(() -> r.i.transfering = false),
                follow(follower, path12())
        );
    }

    @Override
    public void runOpMode() {
        Scheduler.reset();
        GoBildaPinpointDriver pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");
        follower = Constants.create(hardwareMap);
        r = new Robot(hardwareMap, follower, gamepad1, start);
        follower.setPose(start);
        follower.update();

        waitForStart();
        schedule(autoRoutine());

        while (opModeIsActive()) {
            follower.update();
            Scheduler.execute();

            r.s.loop();
            r.i.loop();
            r.t.loop();
            r.poses();
            r.shoot(follower.pose());
            r.s.flywheelOffset=-50;
            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());
            if (follower.currentPath() != null) {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
            }
            telemetry.update();

        }
        OpModeStorage.autonomousEndPose=follower.pose();
    }
    public Path path1() {
        return Paths.line(start, point1).constant(point1);
    }

    public Path path2() {
        return Paths.line(point1, point2).constant(point2);
    }

    public Path path3() {
        return Paths.line(point2, point3).constant(point3);
    }

    public Path path4() {
        return Paths.line(point3, point4).constant(point4);
    }

    public Path path5() {
        return Paths.line(point4, point5).constant(point5);
    }

    public Path path6() {
        return Paths.line(point5, point6).reverseTangent();
    }

    public Path path7() {
        return Paths.line(point6, point7).tangent();
    }

    public Path path8() {
        return Paths.line(point7, point8).reverseTangent();
    }

    public Path path9() {
        return Paths.line(point8, point9).reverseTangent();
    }

    public Path path10() {
        return Paths.line(point9, point10).reverseTangent();
    }

    public Path path11() {
        return Paths.line(point11Start, point11).linear(point11Start, point11);
    }

    public Path path12() {
        return Paths.line(point11, point12).constant(point12);
    }
}