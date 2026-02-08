package com.example.peoplenotes

import android.app.Application
import androidx.room.Room
import com.example.peoplenotes.data.PeopleNotesDatabase
import com.example.peoplenotes.data.PeopleRepository

class PeopleNotesApp : Application() {
    val database: PeopleNotesDatabase by lazy {
        Room.databaseBuilder(
            this,
            PeopleNotesDatabase::class.java,
            "people_notes.db",
        ).fallbackToDestructiveMigration(dropAllTables = true).build()
    }

    val repository: PeopleRepository by lazy {
        PeopleRepository(
            database.personDao(),
            database.tagDao(),
            database.pinnedFactDao(),
            database.timelineEntryDao(),
        )
    }
}
