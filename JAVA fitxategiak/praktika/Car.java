package praktika;

public class Car extends Thread {
    private int id;
    private Frame frame;
    private int speed;
    private int waitTime;
    private boolean isInIntersection = false;
    private boolean isMoving = false;
    private long lastStateChangeTime = 0;
    private static final long STATE_CHANGE_COOLDOWN = 2000;

    private static boolean[] carsReady = {false, false, false, false};
    private static boolean[] carsInIntersection = {false, false, false, false};
    private static int deadlockCounter = 0;

    private enum CarState {
        APPROACHING, 
        READY,       
        WAITING,     
        PASSING     
    }

    private CarState currentState = CarState.APPROACHING;
    private String waitingMessage = "Itxaroten";

    private final int[] originalX;
    private final int[] originalY;
    private final int[] readyX;
    private final int[] readyY;
    private final int[] waitingX;
    private final int[] waitingY;

    public Car(int id, int speed, Frame frame) {
        this.id = id;
        this.speed = speed;
        this.frame = frame;
        this.waitTime = 0;
        
        originalX = new int[]{50, 700, 470, 300};
        originalY = new int[]{450, 280, 700, 50};
        
        readyX = new int[4];
        readyY = new int[4];
        
        waitingX = new int[4];
        waitingY = new int[4];
        
        for (int i = 0; i < 4; i++) {
            switch (i) {
                case 0:
                    readyX[i] = originalX[i] + 15;
                    readyY[i] = originalY[i];
                    waitingX[i] = originalX[i] - 15;
                    waitingY[i] = originalY[i];
                    break;
                case 1:
                    readyX[i] = originalX[i] - 15;
                    readyY[i] = originalY[i];
                    waitingX[i] = originalX[i] + 15;
                    waitingY[i] = originalY[i];
                    break;
                case 2:
                    readyX[i] = originalX[i];
                    readyY[i] = originalY[i] - 15;
                    waitingX[i] = originalX[i];
                    waitingY[i] = originalY[i] + 15;
                    break;
                case 3:
                    readyX[i] = originalX[i];
                    readyY[i] = originalY[i] + 15;
                    waitingX[i] = originalX[i];
                    waitingY[i] = originalY[i] - 15;
                    break;
            }
        }
    }

    private void sleep(int time) {
        try {
            Thread.sleep(time);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    private int getRightCarId() {
        switch (id) {
            case 0: return 2;
            case 1: return 3;
            case 2: return 1;
            case 3: return 0;
            default: return -1;
        }
    }

    private int getFrontCarId() {
        return -1; 
    }

    private int getOppositeCarId() {
        switch (id) {
            case 0: return 1;
            case 1: return 0;
            case 2: return 3;
            case 3: return 2;
            default: return -1;
        }
    }

    private synchronized boolean canEnterIntersection() {
        int rightCarId = getRightCarId();
        int oppositeCarId = getOppositeCarId(); 

        for (int i = 0; i < 4; i++) {
            if (carsInIntersection[i]) {                   
                if (i != id && i != oppositeCarId) {
                    return false;
                }
            }
        }
        
        String rightCarStatus = frame.panel.getCarStatus(rightCarId);
        if (rightCarStatus != null && rightCarStatus.startsWith("Prest")) {
            return false;
        }
        
        int readyCount = 0;
        for (boolean ready : carsReady) {
            if (ready) readyCount++;
        }
        
        if (readyCount >= 2) {
            deadlockCounter++;
            double backoffChance = 0.2 + (deadlockCounter * 0.1);
            if (backoffChance > 0.8) backoffChance = 0.8;
            
            if (Math.random() < backoffChance) {
                deadlockCounter = 0;
                return false;
            }
        } else {
            deadlockCounter = 0;
        }
        
        return true;
    }

    private boolean canChangeState() {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastStateChangeTime > STATE_CHANGE_COOLDOWN) {
            lastStateChangeTime = currentTime;
            return true;
        }
        return false;
    }

    private void moveTo(int targetX, int targetY) {
        isMoving = true;
        int currentX = frame.panel.getCarX(id);
        int currentY = frame.panel.getCarY(id);
        int steps = 10;
        
        double stepX = (targetX - currentX) / (double)steps;
        double stepY = (targetY - currentY) / (double)steps;
        
        for (int i = 0; i < steps; i++) {
            currentX = (int)(frame.panel.getCarX(id) + stepX);
            currentY = (int)(frame.panel.getCarY(id) + stepY);
            frame.panel.updateCarPosition(id, currentX, currentY);
            sleep(25);
        }
        
        frame.panel.updateCarPosition(id, targetX, targetY);
        isMoving = false;
    }

    private synchronized void setReady() {
        if (!isMoving && canChangeState()) {
            currentState = CarState.READY;
            carsReady[id] = true;
            frame.panel.setCarStatus(id, "Prest");
            moveTo(readyX[id], readyY[id]);
            notifyAll();
        }
    }

    private synchronized boolean tryEnterIntersection() {
        if (currentState == CarState.READY && canEnterIntersection() && !isMoving) {
            if (canChangeState()) {
                currentState = CarState.PASSING;
                carsReady[id] = false;
                carsInIntersection[id] = true;
                isInIntersection = true;
                frame.panel.setCarStatus(id, "Pasatzen!");
                notifyAll();
                return true;
            }
        }
        return false;
    }

    private synchronized void setWaiting() {
        if (!isMoving && currentState == CarState.READY && canChangeState()) {
            currentState = CarState.WAITING;
            carsReady[id] = false;
            int rightCarId = getRightCarId();
            
            waitingMessage = "Itxaroten";
            if (carsReady[rightCarId]) {
                waitingMessage += " (Eskuina: " + rightCarId + ")";
            }
            
            frame.panel.setCarStatus(id, waitingMessage);
            moveTo(waitingX[id], waitingY[id]);
            notifyAll();
        }
    }

    private synchronized void updateWaitingStatus() {
        if (!isMoving && currentState == CarState.WAITING) {
            String currentStatus = waitingMessage;
            
            if (waitTime > 1500) {
                currentStatus += " ...";
            } else if (waitTime > 700) {
                currentStatus += " ..";
            } else {
                currentStatus += " .";
            }
            
            frame.panel.setCarStatus(id, currentStatus);
            
            if ((waitTime > 1500 && Math.random() < 0.2 && canChangeState()) || 
                (waitTime > 3000 && canChangeState())) {
                currentState = CarState.READY;
                carsReady[id] = true;
                frame.panel.setCarStatus(id, "Prest");
                moveTo(readyX[id], readyY[id]);
                notifyAll();
            }
        }
    }

    private synchronized void exitIntersection() {
        carsInIntersection[id] = false;
        isInIntersection = false;
        frame.panel.setCarStatus(id, "Bukatu da!");
        notifyAll();
    }

    @Override
    public void run() {
        sleep(500 + (int)(Math.random() * 1500));
        
        while (true) {
            currentState = CarState.APPROACHING;
            frame.panel.setCarStatus(id, "Hurbiltzen...");
            sleep(300 + (int)(Math.random() * 500));
            
            setReady();
            
            waitTime = 0;
            boolean backingOff = false;
            
            while (!isInIntersection) {
                if (backingOff) {
                    synchronized (this) {
                        if (!isMoving && canChangeState()) {
                            currentState = CarState.WAITING;
                            carsReady[id] = false;
                            frame.panel.setCarStatus(id, "Atzera!");
                            moveTo(waitingX[id], waitingY[id]);
                            sleep(400 + (int)(Math.random() * 600));
                            
                            currentState = CarState.READY;
                            carsReady[id] = true;
                            frame.panel.setCarStatus(id, "Prest");
                            moveTo(readyX[id], readyY[id]);
                            backingOff = false;
                            notifyAll();
                        }
                    }
                    continue;
                }
                
                synchronized (this) {
                    if (tryEnterIntersection()) {
                        break;
                    } else if (!isMoving) {
                        if (currentState == CarState.READY) {
                            setWaiting();
                            waitTime = 0;
                        } 
                        else if (currentState == CarState.WAITING) {
                            waitTime += 100;
                            updateWaitingStatus();
                            
                            if (waitTime > 3000 && Math.random() < 0.1 && canChangeState()) {
                                backingOff = true;
                            }
                        }
                    }
                    
                    try {
                        wait(300 + (int)(Math.random() * 300));
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            }
            
            int currentX = frame.panel.getCarX(id);
            int currentY = frame.panel.getCarY(id);
            int targetX, targetY;
            
            switch (id) {
                case 0:
                    targetX = 700;
                    targetY = currentY;
                    break;
                case 1:
                    targetX = 50;
                    targetY = currentY;
                    break;
                case 2:
                    targetX = currentX;
                    targetY = 50;
                    break;
                case 3:
                    targetX = currentX;
                    targetY = 700;
                    break;
                default:
                    targetX = currentX;
                    targetY = currentY;
            }
            
            while (!reachedDestination(currentX, currentY, targetX, targetY)) {
                int currentSpeed = speed + (int)(Math.random() * 10) - 5;
                if (currentSpeed < 15) currentSpeed = 15;
                
                switch (id) {
                    case 0:
                        currentX += 5;
                        break;
                    case 1:
                        currentX -= 5;
                        break;
                    case 2:
                        currentY -= 5;
                        break;
                    case 3:
                        currentY += 5;
                        break;
                }
                
                frame.panel.updateCarPosition(id, currentX, currentY);
                sleep(currentSpeed);
            }
            
            exitIntersection();
            
            sleep(500 + (int)(Math.random() * 1500));
            
            frame.panel.resetCarPosition(id);
            sleep(800 + (int)(Math.random() * 2000));
        }
    }

    private boolean reachedDestination(int currentX, int currentY, int targetX, int targetY) {
        switch (id) {
            case 0: return currentX >= targetX;
            case 1: return currentX <= targetX;
            case 2: return currentY <= targetY;
            case 3: return currentY >= targetY;
            default: return false;
        }
    }
}