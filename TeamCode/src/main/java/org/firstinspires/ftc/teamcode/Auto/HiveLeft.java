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
import static com.pedropathing.ivy.groups.Groups.race;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.Hardware.Robot;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous(name = "HiveLeft", group = "Autonomous")
public class HiveLeft extends LinearOpMode {

    private Follower follower;
    Robot r;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(77.6047, 7.9584, 90);
    private final Pose path1 = poseFactory.of(94.6411, 24.9597, 90);
    private final Pose point2 = poseFactory.of(94.5787, 12.6964, 89.7084);
    private final Pose point3 = poseFactory.of(94.64, 24.96, 89.7135);
    private final Pose point4 = poseFactory.of(134.5078, 25.2087, 90);

    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
                waitMs(8000),
                race(
                        waitMs(2000),
                        infinite(() -> {
                            r.t.face(r.HiveLine, follower.pose());
                            r.t.offset = Math.toRadians(3);
                            r.i.direction = 1;
                            r.i.lastdirection = 1;
                            r.i.latchopen();
                            r.i.Transfer();
                            //r.shoot(follower.pose());
                        })
                ),
                instant(()->r.i.latchclose()),
                follow(follower, path1()),
                instant(() -> r.i.Flower = true),
                instant(() -> r.i.intaking = true),
                follow(follower, path2()),
                waitMs(750),
                instant(() -> r.i.IntStop()),
                race(
                        waitMs(2000),
                        infinite(() -> {
                            r.t.face(r.HiveLine, follower.pose());
                            r.t.offset = Math.toRadians(3);
                            r.i.direction = 1;
                            r.i.lastdirection = 1;
                            r.i.latchopen();
                            r.i.Transfer();
                            //r.shoot(follower.pose());
                        })
                ),
                instant(()->r.i.latchclose()),
                follow(follower, path3()),
                instant(()->r.i.Flower=false),
                follow(follower, path4())
        );
    }

    @Override
    public void runOpMode() {
        Scheduler.reset();
        GoBildaPinpointDriver pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");
        pinpoint.resetPosAndIMU();
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();
        r = new Robot(hardwareMap, follower, gamepad1, true, start);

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
        return Paths.line(start, path1).constant(path1);
    }

    public Path path2() {
        return Paths.line(path1, point2).reverseTangent();
    }

    public Path path3() {
        return Paths.line(point2, point3).tangent();
    }

    public Path path4() {
        return Paths.line(point3, point4).constant(point4);
    }
}
