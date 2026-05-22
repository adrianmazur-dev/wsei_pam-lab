package pl.wsei.pam.lab06.data

import android.content.Context
import pl.wsei.pam.lab06.NotificationAlarmScheduler
import pl.wsei.pam.lab06.NotificationHandler

interface AppContainer {
    val todoTaskRepository: TodoTaskRepository
    val currentDateProvider: CurrentDateProvider
    val notificationHandler: NotificationHandler
    val notificationAlarmScheduler: NotificationAlarmScheduler
}

class AppDataContainer(private val context: Context) : AppContainer {
    override val todoTaskRepository: TodoTaskRepository by lazy {
        DatabaseTodoTaskRepository(
            dao = AppDatabase.getInstance(context).taskDao(),
            notificationAlarmScheduler = notificationAlarmScheduler
        )
    }

    override val currentDateProvider: CurrentDateProvider by lazy {
        SystemCurrentDateProvider()
    }

    override val notificationHandler: NotificationHandler by lazy {
        NotificationHandler(context)
    }

    override val notificationAlarmScheduler: NotificationAlarmScheduler by lazy {
        NotificationAlarmScheduler(context)
    }
}
