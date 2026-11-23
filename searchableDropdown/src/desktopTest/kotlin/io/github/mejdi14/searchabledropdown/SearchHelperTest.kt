package io.github.mejdi14.searchabledropdown

import io.github.mejdi14.searchabledropdown.data.search.SearchSettings
import io.github.mejdi14.searchabledropdown.data.search.SearchType
import io.github.mejdi14.searchabledropdown.helper.filterOperation
import kotlin.test.Test
import kotlin.test.assertEquals

class SearchHelperTest {

    private fun search(
        query: String,
        searchType: SearchType = SearchType.CONTAINS,
        ignoreCase: Boolean = true,
    ): List<Fruit> = filterOperation(
        query = query,
        items = fruits,
        searchSettings = SearchSettings(
            searchProperties = listOf(Fruit::name),
            searchType = searchType,
            ignoreCase = ignoreCase,
        ),
    )

    @Test
    fun emptyQueryReturnsEveryItem() {
        assertEquals(fruits, search(""))
    }

    @Test
    fun containsIgnoresCaseByDefault() {
        assertEquals(listOf(blueberry), search("BERRY"))
    }

    @Test
    fun startsWithAndEndsWithMatchTheEdges() {
        assertEquals(listOf(banana, blueberry), search("b", SearchType.STARTS_WITH))
        assertEquals(listOf(cherry, blueberry), search("rry", SearchType.ENDS_WITH))
    }

    @Test
    fun exactMatchRespectsCaseSensitivity() {
        assertEquals(listOf(apple), search("apple", SearchType.EXACT))
        assertEquals(emptyList(), search("apple", SearchType.EXACT, ignoreCase = false))
    }

    @Test
    fun regexMatchesAndInvalidPatternMatchesNothing() {
        assertEquals(listOf(apple, cherry), search("^(a|c)", SearchType.REGEX))
        assertEquals(emptyList(), search("(", SearchType.REGEX))
    }

    @Test
    fun anyConfiguredPropertyCanMatch() {
        val result = filterOperation(
            query = "red",
            items = fruits,
            searchSettings = SearchSettings(searchProperties = listOf(Fruit::name, Fruit::color)),
        )
        assertEquals(listOf(apple, cherry), result)
    }

    @Test
    fun fallsBackToDefaultPropertiesWhenNoneConfigured() {
        val result = filterOperation(
            query = "blue",
            items = fruits,
            searchSettings = SearchSettings(),
            fallbackProperties = listOf(Fruit::color),
        )
        assertEquals(listOf(blueberry), result)
    }

    @Test
    fun fallsBackToToStringWithoutAnyProperties() {
        val result = filterOperation(query = "banana", items = fruits, searchSettings = SearchSettings())
        assertEquals(listOf(banana), result)
    }
}
