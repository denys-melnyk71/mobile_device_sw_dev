package com.example.batterystorage.battery

/**
 * Локальне джерело даних (імітація локальної БД / кешу у пам'яті).
 * Відповідає виключно за CRUD-операції над локальним списком записів Battery Storage
 * та не містить мережевої або UI-логіки.
 */
class LocalBatteryDataSource {

    // Внутрішній список записів для локального кешування
    private val cache = mutableListOf<BatteryStorageRecord>()

    /** Повертає копію списку, щоб запобігти неконтрольованим мутаціям ззовні. */
    fun getAll(): List<BatteryStorageRecord> = cache.toList()

    /** Додає новий запис у локальне сховище. */
    fun insert(item: BatteryStorageRecord) {
        cache.add(item)
    }

    /** Оновлює існуючий запис за id. */
    fun update(item: BatteryStorageRecord) {
        cache.replaceAll { existing -> if (existing.id == item.id) item else existing }
    }

    /** Видаляє запис за id. */
    fun delete(id: Int) {
        cache.removeIf { it.id == id }
    }

    /** Пошук запису за ідентифікатором. */
    fun findById(id: Int): BatteryStorageRecord? = cache.find { it.id == id }

    /** Повністю очищає локальний кеш перед перезаписом актуальними даними. */
    fun clear() {
        cache.clear()
    }

    /**
     * Фільтрує записи за назвою блоку/слоту або режимом роботи (нечутливо до регістру).
     */
    fun filterByQuery(query: String): List<BatteryStorageRecord> {
        if (query.isBlank()) return getAll()
        return cache.filter { record ->
            record.unitName.contains(query, ignoreCase = true) ||
                    record.mode.contains(query, ignoreCase = true)
        }
    }

    /**
     * Сортує записи за накопиченою енергією (кВт·год).
     * @param descending true — за спаданням, false — за зростанням.
     */
    fun sortByEnergy(descending: Boolean = false): List<BatteryStorageRecord> {
        val current = getAll()
        return if (descending) {
            current.sortedByDescending { it.storedEnergyKwh }
        } else {
            current.sortedBy { it.storedEnergyKwh }
        }
    }
}