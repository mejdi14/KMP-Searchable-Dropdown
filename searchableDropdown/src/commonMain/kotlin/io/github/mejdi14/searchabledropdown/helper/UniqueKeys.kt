package io.github.mejdi14.searchabledropdown.helper

internal fun <T> uniqueKeys(items: List<T>, keyOf: (T) -> Any): List<Any> {
    val usedKeys = HashSet<Any>(items.size)
    return items.map { item ->
        val key = keyOf(item)
        var uniqueKey = key
        var occurrence = 1
        while (!usedKeys.add(uniqueKey)) {
            uniqueKey = "$key#$occurrence"
            occurrence++
        }
        uniqueKey
    }
}
