package com.example.peoplenotes.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.peoplenotes.data.dao.PersonDao
import com.example.peoplenotes.data.dao.PinnedFactDao
import com.example.peoplenotes.data.dao.TagDao
import com.example.peoplenotes.data.dao.TimelineEntryDao
import com.example.peoplenotes.data.entity.PersonEntity
import com.example.peoplenotes.data.entity.PersonTagCrossRef
import com.example.peoplenotes.data.entity.PinnedFactEntity
import com.example.peoplenotes.data.entity.TagEntity
import com.example.peoplenotes.data.entity.TimelineEntryEntity

@Database(
    entities = [
        PersonEntity::class,
        TagEntity::class,
        PersonTagCrossRef::class,
        PinnedFactEntity::class,
        TimelineEntryEntity::class,
    ],
    version = 3,
    exportSchema = true,
)
abstract class PeopleNotesDatabase : RoomDatabase() {
    abstract fun personDao(): PersonDao
    abstract fun tagDao(): TagDao
    abstract fun pinnedFactDao(): PinnedFactDao
    abstract fun timelineEntryDao(): TimelineEntryDao
}
