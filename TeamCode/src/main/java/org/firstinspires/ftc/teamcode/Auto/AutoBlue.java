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
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.Hardware.Robot;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous(name = "AutoPath", group = "Autonomous")
public class AutoBlue extends LinearOpMode {

    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(86.805, 133.0819, 0);
    private final Pose point1 = poseFactory.of(132.9, 133.3852, 0);
    private final Pose point2Start = poseFactory.of(132.9, 133.3852, 0);
    private final Pose point2 = poseFactory.of(94.5593, 21.586, 90);
    private final Pose point3 = poseFactory.of(94.5356, 15.6285, 89.7722);
    private final Pose point4Start = poseFactory.of(94.5356, 15.6285, 90);
    private final Pose point4 = poseFactory.of(121.0493, 94.5467, 180);
    private final Pose point5 = poseFactory.of(126.7588, 94.5877, -179.5885);
    private final Pose point6Start = poseFactory.of(126.7588, 94.5877, -179.5885);
    private final Pose point6 = poseFactory.of(102.2521, 132.9806, 90);
    private final Pose point7 = poseFactory.of(133.9405, 41.1729, 90);

    private Timer timer;
    Robot r;
    //Robot r=new Robot(hardwareMap,follower,gamepad1, true, start);

    // Autonomous routine


    public Command autoRoutine() {
        return sequential(
                // instant(()->r.t.face(r.HiveLine, follower.pose())),

                waitMs(750),
                race(
                        waitMs(2000),
                        infinite(() -> {
                            r.t.face(r.HiveLine, follower.pose());
                            r.t.offset=Math.toRadians(0);
                            r.i.direction = 1;
                            r.i.lastdirection=1;
                            r.i.latchopen();
                            r.i.Transfer();
                            //r.shoot(follower.pose());
                        })
                ),
                instant(() -> r.i.intaking=true),
                instant(()->Constants.foresightConfig.maxPathSpeed.set(0.4)),
                follow(follower, path1()),
                instant(()->Constants.foresightConfig.maxPathSpeed.set(1.0)),
                waitMs(500),
                instant(() -> r.i.IntStop()),
                follow(follower, path2()),
                race(
                        waitMs(2000),
                        infinite(() -> {
                            r.t.face(r.HiveLine, follower.pose());
                            r.t.offset=Math.toRadians(0);
                            r.i.direction = 1;
                            r.i.lastdirection=1;
                            r.i.latchopen();
                            r.i.Transfer();
                            //r.shoot(follower.pose());
                        })
                ),
                instant(()->r.i.Flower=true),
                instant(()->r.i.intaking=true),
                follow(follower, path3()),
                race(
                        waitMs(2000),
                        infinite(() -> {
                            //r.poses();
                            r.i.direction = -1;
                            r.i.lastdirection=-1;
                            r.i.Flower=true;
                            r.i.intaking=true;
                            r.i.intake();
                        })
                ),

                waitMs(700),
                instant(()->r.i.intaking=false),
                instant(()->r.i.IntStop()),
                race(
                        waitMs(2000),
                        infinite(() -> {
                            //r.poses();
                            r.i.direction = 1;
                            r.t.offset=Math.toRadians(3);
                            r.i.lastdirection=1;
                            r.i.latchopen();
                            r.i.transfering=true;
                            //r.shoot(follower.pose());
                        })
                ),
                parallel(
                        follow(follower, path4()),
                        sequential(
                                waitMs(500),
                                instant(()->r.i.Flower=false)
                        )
                ),
                instant(()->r.i.Flower=true),
                instant(()->r.i.intaking=true),
                instant(()->r.i.intake()),
                instant(()->Constants.foresightConfig.maxPathSpeed.set(0.6)),
                follow(follower, path5()),
                instant(()->Constants.foresightConfig.maxPathSpeed.set(1.0)),
                waitMs(700),
                parallel(
                        follow(follower, path6()),
                        sequential(
                                waitMs(500),
                                instant(()->r.i.Flower=false),
                                instant(()->r.i.intaking=false)
                        )
                ),
                race(
                        waitMs(2000),
                        infinite(() -> {
                            //r.poses();
                            r.i.direction = 1;
                            r.t.offset=Math.toRadians(0);
                            r.i.lastdirection=1;
                            r.i.latchopen();
                            r.i.transfering=true;
                            //r.shoot(follower.pose());
                        })
                ),
                instant(()->r.i.IntStop()),
                instant(()->r.i.transfering=false),
                follow(follower, path7())
        );
    }

    @Override
    public void runOpMode() {
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        r = new Robot(hardwareMap, follower, gamepad1, true, start);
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

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());

            if (follower.currentPath() != null) {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
            }

            telemetry.update();
        }
    }


    public Path path1() {
        return Paths.line(start, point1).linear(start, point1);
    }

    public Path path2() {
        return Paths.line(point2Start, point2).linear(point2Start, point2);
    }

    public Path path3() {
        return Paths.line(point2, point3).reverseTangent();
    }

    public Path path4() {
        return Paths.line(point4Start, point4).linear(point4Start, point4);
    }

    public Path path5() {
        return Paths.line(point4, point5).reverseTangent();
    }

    public Path path6() {
        return Paths.line(point6Start, point6).linear(point6Start, point6);
    }

    public Path path7() {
        return Paths.line(point6, point7).constant(point7);
    }
}