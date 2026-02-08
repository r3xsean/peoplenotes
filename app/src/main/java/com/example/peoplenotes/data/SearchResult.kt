package com.example.peoplenotes.data

data class SearchResult(
    val personId: Long,
    val personName: String,
    val matchText: String,
    val sourceType: SourceType,
)

enum class SourceType { PERSON_NAME, PINNED_FACT, TIMELINE_ENTRY }
