package com;

import java.lang.Runnable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;

public class Elevator {
    // Current position of the elevator
    private int currentFloor;

    // Current state/direction of the elevator (WAIT, GO_TO_REQUEST, UP, DOWN)
    private Direction direction;

    // Elevator id used for logging
    private int id;

    // Current destination floor (target)
    private int floorDestination;

    // Temporary list of requests when elevator goes to pickup floor
    private ArrayList<Request> requests;

    Elevator(int id){
        this.id = id;
        this.currentFloor = 1;
        this.direction = Direction.WAIT;
        this.floorDestination = this.currentFloor;
        this.requests = null;
    }

    public int getCurrentFloor(){
        return this.currentFloor;
    }

    public Direction getDirection(){
        return  this.direction;
    }

    // Assign a batch of requests that start from the same pickup floor
    public void setRequest(ArrayList<Request> requests){
        try {
            this.requests = requests;
            // First phase: go to the pickup floor
            this.direction = Direction.GO_TO_REQUEST;
            this.floorDestination = requests.get(0).getFloor();
        } catch (NullPointerException e){
            e.printStackTrace();
        }
    }

    // Adds a new request while elevator is moving (UP/DOWN)
    // In your model this only updates the final destination
    public void addRequest(Request newRequest){
        // If moving DOWN, choose the lowest destination
        if (direction.equals(Direction.DOWN) && newRequest.getFloorDestination() < floorDestination){
            floorDestination = newRequest.getFloorDestination();
        }
        // If moving UP, choose the highest destination
        else if (direction.equals(Direction.UP) && newRequest.getFloorDestination() > floorDestination){
            floorDestination = newRequest.getFloorDestination();
        }
    }

    // One simulation step: move by one floor towards destination
    public void move(){
        // If not waiting, move toward floorDestination
        if (!direction.equals(Direction.WAIT))
            if ((floorDestination - currentFloor) > 0)
                    currentFloor++;
            else if ((floorDestination - currentFloor) < 0)
                    currentFloor--;

        // If arrived to destination, update direction/state
        if (currentFloor == floorDestination){
            // If we were going to pickup floor, now compute passenger destination
            if (direction.equals(Direction.GO_TO_REQUEST)){
                Iterator<Request> iterator = requests.iterator();

                // Choose initial destination from first request
                int newDestination = iterator.next().getFloorDestination();

                // Among requests from the same pickup floor choose the farthest one
                while (iterator.hasNext()){
                    Request curr = iterator.next();
                    if (curr.getDirection().equals(Direction.UP)
                            && (curr.getFloorDestination() > newDestination)){
                        newDestination = curr.getFloorDestination();
                    }
                    else if (curr.getDirection().equals(Direction.DOWN)
                            && (curr.getFloorDestination() < newDestination)){
                        newDestination = curr.getFloorDestination();
                    }
                }

                // Now elevator will go to that destination
                floorDestination = newDestination;
                requests = null;

                // Set movement direction based on destination relative to current floor
                direction = (floorDestination - currentFloor) > 0 ? Direction.UP : Direction.DOWN;
            }
            else {
                // If reached destination in UP/DOWN phase, elevator becomes idle
                direction = Direction.WAIT;
            }
        }

        // Log elevator state
        System.out.println("Elevator #" + id + " on " + currentFloor
                + " to " + floorDestination + " (" + direction + ")");
    }
}
