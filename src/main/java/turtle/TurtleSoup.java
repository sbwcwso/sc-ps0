/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package turtle;

import java.util.List;
import java.util.Random;
import java.util.function.BinaryOperator;
import java.util.function.Consumer;
import java.util.ArrayList;

public class TurtleSoup {

    private static final int DEGREE_90 = 90;
    private static final int DEGREE_180 = 180;
    private static final int DEGREE_360 = 360;

    /**
     * Draw a square.
     * 
     * @param turtle     the turtle context
     * @param sideLength length of each side
     */
    public static void drawSquare(Turtle turtle, int sideLength) {
        for (int i = 0, sides = 4; i < sides; i++) {
            turtle.forward(sideLength);
            turtle.turn(DEGREE_90);
        }
    }

    /**
     * Determine inside angles of a regular polygon.
     * 
     * There is a simple formula for calculating the inside angles of a polygon;
     * you should derive it and use it here.
     * 
     * @param sides number of sides, where sides must be > 2
     * @return angle in degrees, where 0 <= angle < 360
     */
    public static double calculateRegularPolygonAngle(int sides) {
        // see https://www.mathsisfun.com/geometry/interior-angles-polygons.html
        return (DEGREE_180 * (sides - 2)) / (double) sides;
    }

    /**
     * Determine number of sides given the size of interior angles of a regular
     * polygon.
     * 
     * There is a simple formula for this; you should derive it and use it here.
     * Make sure you *properly round* the answer before you return it (see
     * java.lang.Math).
     * HINT: it is easier if you think about the exterior angles.
     * 
     * @param angle size of interior angles in degrees, where 0 < angle < 180
     * @return the integer number of sides
     */
    public static int calculatePolygonSidesFromAngle(double angle) {
        // The sum of exterior angles of a polygon is 360°, see
        // https://shorturl.at/eiqA3
        return (int) Math.round(DEGREE_360 / (DEGREE_180 - angle));
    }

    /**
     * Given the number of sides, draw a regular polygon.
     * 
     * (0,0) is the lower-left corner of the polygon; use only right-hand turns to
     * draw.
     * 
     * @param turtle     the turtle context
     * @param sides      number of sides of the polygon to draw
     * @param sideLength length of each side
     */
    public static void drawRegularPolygon(Turtle turtle, int sides, int sideLength) {
        final double turningAngle = DEGREE_180 - calculateRegularPolygonAngle(sides);
        for (int i = 0; i < sides; i++) {
            turtle.forward(sideLength);
            turtle.turn(turningAngle);
        }
    }

    /**
     * Given the current direction, current location, and a target location,
     * calculate the heading
     * towards the target point.
     * 
     * The return value is the angle input to turn() that would point the turtle in
     * the direction of
     * the target point (targetX,targetY), given that the turtle is already at the
     * point
     * (currentX,currentY) and is facing at angle currentHeading. The angle must be
     * expressed in
     * degrees, where 0 <= angle < 360.
     *
     * HINT: look at http://en.wikipedia.org/wiki/Atan2 and Java's math libraries
     * 
     * @param currentHeading current direction as clockwise from north
     * @param currentX       current location x-coordinate
     * @param currentY       current location y-coordinate
     * @param targetX        target point x-coordinate
     * @param targetY        target point y-coordinate
     * @return adjustment to heading (right turn amount) to get to target point,
     *         must be 0 <= angle < 360
     */
    public static double calculateHeadingToPoint(double currentHeading, int currentX, int currentY, int targetX,
            int targetY) {
        double angleXDegree; // The angle between the line between the two points and the x-axis
        double angleYDegree; // The angle between the line between the two points and the y-axis
        double heading;

        angleXDegree = Math.atan2(targetY - currentY, targetX - currentX) *
                (DEGREE_180 / Math.PI); // from -180 ~ 180 degree

        angleYDegree = DEGREE_90 - angleXDegree;
        // Make sure angleYDegree is between [0, 360)
        if (angleYDegree < 0) {
            angleYDegree += DEGREE_360;
        }

        heading = angleYDegree - currentHeading;
        // Make sure heading is between [0, 360)
        if (heading < 0) {
            heading += DEGREE_360;
        }
        return heading;
    }

    /**
     * Given a sequence of points, calculate the heading adjustments needed to get
     * from each point
     * to the next.
     * 
     * Assumes that the turtle starts at the first point given, facing up (i.e. 0
     * degrees).
     * For each subsequent point, assumes that the turtle is still facing in the
     * direction it was
     * facing when it moved to the previous point.
     * You should use calculateHeadingToPoint() to implement this function.
     * 
     * @param xCoords list of x-coordinates (must be same length as yCoords)
     * @param yCoords list of y-coordinates (must be same length as xCoords)
     * @return list of heading adjustments between points, of size 0 if (# of
     *         points) == 0,
     *         otherwise of size (# of points) - 1
     */
    public static List<Double> calculateHeadings(List<Integer> xCoords, List<Integer> yCoords) {
        final int coordSize = xCoords.size();
        List<Double> headingAdjusments = new ArrayList<>();

        double currentHeading = 0;
        for (int i = 1; i < coordSize; i++) {
            int currentX = xCoords.get(i - 1);
            int currentY = yCoords.get(i - 1);
            int targetX = xCoords.get(i);
            int targetY = yCoords.get(i);

            double deltaHeading = calculateHeadingToPoint(currentHeading, currentX, currentY, targetX, targetY);
            headingAdjusments.add(deltaHeading);

            currentHeading += deltaHeading;
            // currentHeading is always greater than 0, but may be greater than 360
            currentHeading %= DEGREE_360;
        }
        return headingAdjusments;
    }

    /**
     * Draw your personal, custom art. // // // // // // // //
     * // // // // // // // //
     * Many interesting images can be drawn using the simple implementation of a //
     * // //
     * // // // //
     * // // // // // // //
     * turtle. For this // // // // // // // //
     * function, draw something interesting; the complexity can be as little or as
     * // //
     * // // // //
     * // // // // // // // //
     * much as you want. // // // // // // // //
     * // // // // // // // //
     * // // // //
     * // //
     * 
     * @param turtle the turtle context // // // // // // // //
     */
    public static void drawPersonalArt(Turtle turtle) {
        /** Draw a petal of the given angle. */
        Consumer<Integer> drawPetal = (angle) -> {
            final int steps = 120;
            final double stepAngleDegree = angle / (double) steps;
            final int stepLength = 2;
            for (int i = 0; i < 2; i++) { // Petal acrs on each side use one loop
                for (int j = 0; j < steps; j++) {
                    // For each step, draw a chord whose central angle is stepAngleDegree and whose
                    // length is stepLength. After this cycle is completed, we can get a circular
                    // arc whose central angle is the parameter angle
                    turtle.turn(stepAngleDegree);
                    turtle.forward(stepLength);
                }
                // Turn back to draw another side of petal in the first loop
                // Return to the original heading in the second loop
                turtle.turn(DEGREE_180 - angle);
            }
        };

        final PenColor[] colors = { PenColor.RED, PenColor.BLUE, PenColor.PINK, PenColor.GREEN, PenColor.ORANGE,
                PenColor.YELLOW, PenColor.MAGENTA };
        final int colorLength = colors.length;
        int index;
        final Random random = new Random();

        /** Generate a random int number from start(inclusive) to end(inclusive). */
        BinaryOperator<Integer> getIntRandomInRange = (start, end) -> (random.nextInt(end - start + 1) + start);

        final int petalNums = getIntRandomInRange.apply(6, 13);
        final int petalAngle = getIntRandomInRange.apply(30, 60);

        for (int i = 0; i < petalNums; i++) {
            index = random.nextInt(colorLength);
            turtle.color(colors[index]);
            drawPetal.accept(petalAngle);
            turtle.turn(DEGREE_360 / petalNums);
        }
    }

    /**
     * Main method.
     * 
     * This is the method that runs when you run "java TurtleSoup".
     * 
     * @param args unused
     */
    public static void main(String args[]) {
        DrawableTurtle turtle = new DrawableTurtle();

        // drawSquare(turtle, 40);
        // drawRegularPolygon(turtle, 13, 40);
        drawPersonalArt(turtle);
        // draw the window
        turtle.draw();
    }
}
