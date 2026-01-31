package `fun`.eternalblue.europaapi

import java.io.File
import org.bukkit.event.Listener
import org.bukkit.scheduler.BukkitTask

interface AiDirectorModuleContext {
    val descriptor: AiDirectorModuleDescriptor
    val dataFolder: File
    val classLoader: ClassLoader

    fun logInfo(message: String)
    fun logWarn(message: String)
    fun logError(message: String, throwable: Throwable? = null)

    fun registerListener(listener: Listener)
    fun runTask(task: Runnable): BukkitTask
    fun runTaskTimer(task: Runnable, delayTicks: Long, periodTicks: Long): BukkitTask
}
