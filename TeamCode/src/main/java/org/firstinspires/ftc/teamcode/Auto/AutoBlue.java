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

    private final Pose start = poseFactory.of(87.1435, 133.4205, 0);
    private final Pose point1 = poseFactory.of(132.9, 133.3852, 0);
    private final Pose point2Start = poseFactory.of(132.9, 133.3852, 0);
    private final Pose point2 = poseFactory.of(95.4, 12.28, 90);
    private final Pose point3Start = poseFactory.of(93.8822, 9.0609, 90);
    private final Pose point3 = poseFactory.of(126.8, 95.42, 180);
    private final Pose point4Start = poseFactory.of(131.2048, 97.4241, 170);
    private final Pose point4 = poseFactory.of(102.2521, 132.9806, 90);
    private final Pose point5 = poseFactory.of(133.3807, 42.6453, 90);
    private Timer timer;
    Robot r;
    //Robot r=new Robot(hardwareMap,follower,gamepad1, true, start);

    // Autonomous routine




    public Command autoRoutine() {
        return sequential(
                instant(() ->{
                    r.poses();
                    r.i.latchopen();
                    r.i.Transfer();
                    r.t.face(r.HiveLine, follower.pose());
                        }),
                follow(follower, path1()),
                follow(follower, path2()),
                follow(follower, path3()),
                follow(follower, path4()),
                follow(follower, path5())
        );
    }

    @Override
    public void runOpMode() {
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        Robot r = new Robot(hardwareMap,follower,gamepad1, true, start);
        follower.setPose(start);

        follower.update();

        waitForStart();
        schedule(autoRoutine());

        while (opModeIsActive()) {
            follower.update();
            Scheduler.execute();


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
        return Paths.line(point3Start, point3).linear(point3Start, point3);
    }

    public Path path4() {
        return Paths.line(point4Start, point4).linear(point4Start, point4);
    }

    public Path path5() {
        return Paths.line(point4, point5).constant(point5);
    }
}
