package com.logistream.service;

import com.logistream.common.AppLogger;
import java.util.concurrent.*;

public class BackgroundProcessor implements AutoCloseable {
    private final ExecutorService pool=Executors.newFixedThreadPool(2);
    public void submitReportTask(Runnable task){pool.submit(()->{AppLogger.log("Background task started");try{task.run();}finally{AppLogger.log("Background task finished");}});}
    @Override public void close(){pool.shutdown();try{if(!pool.awaitTermination(3,TimeUnit.SECONDS))pool.shutdownNow();}catch(InterruptedException e){pool.shutdownNow();Thread.currentThread().interrupt();}}
}
