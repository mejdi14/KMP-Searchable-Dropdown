package io.github.mejdi14.searchabledropdown.helper

import io.github.mejdi14.searchabledropdown.data.search.SearchSettings
import io.github.mejdi14.searchabledropdown.data.search.SearchType
import io.github.mejdi14.searchabledropdown.data.selection.ItemContentConfig
import io.github.mejdi14.searchabledropdown.data.selection.MultipleItemContentConfig
import io.github.mejdi14.searchabledropdown.data.selection.SingleItemContentConfig
import kotlin.reflect.KProperty1

internal fun interface QueryMatcher {
    fun matches(value: String): Boolean
}

internal fun queryMatcher(query: String, searchType: SearchType, ignoreCase: Boolean): QueryMatcher =
    when (searchType) {
        SearchType.CONTAINS -> QueryMatcher { it.contains(query, ignoreCase) }
        SearchType.EXACT -> QueryMatcher { it.equals(query, ignoreCase) }
        SearchType.STARTS_WITH -> QueryMatcher { it.startsWith(query, ignoreCase) }
        SearchType.ENDS_WITH -> QueryMatcher { it.endsWith(query, ignoreCase) }
        SearchType.REGEX -> {
            val options = if (ignoreCase) setOf(RegexOption.IGNORE_CASE) else emptySet()
            val regex = runCatching { Regex(query, options) }.getOrNull()
            if (regex == null) QueryMatcher { false } else QueryMatcher { regex.containsMatchIn(it) }
        }
    }

internal fun <T : Any> ItemContentConfig<T>.defaultSearchProperties(): List<KProperty1<T, *>> =
    when (this) {
        is SingleItemContentConfig.Default -> listOfNotNull(defaultItem.title, defaultItem.subtitle)
        is MultipleItemContentConfig.Default ->
            listOfNotNull(defaultItemCustomization.title, defaultItemCustomization.subtitle)
        else -> emptyList()
    }

internal fun <T : Any> filterOperation(
    query: String,
    items: List<T>,
    searchSettings: SearchSettings<T>,
    fallbackProperties: List<KProperty1<T, *>> = emptyList(),
    subItems: ((T) -> List<T>)? = null,
): List<T> {
    if (query.isEmpty()) return items
    val matcher = queryMatcher(query, searchSettings.searchType, searchSettings.ignoreCase)
    val properties = searchSettings.searchProperties.ifEmpty { fallbackProperties }
    val searchedItems = if (subItems == null) items else items.withDescendants(subItems)
    return searchedItems.filter { item ->
        if (properties.isEmpty()) {
            matcher.matches(item.toString())
        } else {
            properties.any { property ->
                val value = runCatching { property.get(item) }.getOrNull()?.toString().orEmpty()
                matcher.matches(value)
            }
        }
    }
}

internal fun <T> List<T>.withDescendants(subItems: (T) -> List<T>): List<T> = buildList {
    fun addDepthFirst(items: List<T>) {
        items.forEach { item ->
            add(item)
            addDepthFirst(subItems(item))
        }
    }
    addDepthFirst(this@withDescendants)
}
