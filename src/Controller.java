package com;

import java.lang.Runnable;
import java.util.ArrayList;
import java.util.Iterator;

public class Controller implements Runnable{
    private final ArrayList<Request> listOfRequests;
    private ArrayList<Elevator> listOfElevators;
    private ArrayList<Thread> listOfThreads;
    boolean isWork;
    private int numOfElevators;
    private int maxFloor;

    public Controller(ArrayList<Request> list, int elevators, int maxFloor){
        this.listOfRequests = list;
        this.numOfElevators = elevators;
        this.maxFloor = maxFloor;
        this.listOfElevators = new ArrayList<>();
        this.listOfThreads = new ArrayList<>();
        for (int i = 0; i < numOfElevators; i ++){
            Elevator elevator = new Elevator(i + 1, this.maxFloor);
            Thread thread = new Thread(elevator);
            this.listOfElevators.add(elevator);
            this.listOfThreads.add(thread);
        }
        isWork = true;
    }

    public void stop(){
        isWork = false;
        Iterator<Elevator> elevatorIterator = listOfElevators.iterator();
        while (elevatorIterator.hasNext()){
            elevatorIterator.next().stop();
        }
        Iterator<Thread> threadIterator = listOfThreads.iterator();
        while (threadIterator.hasNext()){
            threadIterator.next().interrupt();
        }
    }

    @Override
    public void run(){
        Iterator<Thread> startIterator = listOfThreads.iterator();
        while (startIterator.hasNext()){
            startIterator.next().start();
        }

        while (isWork) {
            synchronized (listOfRequests) {
                distributeRequestsToMovingElevators();
                distributeRequestsToFreeElevators();
            }

            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }

            System.out.println();
        }
    }

    private void distributeRequestsToMovingElevators(){
        Iterator<Elevator> elevatorIterator = listOfElevators.iterator();
        while (elevatorIterator.hasNext()){
            Elevator elevator = elevatorIterator.next();
            if (elevator.getDirection().equals(Direction.UP) || elevator.getDirection().equals(Direction.DOWN)){
                ArrayList<Request> requestsOnCurrentFloor = this.popFromFloor(elevator.getCurrentFloor(), elevator.getDirection());
                Iterator<Request> iterator = requestsOnCurrentFloor.iterator();
                while (iterator.hasNext()){
                    elevator.addRequest(iterator.next());
                }
            }
        }
    }

    private void distributeRequestsToFreeElevators(){
        while (!listOfRequests.isEmpty()){
            Request firstRequest = listOfRequests.get(0);
            Elevator freeElevator = this.findBestFreeElevator(firstRequest.getFloor());
            if (freeElevator == null){
                return;
            }

            Request request = this.popRequest();
            if (request == null){
                return;
            }

            ArrayList<Request> requestsOnTheSameFloor = this.popFromFloor(request.getFloor(), request.getDirection());
            requestsOnTheSameFloor.add(request);

            System.out.println("Controller: assign request from " + request.getFloor() + " to " + request.getFloorDestination() + " to Elevator #" + freeElevator.getId());
            freeElevator.setRequest(requestsOnTheSameFloor);
        }
    }

    private Elevator findBestFreeElevator(int requestFloor){
        Elevator result = null;
        int bestDistance = Integer.MAX_VALUE;

        Iterator<Elevator> iterator = listOfElevators.iterator();
        while (iterator.hasNext()){
            Elevator elevator = iterator.next();
            if (elevator.getDirection().equals(Direction.WAIT)){
                int distance = Math.abs(elevator.getCurrentFloor() - requestFloor);
                if (distance < bestDistance){
                    bestDistance = distance;
                    result = elevator;
                }
            }
        }

        return result;
    }

    public synchronized Request popRequest(){
        Request request = null;
        if (!this.listOfRequests.isEmpty()){
            Iterator<Request> iterator = this.listOfRequests.iterator();
            request = iterator.next();
            iterator.remove();
        }
        return request;
    }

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
