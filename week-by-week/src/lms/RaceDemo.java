package lms;
public class RaceDemo{
    private static volatile int counter=0;
    private static final Object lock=new Object();
    private static void incrementUnsynchronized(){
        counter++;
    }
    private static void incrementSynchronized(){
        synchronized(lock){
            counter++;
        }
    }
    public static void main(String[] args) throws InterruptedException{
        int numberOfIncrements=1_000_000;
        counter = 0;
        Thread t1=new Thread(()->{
            for (int i=0;i<numberOfIncrements;i++){
                incrementUnsynchronized();
            }
        });
        Thread t2=new Thread(()->{
            for (int i=0;i<numberOfIncrements;i++){
                incrementUnsynchronized();
            }
        });
        t1.start();
        t2.start();
        t1.join();
        t2.join();
        System.out.println("Expected: 2000000");
        System.out.println("Unsynchronized: "+counter);
        counter=0;
        Thread t3=new Thread(()->{
            for (int i=0;i<numberOfIncrements;i++){
                incrementSynchronized();
            }
        });
        Thread t4=new Thread(()->{
            for (int i=0;i<numberOfIncrements;i++){
                incrementSynchronized();
            }
        });
        t3.start();
        t4.start();
        t3.join();
        t4.join();
        System.out.println("Synchronized: "+counter);
    }
}
