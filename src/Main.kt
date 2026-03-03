import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit
import kotlin.time.TimeSource.Monotonic


class MyThread(
    private var id: Int,
    private var step: Long
) : Thread() {
    @Volatile
    var letStop: Boolean = false


    fun stopThreadRandom(ms: Long, scheduler: ScheduledExecutorService) {
        println("Thread $id must be stopped after $ms ms")
        scheduler.schedule({ this.letStop = true }, ms, TimeUnit.MILLISECONDS)
    }

    override fun run() {
        var sum = 0L
        var count = 0L

        val startTime = Monotonic.markNow()
        while (!letStop) {
            sum += step
            count++
        }
        val worked = startTime.elapsedNow()
        println("Thread $id: Sum = $sum, Elements = $count, Worked = $worked")
    }
}

fun main() {
    //int cores = Runtime.getRuntime().availableProcessors();
    val scheduler = Executors.newScheduledThreadPool(1)

    val threads = ArrayList<MyThread>()

    val num = 30

    for (i in 1..num) {
        val randomNum = (Math.random() * 5).toLong() + 1
        val thread = MyThread(i, 3)
        thread.start();
        threads.add(thread)
        thread.stopThreadRandom(randomNum*1000, scheduler);
    }


//    for (thread in threads) {
//        thread.start()
//    }
//
//    for (thread in threads) {
//        val randomNum = (Math.random() * 5).toLong() + 1
//        thread.stopThreadRandom(randomNum * 1000, scheduler)
//    }


    for (thread in threads) {
        try {
            thread.join()
        } catch (`_`: InterruptedException) {
        }
    }
    scheduler.shutdown()

}