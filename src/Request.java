package com;

public class Request {
    // Pickup floor
    private int floor;

    // Direction of movement (UP/DOWN)
    private Direction direction;

    // Destination floor
    private int floorDestination;

    // Maximum floor (used to generate random values)
    private int max_floor = 10;

    public Request(int max_floor){
        this.max_floor = max_floor;

        // Random pickup floor in [1..max_floor]
        this.floor = (int)(Math.random() * max_floor) + 1;

        // Generate destination different from pickup
        floorDestination = floor;
        while (floor == floorDestination)
            floorDestination = (int)(Math.random() * max_floor) + 1;

        // Determine direction based on destination relative to pickup
        direction = (floorDestination - floor) > 0 ? Direction.UP : Direction.DOWN;
    }

    public int getFloor() {
        return floor;
    }

    public Direction getDirection() {
        return direction;
    }

    public int getFloorDestination() {
        return floorDestination;
    }
}
