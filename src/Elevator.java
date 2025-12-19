package com;

import java.lang.Runnable;
import java.util.ArrayList;
import java.util.Iterator;

public class Elevator implements Runnable{
    private int currentFloor;
    private Direction direction;
    private String status;
    private int id;
    private int maxFloor;
    private int floorDestination;
    private ArrayList<Request> requests;
    private ArrayList<Integer> targets;
    private boolean isWork;
    private boolean stopOnCurrentFloor;

    Elevator(int id, int maxFloor){
        this.id = id;
        this.maxFloor = maxFloor;
        this.currentFloor = 1;
        this.direction = Direction.WAIT;
        this.status = "IDLE";
        this.floorDestination = this.currentFloor;
        this.requests = null;
        this.targets = new ArrayList<>();
        this.isWork = true;
        this.stopOnCurrentFloor = false;
    }

    public int getId(){
        return this.id;
    }

    public synchronized int getCurrentFloor(){
        return this.currentFloor;
    }
    public synchronized Direction getDirection(){
        return this.direction;
    }
    public synchronized String getStatus(){
        return this.status;
    }

    public void stop(){
        this.isWork = false;
    }

    public synchronized void setRequest(ArrayList<Request> requests){
        if (requests == null || requests.isEmpty()){
            return;
        }
        this.requests = requests;
        this.direction = Direction.GO_TO_REQUEST;
        this.status = "MOVING";
        this.floorDestination = requests.get(0).getFloor();
    }

    public synchronized void addRequest(Request newRequest){
        if (newRequest == null){
            return;
        }

        int targetFloor = newRequest.getFloorDestination();
        if (targetFloor < 1 || targetFloor > maxFloor){
            return;
        }

        if (!containsTarget(targetFloor)){
            this.targets.add(targetFloor);
        }

        if ((this.direction.equals(Direction.UP) || this.direction.equals(Direction.DOWN)) && newRequest.getFloor() == this.currentFloor){
            this.stopOnCurrentFloor = true;
        }

        if (this.direction.equals(Direction.GO_TO_REQUEST)){
            return;
        }

        if (this.direction.equals(Direction.UP)){
            if (targetFloor > this.currentFloor && targetFloor < this.floorDestination){
                this.floorDestination = targetFloor;
            }
        }
        else if (this.direction.equals(Direction.DOWN)){
            if (targetFloor < this.currentFloor && targetFloor > this.floorDestination){
                this.floorDestination = targetFloor;
            }
        }
    }

    private boolean containsTarget(int floor){
        for (int i = 0; i < targets.size(); i++){
            if (targets.get(i) == floor){
                return true;
            }
        }
        return false;
    }

    @Override
    public void run(){
        while (isWork){
            move();
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    public void move(){
        Direction localDirection;
        int localCurrentFloor;
        int localDestination;
        boolean localStopFlag;

        synchronized (this){
            localDirection = direction;
            localCurrentFloor = currentFloor;
            localDestination = floorDestination;
            localStopFlag = stopOnCurrentFloor;
            stopOnCurrentFloor = false;
        }

        if (localDirection.equals(Direction.WAIT)){
            System.out.println("Elevator #" + id + " on " + currentFloor + " to " + floorDestination + " (" + direction + ") status=" + status);
            return;
        }

        if (localStopFlag){
            arriveAndOpenDoors();
        }

        if ((localDestination - localCurrentFloor) > 0){
            synchronized (this){
                currentFloor++;
                status = "MOVING";
                if (!direction.equals(Direction.GO_TO_REQUEST)){
                    direction = Direction.UP;
                }
            }
        }
        else if ((localDestination - localCurrentFloor) < 0){
            synchronized (this){
                currentFloor--;
                status = "MOVING";
                if (!direction.equals(Direction.GO_TO_REQUEST)){
                    direction = Direction.DOWN;
                }
            }
        }

        synchronized (this){
            if (currentFloor < 1){
                currentFloor = 1;
            }
            if (currentFloor > maxFloor){
                currentFloor = maxFloor;
            }
        }

        if (currentFloor == floorDestination){
            arriveAndOpenDoors();

            if (direction.equals(Direction.GO_TO_REQUEST)){
                takePassengersFromRequestList();
                chooseNextDestination();
            }
            else{
                removeServedTarget();
                chooseNextDestination();
            }
        }

        System.out.println("Elevator #" + id + " on " + currentFloor + " to " + floorDestination + " (" + direction + ") status=" + status);
    }

    private void arriveAndOpenDoors(){
        synchronized (this){
            status = "STOP";
        }

        System.out.println("Elevator #" + id + " arrived on floor " + currentFloor);
        System.out.println("Elevator #" + id + " doors opening on floor " + currentFloor);
        sleepSilently(600);
        System.out.println("Elevator #" + id + " doors closing on floor " + currentFloor);
        sleepSilently(600);

        synchronized (this){
            if (direction.equals(Direction.WAIT)){
                status = "IDLE";
            }
            else{
                status = "MOVING";
            }
        }
    }

    private void takePassengersFromRequestList(){
        ArrayList<Request> localRequests = null;
        synchronized (this){
            localRequests = this.requests;
            this.requests = null;
        }

        if (localRequests == null){
            return;
        }

        Iterator<Request> iterator = localRequests.iterator();
        while (iterator.hasNext()){
            Request request = iterator.next();
            addRequest(request);
        }
    }

    private void removeServedTarget(){
        synchronized (this){
            Iterator<Integer> iterator = targets.iterator();
            while (iterator.hasNext()){
                int floor = iterator.next();
                if (floor == currentFloor){
                    iterator.remove();
                    break;
                }
            }
        }
    }

    private void chooseNextDestination(){
        synchronized (this){
            if (targets.isEmpty()){
                direction = Direction.WAIT;
                status = "IDLE";
                floorDestination = currentFloor;
                return;
            }

            if (direction.equals(Direction.GO_TO_REQUEST)){
                floorDestination = chooseNearestTarget();
                direction = (floorDestination - currentFloor) > 0 ? Direction.UP : Direction.DOWN;
                status = "MOVING";
                return;
            }

            if (direction.equals(Direction.UP)){
                int nextAbove = Integer.MAX_VALUE;
                int nextBelow = Integer.MIN_VALUE;

                for (int i = 0; i < targets.size(); i++){
                    int floor = targets.get(i);
                    if (floor > currentFloor && floor < nextAbove){
                        nextAbove = floor;
                    }
                    if (floor < currentFloor && floor > nextBelow){
                        nextBelow = floor;
                    }
                }

                if (nextAbove != Integer.MAX_VALUE){
                    floorDestination = nextAbove;
                    status = "MOVING";
                    return;
                }

                direction = Direction.DOWN;
                floorDestination = nextBelow;
                status = "MOVING";
                return;
            }

            if (direction.equals(Direction.DOWN)){
                int nextBelow = Integer.MIN_VALUE;
                int nextAbove = Integer.MAX_VALUE;

                for (int i = 0; i < targets.size(); i++){
                    int floor = targets.get(i);
                    if (floor < currentFloor && floor > nextBelow){
                        nextBelow = floor;
                    }
                    if (floor > currentFloor && floor < nextAbove){
                        nextAbove = floor;
                    }
                }

                if (nextBelow != Integer.MIN_VALUE){
                    floorDestination = nextBelow;
                    status = "MOVING";
                    return;
                }

                direction = Direction.UP;
                floorDestination = nextAbove;
                status = "MOVING";
            }
        }
    }

    private int chooseNearestTarget(){
        int nearest = targets.get(0);
        int nearestDistance = Math.abs(nearest - currentFloor);

        for (int i = 1; i < targets.size(); i++){
            int candidate = targets.get(i);
            int candidateDistance = Math.abs(candidate - currentFloor);
            if (candidateDistance < nearestDistance){
                nearestDistance = candidateDistance;
                nearest = candidate;
            }
        }

        return nearest;
    }

    private void sleepSilently(int millis){
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
