package com;

import java.lang.Runnable;
import java.util.ArrayList;

public class Generator implements Runnable{
    // Shared list of requests (shared resource between threads)
    private final ArrayList<Request> listOfRequests;

    // Flag to stop the generator loop
    private boolean isWork;

    // Maximum floor value for random request generation
    private int max_floor;

    public Generator(ArrayList<Request> list, int max_floor){
        this.listOfRequests = list;
        this.isWork = true;
        this.max_floor = max_floor;
    }

    public void stop(){
        isWork = false;
    }

    @Override
    public void run(){
        // Infinite loop until stop() is called
        while (this.isWork){
            // Create a new random request
            Request request = new Request(this.max_floor);

            // Add request to the shared list in a critical section
            synchronized (listOfRequests) {
                listOfRequests.add(request);
                System.out.println("from: " + request.getFloor()
                        + "  to: " + request.getFloorDestination()
                        + " " + request.getDirection());
            }
             // Sleep to simulate random time between requests
            try {
                Thread.sleep(1500 + (int)(Math.random() * 4000));

            } catch (InterruptedException e) {
            }
        }
    }
}
