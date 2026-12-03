import java.util.*;
import java.util.concurrent.*;

/** Educational fixed-size pool. All state transitions use one monitor. */
public final class ThreadPool {
    public static final int MAX_WORKERS=32, MAX_CAPACITY=1000;
    public enum TaskState { QUEUED,RUNNING,COMPLETED,FAILED,CANCELLED }
    public enum WorkerState { IDLE,RUNNING,STOPPED }
    public interface NamedTask extends Runnable { String displayName(); int plannedDurationMillis(); }
    public record TaskView(int id,String label,TaskState state,int workerId,int durationMillis,long startMillis,long finishMillis,String error) {}
    public record WorkerView(int id,WorkerState state,int currentTaskId,int completedTasks,long stoppedMillis) {}
    public record Event(long timeMillis,int workerId,int taskId,String kind,String detail) {}
    public record Snapshot(List<TaskView> tasks,List<WorkerView> workers,List<Event> events,List<Integer> queueTaskIds,int queueCapacity,int submitted,int queued,int running,int completed,int failed,int cancelled,boolean shuttingDown,boolean terminated,long elapsedMillis) {}
    private static final class Job {
        final int id; final Runnable action; final String label; final int duration;
        TaskState state=TaskState.QUEUED; int worker=-1; long start=-1,end=-1; String error="";
        Job(int id,Runnable action){this.id=id;this.action=action;label=action instanceof NamedTask n?n.displayName():"Runnable";duration=action instanceof NamedTask n?n.plannedDurationMillis():0;}
    }
    private final Object lock=new Object();
    private final ArrayDeque<Job> queue=new ArrayDeque<>();
    private final List<Job> history=new ArrayList<>();
    private final ArrayDeque<Event> log=new ArrayDeque<>();
    private final Thread[] threads; private final WorkerState[] states; private final int[] active,done; private final long[] stopped;
    private final int capacity; private final long origin=System.nanoTime(); private boolean closing; private int stoppedCount; private long finalTime;
    public ThreadPool(){this(3,100);} public ThreadPool(int n){this(n,100);}
    public ThreadPool(int n,int capacity){
        if(n<1||n>MAX_WORKERS||capacity<1||capacity>MAX_CAPACITY) throw new IllegalArgumentException("Ажиллагч 1–32, багтаамж 1–1000 байна.");
        this.capacity=capacity; threads=new Thread[n]; states=new WorkerState[n];active=new int[n];done=new int[n];stopped=new long[n]; Arrays.fill(states,WorkerState.IDLE);Arrays.fill(stopped,-1);
        for(int i=0;i<n;i++){final int k=i;threads[i]=new Thread(()->workerLoop(k),"ThreadPool-Worker-"+(i+1));threads[i].setDaemon(true);}
        for(Thread t:threads)t.start();
    }
    private long now(){return TimeUnit.NANOSECONDS.toMillis(System.nanoTime()-origin);}
    private void event(int w,int id,String kind,String detail){if(log.size()==4000)log.removeFirst();log.addLast(new Event(now(),w,id,kind,detail));}
    public void add(Runnable r){submit(r);}
    public int submit(Runnable r){if(r==null)throw new IllegalArgumentException("Ажил null байж болохгүй");synchronized(lock){if(closing)throw new RejectedExecutionException("Сан зогссон");if(queue.size()>=capacity)throw new RejectedExecutionException("Дараалал дүүрсэн");Job j=new Job(history.size()+1,r);history.add(j);queue.addLast(j);event(-1,j.id,"QUEUED",j.label);lock.notifyAll();return j.id;}}
    private void workerLoop(int i){
        try { while(true){
            Job j;
            synchronized(lock){
                while(queue.isEmpty()&&!closing){try{lock.wait();}catch(InterruptedException e){if(closing)return;}}
                if(closing)return;
                j=queue.removeFirst();j.state=TaskState.RUNNING;j.worker=i+1;j.start=now();states[i]=WorkerState.RUNNING;active[i]=j.id;event(i+1,j.id,"RUNNING","");
            }
            TaskState result=TaskState.COMPLETED;String error="";
            try{j.action.run();}catch(CancellationException e){result=TaskState.CANCELLED;error=String.valueOf(e.getMessage());}catch(Throwable e){result=TaskState.FAILED;error=e.toString();}
            synchronized(lock){j.end=now();j.state=result;j.error=error;if(result==TaskState.COMPLETED)done[i]++;event(i+1,j.id,result.name(),error);states[i]=WorkerState.IDLE;active[i]=0;}
            // A task owns its outcome; a normal return means COMPLETED. Clear stray interrupt before next job.
            Thread.interrupted();
        }}finally{synchronized(lock){states[i]=WorkerState.STOPPED;active[i]=0;stopped[i]=now();event(i+1,-1,"STOPPED","");if(++stoppedCount==threads.length)finalTime=now();lock.notifyAll();}}
    }
    public void shutdown(){synchronized(lock){if(closing)return;closing=true;while(!queue.isEmpty()){Job j=queue.removeFirst();j.state=TaskState.CANCELLED;j.end=now();j.error="Эхлэхээс өмнө цуцалсан";event(-1,j.id,"CANCELLED",j.error);}for(Thread t:threads)t.interrupt();lock.notifyAll();}}
    public boolean awaitTermination(long ms)throws InterruptedException{if(ms<0)throw new IllegalArgumentException();long deadline=System.nanoTime()+TimeUnit.MILLISECONDS.toNanos(ms);for(Thread t:threads){while(t.isAlive()){long remaining=deadline-System.nanoTime();if(remaining<=0)return false;t.join(Math.max(1,TimeUnit.NANOSECONDS.toMillis(remaining)));}}return true;}
    public boolean isShuttingDown(){synchronized(lock){return closing;}}
    public Snapshot getSnapshot(){synchronized(lock){List<TaskView> tasks=new ArrayList<>(history.size());int[] counts=new int[5];for(Job j:history){counts[j.state.ordinal()]++;tasks.add(new TaskView(j.id,j.label,j.state,j.worker,j.duration,j.start,j.end,j.error));}List<WorkerView> workers=new ArrayList<>();for(int i=0;i<threads.length;i++)workers.add(new WorkerView(i+1,states[i],active[i],done[i],stopped[i]));return new Snapshot(List.copyOf(tasks),List.copyOf(workers),List.copyOf(log),queue.stream().map(j->j.id).toList(),capacity,history.size(),counts[0],counts[1],counts[2],counts[3],counts[4],closing,stoppedCount==threads.length,stoppedCount==threads.length?finalTime:now());}}
}
