package com;

import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    public static void main(String[] args){
        // Read simulation parameters from console.
        Scanner scanner = new Scanner(System.in);

        System.out.println("Enter a number of floors:");
        int floors = scanner.nextInt();

        System.out.println("Enter a number of elevators");
        int elevators = scanner.nextInt();

        // Shared list of requests .
        ArrayList<Request> list = new ArrayList<>();

        // Controller takes requests from the shared list and assigns them to elevators
        Controller controller = new Controller(list, elevators);

        // Generator produces random requests and pushes them into the shared list
        Generator generator = new Generator(list, floors);

        // Start both threads
        Thread threadGenerator = new Thread(generator);
        Thread threadController = new Thread(controller);

        threadGenerator.start();
        threadController.start();

        // Wait for threads to finish.
        try{
            threadController.join();
            threadGenerator.join();
        }catch (InterruptedException e){
            e.printStackTrace();
        }
    }
}
