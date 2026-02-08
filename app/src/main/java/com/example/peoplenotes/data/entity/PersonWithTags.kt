package com.example.peoplenotes.data.entity

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation

data class PersonWithTags(
    @Embedded val person: PersonEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = PersonTagCrossRef::class,
            parentColumn = "personId",
            entityColumn = "tagId",
        ),
    )
    val tags: List<TagEntity>,
)
