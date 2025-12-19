package com;

import java.lang.Runnable;
import java.util.ArrayList;
import java.util.Iterator;

public class Controller implements Runnable{
    // Shared list of requests
    private final ArrayList<Request> listOfRequests;

    // List of elevators managed by the controller
    private ArrayList<Elevator> listOfElevators;

    // Flag to stop the controller loop
    boolean isWork;

    // Number of elevators
    private int numOfElevators;

    public Controller(ArrayList<Request> list, int elevators){
        this.listOfRequests = list;
        this.numOfElevators = elevators;

        // Create elevators
        this.listOfElevators = new ArrayList<>();
        for (int i = 0; i < numOfElevators; i ++){
            this.listOfElevators.add(new Elevator(i + 1));
        }

        isWork = true;
    }

    public void stop(){
        isWork = false;
    }

    @Override
    public void run(){
        // Main loop: assign requests and move each elevator step-by-step
        while (isWork) {
            Iterator<Elevator> iter = listOfElevators.iterator();

            // Process each elevator sequentially inside one controller thread
            while (iter.hasNext()) {
                Elevator elevator = iter.next();

                
                if (!listOfRequests.isEmpty()) {
                    synchronized (listOfRequests) {
                        // If elevator is idle give it the oldest request in the queue
                        if (elevator.getDirection() == Direction.WAIT) {
                            Request request = this.popRequest();

                            // Take all requests from the same floor with the same direction
                            ArrayList<Request> requestsOnTheSameFloor =
                                    this.popFromFloor(request.getFloor(), request.getDirection());
                            requestsOnTheSameFloor.add(request);

                            // Assign this batch of requests to elevator.
                            elevator.setRequest(requestsOnTheSameFloor);

                        // If elevator is moving UP/DOWN, it can "pick up" requests on current floor
                        } else if (elevator.getDirection().equals(Direction.UP)
                                || elevator.getDirection().equals(Direction.DOWN)) {

                            ArrayList<Request> requestsOnCurrentFloor =
                                    this.popFromFloor(elevator.getCurrentFloor(), elevator.getDirection());

                            Iterator<Request> iterator = requestsOnCurrentFloor.iterator();
                            while (iterator.hasNext()) {
                                // Add request to elevator (updates destination)
                                elevator.addRequest(iterator.next());
                            }
                        }
                    }
                }

                // Move elevator by one floor (or keep it idle).
                elevator.move();
            }

            // Sleep between iterations to slow down simulation output.
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            // Blank line to separate iterations in console output
            System.out.println();
        }
    }

    // Removes and returns the first request in the list 
    public synchronized Request popRequest(){
        Request request = null;
        if (!this.listOfRequests.isEmpty()){
            Iterator<Request> iterator = this.listOfRequests.iterator();
            request = iterator.next();
            iterator.remove();
        }
        return request;
    }

    // Removes and returns all requests with a specific floor and direction
    public synchronized ArrayList<Request> popFromFloor(int floor, Direction direction){
        ArrayList<Request> resultList = new ArrayList<>();
        Iterator<Request> iterator = listOfRequests.iterator();

        while (iterator.hasNext()){
            Request request = iterator.next();
            if (request.getFloor() == floor && request.getDirection().equals(direction)){
                resultList.add(request);
                iterator.remove();
            }
        }

        return resultList;
    }
}
