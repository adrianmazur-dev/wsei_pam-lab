package pl.wsei.pam.lab06.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import pl.wsei.pam.lab06.NotificationAlarmScheduler
import pl.wsei.pam.lab06.TodoTask

interface TodoTaskRepository {
    fun getAllAsStream(): Flow<List<TodoTask>>
    fun getItemAsStream(id: Int): Flow<TodoTask?>
    suspend fun insertItem(item: TodoTask)
    suspend fun deleteItem(item: TodoTask)
    suspend fun updateItem(item: TodoTask)
}

class DatabaseTodoTaskRepository(
    private val dao: TodoTaskDao,
    private val notificationAlarmScheduler: NotificationAlarmScheduler
) : TodoTaskRepository {
    override fun getAllAsStream(): Flow<List<TodoTask>> {
        return dao.findAll().map { items ->
            items.map { it.toModel() }
        }
    }

    override fun getItemAsStream(id: Int): Flow<TodoTask?> {
        return dao.find(id).map { it?.toModel() }
    }

    override suspend fun insertItem(item: TodoTask) {
        dao.insertAll(TodoTaskEntity.fromModel(item))
        updateAlarm()
    }

    override suspend fun deleteItem(item: TodoTask) {
        dao.removeById(TodoTaskEntity.fromModel(item))
        updateAlarm()
    }

    override suspend fun updateItem(item: TodoTask) {
        dao.update(TodoTaskEntity.fromModel(item))
        updateAlarm()
    }

    private suspend fun updateAlarm() {
        val nearestUndone = dao.findNearestUndone()
        if (nearestUndone == null) {
            notificationAlarmScheduler.cancelAlarm()
        } else {
            notificationAlarmScheduler.scheduleRepeatingAlarm(nearestUndone.deadline)
        }
    }
}
