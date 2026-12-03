import java.util.concurrent.CancellationException;
public final class WorkTask implements ThreadPool.NamedTask {
    public enum Mode { SLEEP, CPU, FAIL }
    private final Mode mode; private final int duration;
    public WorkTask(Mode mode,int duration){if(mode==null||duration<100||duration>15000)throw new IllegalArgumentException("Хугацаа 100–15000 мс; төрөл сонгоно.");this.mode=mode;this.duration=duration;}
    public String displayName(){return switch(mode){case SLEEP->"Хүлээлт";case CPU->"CPU";case FAIL->"Алдаа шалгах";};} public int plannedDurationMillis(){return duration;}
    public void run(){try{if(mode==Mode.FAIL)throw new IllegalStateException("Туршилтын алдаа");if(mode==Mode.SLEEP)Thread.sleep(duration);else {long end=System.nanoTime()+duration*1_000_000L;while(System.nanoTime()<end){if(Thread.currentThread().isInterrupted())throw new InterruptedException();Math.sqrt(System.nanoTime());}}}catch(InterruptedException e){Thread.currentThread().interrupt();throw new CancellationException("Тасалдсан");}}
}
